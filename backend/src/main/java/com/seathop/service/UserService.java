package com.seathop.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.seathop.dto.LoginOrRegisterRequest;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;
import com.seathop.model.User;
import com.seathop.util.SeathopUtils;

@Service
public class UserService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Register new user(Passanger), hash passowrd and save it.
     * 
     * @param userInfo email, raw password
     * @return new User
     */
    public User addNewPassenger(LoginOrRegisterRequest userInfo) {
        User newUser = new User();
        newUser.setEmail(userInfo.email());
        newUser.setPasswordHash(passwordEncoder.encode(userInfo.password()));
        newUser.setUserName("user_" + SeathopUtils.randomSting(8)); // default username: "user_(random 8 chars)"
        newUser.setRole(Role.PASSENGER);
        newUser.setNoShowCount(0);
        userMapper.insert(newUser);
        return newUser;
    }

    /**
     * validate a sign in request
     * 
     * @param req
     * @return User object if success, or 401 if failed
     */
    public User validateUserSignIn(LoginOrRegisterRequest req) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        } catch (AuthenticationException e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        }
        return userMapper.getUserByEmail(req.email());
    }
}
