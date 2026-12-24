package com.seathop.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.seathop.dto.*;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;
import com.seathop.model.User;
import com.seathop.security.JwtService;
import com.seathop.util.SeathopUtils;

@Service
public class UserService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
     * Register new user(Passanger), hash passowrd and save it.
     * 
     * @param userInfo email, raw password
     * @return LoginResponse(token, role, username)
     */
    public LoginResponse addNewPassenger(LoginOrRegisterRequest userInfo) {
        User newUser = new User();
        newUser.setEmail(userInfo.email());
        newUser.setPasswordHash(passwordEncoder.encode(userInfo.password()));
        newUser.setUsername("user_" + SeathopUtils.randomSting(8)); // default username: "user_(random 8 chars)"
        newUser.setRole(Role.PASSENGER);
        newUser.setNoShowCount(0);
        userMapper.insert(newUser);
        String token = jwtService.generateToken(newUser.getId(), newUser.getRole().toString());
        return new LoginResponse(token, newUser.getRole().toString(), newUser.getUsername());
    }

    /**
     * validate a sign in request
     * 
     * @param req
     * @return LoginResponse(token, role, username) or 401 if failed
     */
    public LoginResponse validateUserSignIn(LoginOrRegisterRequest req) throws BusinessException {
        try {
            authenticationManager
                    .authenticate(UsernamePasswordAuthenticationToken.unauthenticated(req.email(), req.password()));
        } catch (AuthenticationException e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        }
        User user = userMapper.getUserByEmail(req.email());
        String token = jwtService.generateToken(user.getId(), user.getRole().toString());
        return new LoginResponse(token, user.getRole().toString(), user.getUsername());
    }
}
