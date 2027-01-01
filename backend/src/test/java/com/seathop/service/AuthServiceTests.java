package com.seathop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.seathop.dto.*;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;
import com.seathop.model.User;
import com.seathop.security.JwtService;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTests {
    @Mock
    UserMapper userMapper;
    @Mock
    JwtService jwtService;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    AuthenticationManager authenticationManager;
    @InjectMocks
    AuthService authService;

    private User setUpPassenger() {
        User user = new User();
        user.setId(1L);
        user.setEmail("mockEmail@example.com");
        user.setPasswordHash("encrypedPassword");
        user.setRole(Role.PASSENGER);
        user.setUsername("user_example");
        user.setNoShowCount(0);
        user.setTokenVersion(0);
        return user;
    }

    @Test
    void register_validEmailAndPassword_insertNewPassenger() {
        when(userMapper.isEmailExist("mockEmail@example.com")).thenReturn(false); // email not exist
        when(passwordEncoder.encode("rawPassword")).thenReturn("encrypedPassword");
        when(jwtService.generateToken(any(), any(), any())).thenReturn(new IssuedToken("fakeToken", 1970L));
        when(userMapper.insert(any(User.class))).thenReturn(1); // insert 1 user
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");
        var result = authService.register(req);

        assertEquals("fakeToken", result.token());
        assertEquals("PASSENGER", result.role());
        assertEquals(13, result.username().length()); // default username: user_{8 random chars}
        assertEquals(1970L, result.expiration());

        verify(userMapper).isEmailExist("mockEmail@example.com");
        verify(userMapper).insert(captor.capture());

        User newUser = captor.getValue();
        assertEquals(13, newUser.getUsername().length());
        assertEquals("mockEmail@example.com", newUser.getEmail());
        assertEquals("encrypedPassword", newUser.getPasswordHash());
        assertEquals(Role.PASSENGER, newUser.getRole());
        assertEquals(0, newUser.getNoShowCount());
        assertEquals(null, newUser.getSuspendedUntil());
        assertEquals(0, newUser.getTokenVersion());
    }

    @Test
    void register_emailExisted_throwException() {
        when(userMapper.isEmailExist("mockEmail@example.com")).thenReturn(true); // email exist

        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");

        var ex = assertThrows(BusinessException.class, () -> authService.register(req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Email has already registered", ex.getMessage());

        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void validateUserSignIn_validInfo_loginSuccessAndReturnToken() {
        User user = setUpPassenger();

        when(userMapper.getUserByEmail("mockEmail@example.com")).thenReturn(user);
        when(jwtService.generateToken(user.getId(), user.getRole().toString(), user.getTokenVersion()))
                .thenReturn(new IssuedToken("token", 1970L));

        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");
        var result = authService.validateUserSignIn(req);

        assertEquals("token", result.token());
        assertEquals("PASSENGER", result.role());
        assertEquals("user_example", result.username());
        assertEquals(1970L, result.expiration());

        verify(authenticationManager).authenticate(any());
    }

    @Test
    void validateUserSignIn_wrongUsernamePassword_loginFailed() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException(null));

        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");
        var ex = assertThrows(BusinessException.class, () -> authService.validateUserSignIn(req));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
        assertEquals("Wrong email or password", ex.getMessage());
    }
}
