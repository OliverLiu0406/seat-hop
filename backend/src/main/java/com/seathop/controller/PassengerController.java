package com.seathop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.*;
import com.seathop.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class PassengerController {
    private final UserService userService;

    public PassengerController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Register a new user
     * 
     * @param userInfo email, raw password
     * @return LoginResponse(token, role, username)
     */
    @PostMapping("/register")
    public ResponseEntity<LoginOrRegisterResponse> addNewUser(@Valid @RequestBody LoginOrRegisterRequest userInfo) {
        LoginOrRegisterResponse resp = userService.addNewPassenger(userInfo);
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
        LoginOrRegisterResponse resp = userService.validateUserSignIn(userInfo);
        return ResponseEntity.ok(resp);
    }

    /**
     * Update username or email
     * 
     * @param id       current user id
     * @param userInfo new username, new email
     * @return UpdateUsernameResponse(new username)
     */
    @PatchMapping("/me")
    public ResponseEntity<UpdateUsernameResponse> updateUserInfo(@AuthenticationPrincipal Long id,
            @Valid @RequestBody UpdateUserInfoRequest userInfo) {
        userService.updateUserInfo(id, userInfo);
        return ResponseEntity.status(HttpStatus.OK).body(new UpdateUsernameResponse(userInfo.newUsername()));
    }

    /**
     * Update user's password
     * 
     * @param id  current user id
     * @param req UpdatePasswordRequest(oldPassword, newPassword)
     */
    @PutMapping("/me/password")
    public ResponseEntity<Void> updatePassword(@AuthenticationPrincipal Long id,
            @Valid @RequestBody UpdatePasswordRequest req) {
        userService.updatePassword(id, req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
