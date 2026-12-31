package com.seathop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    /**
     * Get all stops from database
     * 
     * @return GetStopsRespond(List<Stop>)
     */
    @GetMapping("/stops")
    public ResponseEntity<GetStopsRespond> getAllStops() {
        return ResponseEntity.ok(userService.getAllStops());
    }

    /**
     * Get stops by name from database (include stops with same name)
     * 
     * @param name stop name
     * @return GetStopsRespond(List<Stop>)
     */
    @GetMapping("/stops/{name}")
    public ResponseEntity<GetStopsRespond> getStopsByName(@Valid @PathVariable String name) {
        return ResponseEntity.ok(userService.getStopsByName(name));
    }

    /**
     * Get all routes from database
     * 
     * @return GetRoutesRespond(List<Route>)
     */
    @GetMapping("/routes")
    public ResponseEntity<GetRoutesRespond> getAllroutes() {
        return ResponseEntity.ok(userService.getAllRoutes());
    }

    /**
     * Get routes by name from database (include routes with same name)
     * 
     * @param name route name
     * @return GetRoutesRespond(List<Route>)
     */
    @GetMapping("/routes/{name}")
    public ResponseEntity<GetRoutesRespond> getRoutesByName(@Valid @PathVariable String name) {
        return ResponseEntity.ok(userService.getRoutesByName(name));
    }

    /**
     * Get all stops from a given route
     * 
     * @param req GetRouteStopsRequest(routeId)
     * @return GetRouteStopsRespond(List<RouteStop>)
     */
    @GetMapping("/route-stops/{routeId}")
    public ResponseEntity<GetRouteStopsRespond> getAllRouteStopsFromGivenRoute(
            @Valid @PathVariable Long routeId) {
        return ResponseEntity.ok(userService.getAllRouteStopsFromGivenRoute(routeId));
    }
}
