package com.seathop.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.seathop.dto.IssuedToken;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.SignatureException;

@ExtendWith(MockitoExtension.class)
public class JwtServiceTests {
    @Mock
    UserMapper userMapper;
    final String secrete = "dGVzdC1rZXktZm9yLXVuaXQtdGVzdHMtb25seS0xMjM0NTY3ODkw";

    @Test
    void generateToken_validInput_parseGetTheSame() {
        when(userMapper.getTokenVersion(anyLong())).thenReturn(3);

        JwtService jwtService = new JwtService(userMapper, secrete,
                Duration.ofMinutes(60));

        IssuedToken issuedToken = jwtService.generateToken(1L, Role.PASSENGER.toString(), 3);
        Instant afterNow = Instant.now();
        Instant afterExp = afterNow.plus(Duration.ofMinutes(60));
        Long afterExpS = afterExp.getEpochSecond();
        Claims claims = jwtService.parse(issuedToken.token());

        assertEquals("1", claims.getSubject());
        assertEquals(Role.PASSENGER.toString(), claims.get("role"));
        assertEquals(3, claims.get("tokenVersion"));
        assertTrue(afterExpS >= claims.getExpiration().toInstant().getEpochSecond());
    }

    @Test
    void parse_validTokenVersion_returnClaims() {
        JwtService jwtService = new JwtService(userMapper, secrete,
                Duration.ofMinutes(60));
        IssuedToken issuedToken = jwtService.generateToken(1L, "PASSENGER", 3);

        when(userMapper.getTokenVersion(anyLong())).thenReturn(3);

        Claims claims = jwtService.parse(issuedToken.token());

        assertEquals("1", claims.getSubject());
        assertEquals(3, claims.get("tokenVersion"));
    }

    @Test
    void parse_tokenVersionExpired_throwException() {
        JwtService jwtService = new JwtService(userMapper, secrete,
                Duration.ofMinutes(60));
        IssuedToken issuedToken = jwtService.generateToken(1L, "PASSENGER", 4);

        when(userMapper.getTokenVersion(anyLong())).thenReturn(3);

        var ex = assertThrows(BusinessException.class, () -> jwtService.parse(issuedToken.token()));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
        assertEquals("Token expired", ex.getMessage());
    }

    @Test
    void parse_differentKey_throwException() {
        String anotherSecrete = Base64.getEncoder().encodeToString(new byte[32]);
        JwtService jwtService = new JwtService(userMapper, secrete,
                Duration.ofMinutes(60));
        JwtService anotherJwtService = new JwtService(userMapper, anotherSecrete,
                Duration.ofMinutes(60));
        IssuedToken issuedToken = anotherJwtService.generateToken(1L, "PASSENGER", 4);

        assertThrows(SignatureException.class, () -> jwtService.parse(issuedToken.token()));
    }
}
