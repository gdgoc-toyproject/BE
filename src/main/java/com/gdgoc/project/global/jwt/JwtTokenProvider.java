package com.gdgoc.project.global.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final long accessExpiration;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-expiration}") long accessExpiration
    ) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessExpiration = accessExpiration;
    }

    public String generateAccessToken(Long userId, String sessionId) {
        // 현재 시간
        Date now = new Date();

        // 만료 시간
        Date expiration = new Date(now.getTime() + accessExpiration);

        // JWT 생성
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("sid", sessionId)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(key)
                .compact();
    }

    public record AccessTokenClaims(Long userId, String sessionId) {}

    // JWT 검증 및 인증 정보 추출
    public AccessTokenClaims parseAccessToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Long userId = Long.valueOf(claims.getSubject());
        String sessionId = claims.get("sid", String.class);

        if(userId <= 0 || sessionId == null || sessionId.length() != 36) {
            throw new IllegalArgumentException("잘못된 인증 정보");
        }

        UUID.fromString(sessionId);

        return new AccessTokenClaims(userId, sessionId);
    }

    // JWT 유효성 검증
    public boolean validateToken(String token) {
        try {
            parseAccessToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // 사용자 ID 추출
    public Long getUserId(String token) {
        return parseAccessToken(token).userId();
    }

    // JWT 유효성 검증
//    public boolean validateToken(String token) {
//        try {
//            Jwts.parser()
//                    .verifyWith(key)
//                    .build()
//                    .parseSignedClaims(token);
//
//            return true;
//        } catch(JwtException | IllegalArgumentException e) {
//            return false;
//        }
//    }
//
//    public Long getUserId(String token) {
//        // JWT 검증 및 사용자 ID 문자열 추출
//        String subject = Jwts.parser()
//                .verifyWith(key)
//                .build()
//                .parseSignedClaims(token)
//                .getPayload()
//                .getSubject();
//
//        return Long.valueOf(subject);
//    }
}
