package io.github.plaguewzk.qfnuleaver.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.Map;

/**
 * Created on 2025/12/4 01:19
 *
 * @author PlagueWZK
 */
@Component
public class JwtUtil {


    private final SecretKey SECRET_KEY;
    private final long EXPIRATION_TIME;

    public JwtUtil(@Value("${qfnu-leaver.secret}") String SECRET_STRING,
                   @Value("${qfnu-leaver.expiration}") Duration EXPIRATION_DURATION) {
        this.SECRET_KEY = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));
        this.EXPIRATION_TIME = EXPIRATION_DURATION.toMillis();
    }

    public String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(SECRET_KEY) // 设置签名密钥用于验证
                .build()
                .parseSignedClaims(token) // 解析
                .getPayload(); // 获取载荷
    }
}
