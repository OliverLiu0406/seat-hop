package com.seathop.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.seathop.dto.IssuedToken;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.UserMapper;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    private final UserMapper userMapper;
    private final SecretKey key;
    private final Duration expiration;
    private final JwtParser parser;

    public JwtService(UserMapper userMapper, @Value("${seathop.jwt.secret}") String secret,
            @Value("${seathop.jwt.expiration}") Duration expiration) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expiration = expiration;
        this.parser = Jwts.parser().verifyWith(key).build();
        this.userMapper = userMapper;
    }

    public IssuedToken generateToken(Long userId, String role, Integer tokenVersion) {
        Instant now = Instant.now();
        Instant exp = now.plus(expiration);
        String token = Jwts.builder()
                .subject(userId.toString())
                .claim("role", role)
                .claim("tokenVersion", tokenVersion)
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
        return new IssuedToken(token, exp.getEpochSecond());
    }

    public Claims parse(String token) throws BusinessException {
        Claims claims = parser.parseSignedClaims(token).getPayload();
        if (claims.get("tokenVersion").equals(userMapper.getTokenVersion(Long.valueOf(claims.getSubject())))) {
            return claims;
        } else
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Token expired");
    }
}
