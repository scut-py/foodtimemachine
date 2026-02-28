package com.dandl.ftm.controller;

import com.dandl.ftm.pojo.dto.*;
import com.dandl.ftm.pojo.model.Fridge;
import com.dandl.ftm.pojo.vo.FridgeVO;
import com.dandl.ftm.response.Result;
import com.dandl.ftm.service.FridgeService;
import com.dandl.ftm.service.MailService;
import com.dandl.ftm.util.VerificationCodeUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.redis.core.StringRedisTemplate;

@Slf4j
@RestController
@RequestMapping("/fridge")
public class FridgeController {

    @Autowired
    private FridgeService fridgeService;
    @Autowired
    private VerificationCodeUtil verificationCodeUtil;
    @Autowired
    private MailService mailService;
    @Autowired
    private StringRedisTemplate redisTemplate;

    // 发送验证码（用于注册、忘记密码、注销）
    @PostMapping("/sendCode")
    public Result<String> sendCode(@RequestParam String fridgeEmail) {
        // 生成并保存验证码
        String code = verificationCodeUtil.generateAndSave(fridgeEmail);
        // 发邮件
        mailService.sendVerificationCode(fridgeEmail, code);
        return Result.success("验证码发送成功", null);
    }

    // 注册
    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDto dto) {
        Fridge f = fridgeService.register(dto);
        return Result.success("注册成功", null);
    }

    // 登录
    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody com.dandl.ftm.pojo.dto.LoginDto dto) {
        String token = fridgeService.login(dto.getFridgeEmail(), dto.getPassword());
        // 返回 token（前端保存即可实现 7 天免密登录）
        return Result.success("登录成功", token);
    }

    // 登出
    @PostMapping("/logout")
    public Result<?> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return Result.fail("无 token");
        }
        String token = header.substring(7);
        fridgeService.logout(token);
        return Result.success("登出成功", null);
    }

    // 修改密码
    @PostMapping("/changePwd")
    public Result<?> changePwd(@Valid @RequestBody ChangePwdDto dto, HttpServletRequest request) {
        // token鉴权：需 header 并且 filter 已经将 currentFridgeEmail 放入 request

        String curEmail = (String) request.getAttribute("currentFridgeEmail");
        if (curEmail == null || !curEmail.equals(dto.getFridgeEmail())) {
            return Result.fail("鉴权失败");
        }

        fridgeService.changePassword(dto);
        return Result.success("修改密码成功", null);

    }

    @PostMapping("/forgetPwd")
    public Result<?> forgetPwd(@Valid @RequestBody ForgetPwdDto dto) {

        fridgeService.forgetPassword(dto);
        return Result.success("重置密码成功", null);
    }

    @PostMapping("/cancelAccount")
    public Result<?> cancelAccount(@Valid @RequestBody CancelAccountDto dto, HttpServletRequest request) {

        // 验证token：确保当前登录用户是要注销的用户
        String curEmail = (String) request.getAttribute("currentFridgeEmail");
        if (curEmail == null || !curEmail.equals(dto.getFridgeEmail())) {
            return Result.fail("鉴权失败");
        }
        fridgeService.cancelAccount(dto);
        return Result.success("注销成功", null);

    }

    @GetMapping("/getCurrent")
    public Result<?> getCurrent(HttpServletRequest request) {

        String curEmail = (String) request.getAttribute("currentFridgeEmail");

        if (curEmail == null) {
            return Result.fail("未登录");
        }
        Fridge fridge = fridgeService.getCurrentByEmail(curEmail);
        if (fridge == null) return Result.fail("用户不存在");
        FridgeVO vo = new FridgeVO();
        
        vo.setFridgeEmail(fridge.getFridgeEmail());
        vo.setFridgeName(fridge.getFridgeName());
        return Result.success(vo);
    }

    @GetMapping("/tokenValidate")
    public Result<?> tokenValidate(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return Result.fail("无 token");
        }
        String token = header.substring(7);
        boolean expired = fridgeService.isTokenExpired(token);
        if (expired) return Result.fail("token 已过期");
        // 检查黑名单
        String inBlack = redisTemplate.opsForValue().get("ftm:token:blk:" + token);
        if (inBlack != null) return Result.fail("token 已被登出/失效");
        return Result.success("token 有效", null);
    }

    @PutMapping("/changeName")
    public Result<?> changeName(@Valid @RequestBody ChangeNameDto dto, HttpServletRequest request) {
        String curEmail = (String) request.getAttribute("currentFridgeEmail");
        Long curId = (Long) request.getAttribute("currentFridgeId");
        if (curEmail == null || curId == null) return Result.fail("鉴权失败");
        fridgeService.updateName(curId, dto.getFridgeName());
        return Result.success("修改冰箱名成功", null);
    }
}
