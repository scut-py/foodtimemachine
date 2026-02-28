package com.dandl.ftm.filter;

import com.dandl.ftm.constant.JwtConstants;
import com.dandl.ftm.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private StringRedisTemplate redisTemplate;


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(JwtConstants.AUTH_HEADER);
        if (header != null && header.startsWith(JwtConstants.TOKEN_PREFIX)) {
            String token = header.substring(JwtConstants.TOKEN_PREFIX.length());
            try {
                // 检查黑名单
                String blk = redisTemplate.opsForValue().get("ftm:token:blk:" + token);
                if (blk != null) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    filterChain.doFilter(request, response);
                    return;
                }
                // 解析
                if (!jwtUtil.isTokenExpired(token)) {
                    // 将当前用户信息设置到 request 属性里，供 controller 使用
                    String email = jwtUtil.getEmailFromToken(token);
                    Long id = jwtUtil.getFridgeIdFromToken(token);
                    request.setAttribute("currentFridgeEmail", email);
                    request.setAttribute("currentFridgeId", id);
                }
            } catch (Exception e) {
                // ignore 验证失败按未登录处理
            }
        }
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 对一些公开接口不做过滤（发送验证码、登录、注册、静态资源等）
        String path = request.getRequestURI();
        // 允许的无 token 访问路径
        return path.startsWith("/fridge/login")
                || path.startsWith("/fridge/register")
                || path.startsWith("/fridge/sendCode")
                || path.startsWith("/fridge/forgetPwd")
                || path.startsWith("/fridge/tokenValidate")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs");
    }
}
