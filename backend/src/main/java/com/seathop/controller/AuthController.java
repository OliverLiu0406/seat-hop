package com.seathop.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.LoginOrRegisterRequest;
import com.seathop.dto.LoginOrRegisterResponse;
import com.seathop.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Register a new user
     * 
     * @param userInfo email, raw password
     * @return LoginResponse(token, role, username)
     */
    @PostMapping("/register")
    public ResponseEntity<LoginOrRegisterResponse> addNewUser(@Valid @RequestBody LoginOrRegisterRequest userInfo) {
        LoginOrRegisterResponse resp = authService.register(userInfo);
        return ResponseEntity.ok(resp);
    }

    /**
     * Try to sign in a user
     * 
     * @param userInfo email, raw passowrd
     * @return LoginResponse(token, role, username)
     */
    @PostMapping("/login")
    public ResponseEntity<LoginOrRegisterResponse> validateUserSignIn(
            @Valid @RequestBody LoginOrRegisterRequest userInfo) {
        LoginOrRegisterResponse resp = authService.validateUserSignIn(userInfo);
        return ResponseEntity.ok(resp);
    }
}
