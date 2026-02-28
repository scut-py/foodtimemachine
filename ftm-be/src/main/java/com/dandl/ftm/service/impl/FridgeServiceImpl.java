package com.dandl.ftm.service.impl;

import com.dandl.ftm.exception.BusinessErrorEnum;
import com.dandl.ftm.exception.BusinessException;
import com.dandl.ftm.mapper.FridgeMapper;
import com.dandl.ftm.pojo.dto.*;
import com.dandl.ftm.pojo.model.Fridge;
import com.dandl.ftm.service.FridgeService;
import com.dandl.ftm.service.MailService;
import com.dandl.ftm.util.JwtUtil;
import com.dandl.ftm.util.VerificationCodeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.beans.factory.annotation.Value;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class FridgeServiceImpl implements FridgeService {

    @Autowired
    private FridgeMapper fridgeMapper;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private VerificationCodeUtil verificationCodeUtil;



    @Override
    public Fridge findByEmail(String email) {
        return fridgeMapper.findByEmail(email);
    }

    @Override
    public Fridge register(RegisterDto dto)  {
        // check exist
        if (findByEmail(dto.getFridgeEmail()) != null) {
            log.warn("注册失败: email {} 已经存在", dto.getFridgeEmail());
            throw new BusinessException(BusinessErrorEnum.FRIDGE_EMAIL_EXIST);
        }
        // verify code
        if (!verificationCodeUtil.verify(dto.getFridgeEmail(), dto.getVerificationCode())) {
            log.warn("注册失败: 验证码错误或已过期 for email {}", dto.getFridgeEmail());
            throw new BusinessException(BusinessErrorEnum.VERIFICATION_CODE_ERROR);
        }
        Fridge fridge = new Fridge();
        fridge.setFridgeName(dto.getFridgeName());
        fridge.setFridgeEmail(dto.getFridgeEmail());
        fridge.setFridgePassword(passwordEncoder.encode(dto.getFridgePassword()));
        fridge.setIsDeleted(0);
        fridgeMapper.insert(fridge);
        // consume code
        verificationCodeUtil.delete(dto.getFridgeEmail());
        log.info("注册成功: email {}", dto.getFridgeEmail());
        return fridge;
    }

    @Override
    public String login(String email, String rawPassword) {
        Fridge fridge = findByEmail(email);
        if (fridge == null) {
            log.error("登录失败: 用户不存在 for email {}", email);
            throw new BusinessException(BusinessErrorEnum.FRIDGE_NOT_EXIST);
        }
        if (!passwordEncoder.matches(rawPassword, fridge.getFridgePassword())) {
            log.error("登录失败: 密码错误 for email {}", email);
            throw new BusinessException(BusinessErrorEnum.PASSWORD_ERROR);
        }
        String token = jwtUtil.generateToken(email, fridge.getFridgeId());
        // 为了支持登出（黑名单），我们不主动存 token；登出时会把 token 写入黑名单
        log.info("登录成功: email {}", email);
        return token;
    }

    @Override
    public void logout(String token) {
        // 将 token 放入黑名单，存 redis，过期时间与 token 剩余时间相同
        long now = System.currentTimeMillis();
        var claims = jwtUtil.parseToken(token).getBody();
        Date exp = claims.getExpiration();
        long ttlMillis = exp.getTime() - now;
        if (ttlMillis <= 0) return;
        String key = "ftm:token:blk:" + token;
        redisTemplate.opsForValue().set(key, "black", ttlMillis, TimeUnit.MILLISECONDS);
        log.info("登出成功: token {}", token);
    }

    @Override
    public void changePassword(ChangePwdDto dto)  {
        Fridge fridge = findByEmail(dto.getFridgeEmail());
        if (fridge == null) {
            log.error("修改密码失败: 用户不存在 for email {}", dto.getFridgeEmail());
            throw new BusinessException(BusinessErrorEnum.FRIDGE_NOT_EXIST);
        }
        if (!passwordEncoder.matches(dto.getFridgePassword(), fridge.getFridgePassword())) {
            log.error("修改密码失败: 原密码错误 for email {}", dto.getFridgeEmail());
            throw new BusinessException(BusinessErrorEnum.PASSWORD_ERROR);
        }
        String newEncoded = passwordEncoder.encode(dto.getFridgeNewPassword());
        fridgeMapper.updatePasswordByEmail(dto.getFridgeEmail(), newEncoded);
        log.info("修改密码成功: email {}", dto.getFridgeEmail());
    }

    @Override
    public void forgetPassword(ForgetPwdDto dto){
        Fridge fridge = findByEmail(dto.getFridgeEmail());
        if (fridge == null) throw new BusinessException(BusinessErrorEnum.FRIDGE_NOT_EXIST);
        if (!verificationCodeUtil.verify(dto.getFridgeEmail(), dto.getVerificationCode())) {
            throw new BusinessException(BusinessErrorEnum.VERIFICATION_CODE_ERROR);
        }
        String encoded = passwordEncoder.encode(dto.getFridgeNewPassword());
        fridgeMapper.updatePasswordByEmail(dto.getFridgeEmail(), encoded);
        verificationCodeUtil.delete(dto.getFridgeEmail());
    }

    @Override
    public void cancelAccount(CancelAccountDto dto) {
        Fridge fridge = findByEmail(dto.getFridgeEmail());
        if (fridge == null) {
            log.error("注销账号失败: 用户不存在 for email {}", dto.getFridgeEmail());
            throw new BusinessException(BusinessErrorEnum.FRIDGE_NOT_EXIST);
        }
        if (!passwordEncoder.matches(dto.getFridgePassword(), fridge.getFridgePassword())) {
            log.error("注销账号失败: 密码错误 for email {}", dto.getFridgeEmail());
            throw new BusinessException(BusinessErrorEnum.PASSWORD_ERROR);
        }
        if (!verificationCodeUtil.verify(dto.getFridgeEmail(), dto.getVerificationCode())) {
            log.error("注销账号失败: 验证码错误或已过期 for email {}", dto.getFridgeEmail());
            throw new BusinessException(BusinessErrorEnum.VERIFICATION_CODE_ERROR);
        }
        fridgeMapper.softDeleteByEmail(dto.getFridgeEmail());
        verificationCodeUtil.delete(dto.getFridgeEmail());
        log.info("注销账号成功: email {}", dto.getFridgeEmail());
    }

    @Override
    public Fridge getCurrentByEmail(String email) {
        return findByEmail(email);
    }

    @Override
    public boolean isTokenExpired(String token) {
        return jwtUtil.isTokenExpired(token);
    }

    @Override
    public void updateName(Long id, String name) {
        fridgeMapper.updateNameById(id, name);
    }
}
