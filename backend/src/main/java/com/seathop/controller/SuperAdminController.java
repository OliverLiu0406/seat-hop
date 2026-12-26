package com.seathop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.LoginOrRegisterRequest;
import com.seathop.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/super-admin")
public class SuperAdminController {
    private final UserService userService;

    public SuperAdminController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/admins")
    public ResponseEntity<Void> adminSignUp(@Valid @RequestBody LoginOrRegisterRequest req) {
        userService.adminSignUp(req);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
