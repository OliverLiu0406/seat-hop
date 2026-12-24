package com.seathop.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.*;
import com.seathop.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Register a new user
     * 
     * @param userInfo email, raw password
     * @return LoginResponse(token, role, username)
     */
    @PostMapping("/sign_up")
    public ResponseEntity<LoginResponse> addNewUser(@Valid @RequestBody LoginOrRegisterRequest userInfo) {
        LoginResponse resp = userService.addNewPassenger(userInfo);
        return ResponseEntity.ok(resp);
    }

    /**
     * Try to sign in a user
     * 
     * @param userInfo email, raw passowrd
     * @return LoginResponse(token, role, username)
     */
    @PostMapping("/sign_in")
    public ResponseEntity<LoginResponse> validateUserSignIn(@Valid @RequestBody LoginOrRegisterRequest userInfo) {
        LoginResponse resp = userService.validateUserSignIn(userInfo);
        return ResponseEntity.ok(resp);
    }
}
