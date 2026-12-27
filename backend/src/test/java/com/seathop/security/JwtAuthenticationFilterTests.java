package com.seathop.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
public class JwtAuthenticationFilterTests {
    @Mock
    FilterChain chain;
    @Mock
    HttpServletRequest request;
    @Mock
    HttpServletResponse response;
    @Mock
    JwtService jwtService;
    @InjectMocks
    JwtAuthenticationFilter jwtAuthenticationFilter;

    final String secrete = "dGVzdC1rZXktZm9yLXVuaXQtdGVzdHMtb25seS0xMjM0NTY3ODkw";

    @AfterEach
    void clearContest() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_noHeader_invokeChainAndNothingStored() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn(null);

        jwtAuthenticationFilter.doFilterInternal(request, response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        assertEquals(null, auth);

        verify(chain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_notStartWithBearer_invokeChainAndNothingStored() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn("goodToken");

        jwtAuthenticationFilter.doFilterInternal(request, response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        assertEquals(null, auth);

        verify(chain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_vaidToken_invokeChainAndAuthStored() throws ServletException, IOException {
        Claims claims = Jwts.claims().subject("1").add("role", "PASSENGER").build();

        when(request.getHeader("Authorization")).thenReturn("Bearer goodToken");
        when(jwtService.parse("Bearer goodToken".substring(7))).thenReturn(claims);

        jwtAuthenticationFilter.doFilterInternal(request, response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        List<String> roles = auth.getAuthorities().stream().map(a -> a.getAuthority()).toList();

        assertEquals(1L, auth.getPrincipal());
        assertEquals("ROLE_PASSENGER", roles.get(0));

        verify(chain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_invalidToken_throwException() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn("Bearer goodToken");
        when(jwtService.parse("Bearer goodToken".substring(7))).thenThrow(JwtException.class);

        jwtAuthenticationFilter.doFilterInternal(request, response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertEquals(null, auth);

        verify(chain).doFilter(request, response);
    }
}
