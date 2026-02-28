package com.dandl.ftm.util;

import com.dandl.ftm.exception.BusinessErrorEnum;
import com.dandl.ftm.exception.BusinessException;
import com.dandl.ftm.response.Result;
import io.jsonwebtoken.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import java.util.Date;
import com.dandl.ftm.constant.JwtConstants;

@Component
public class JwtUtil {

    public static String generateToken(String fridgeEmail, Long fridgeId) {
        long now = System.currentTimeMillis();
        Date exp = new Date(now + JwtConstants.JWT_EXPIRE_SECONDS * 1000);
        return Jwts.builder()
                .setSubject(fridgeEmail)
                .setIssuer(JwtConstants.JWT_ISSUER)
                .claim("fridgeId", fridgeId)
                .setIssuedAt(new Date(now))
                .setExpiration(exp)
                .signWith(JwtConstants.JWT_KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    public  static Jws<Claims> parseToken(String token) throws JwtException {
        return Jwts.parserBuilder().setSigningKey(JwtConstants.JWT_KEY).build().parseClaimsJws(token);
    }

    public static boolean isTokenExpired(String token) {
        try {
            Date exp = parseToken(token).getBody().getExpiration();
            return exp.before(new Date());
        } catch (JwtException ex) {
            return true;
        }
    }

    public static String getEmailFromToken(String token) {
        try {
            return parseToken(token).getBody().getSubject();
        } catch (JwtException e) {
            return null;
        }
    }

    public static Long getFridgeIdFromToken(String token) {
        try {
            Object id = parseToken(token).getBody().get("fridgeId");
            if (id instanceof Integer) return ((Integer) id).longValue();
            if (id instanceof Long) return (Long) id;
            if (id instanceof String) return Long.valueOf((String) id);
            return null;
        } catch (Exception e) {
            return null;
        }
    }


    public static Long getFridgeIdForSQL(HttpServletRequest request) {
        Long fridgeId = (Long) request.getAttribute("currentFridgeId");
        if (fridgeId == null) {
            throw new BusinessException(BusinessErrorEnum.FRIDGE_ID_NOT_FOUND);
        }
        return fridgeId;
    }
}
