package com.seathop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.LoginOrRegisterRequest;
import com.seathop.dto.ModifyNoShowRequest;
import com.seathop.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/drivers")
    public ResponseEntity<Void> driverSignUp(@Valid @RequestBody LoginOrRegisterRequest req) {
        userService.driverSignUp(req);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PatchMapping("/users/{id}")
    public ResponseEntity<Void> modifyNoShow(@PathVariable Long id, @Valid @RequestBody ModifyNoShowRequest req) {
        userService.modifyNoShow(id, req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}