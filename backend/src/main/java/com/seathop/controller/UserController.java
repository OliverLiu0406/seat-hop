package com.seathop.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.LoginOrRegisterRequest;
import com.seathop.model.User;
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
     * @return 201 Created, with the new user's URI in the Location header and its
     *         username in the body
     */
    @PostMapping("/sign_up")
    public ResponseEntity<String> addNewUser(@Valid @RequestBody LoginOrRegisterRequest userInfo) {
        User newUser = userService.addNewPassenger(userInfo);
        URI uri = URI.create("/api/users/" + newUser.getUserName());
        return ResponseEntity.created(uri).body(newUser.getUserName());
    }

    /**
     * Try to sign in a user
     * 
     * @param userInfo email, raw passowrd
     * @return 200 ok, or 401 if failed
     */
    @PostMapping("/sign_in")
    public ResponseEntity<Void> validateUserSignIn(@Valid @RequestBody LoginOrRegisterRequest userInfo) {
        User user = userService.validateUserSignIn(userInfo);
        if (user != null)
            return ResponseEntity.ok().build();
        return ResponseEntity.status(401).build();
    }
}
