package com.seathop.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.seathop.dto.IssuedToken;
import com.seathop.dto.LoginOrRegisterRequest;
import com.seathop.dto.LoginOrRegisterResponse;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;
import com.seathop.model.User;
import com.seathop.security.JwtService;
import com.seathop.util.SeathopUtils;

@Service
public class AuthService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserMapper userMapper,
            PasswordEncoder passwordEncoder,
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
    public LoginOrRegisterResponse register(LoginOrRegisterRequest userInfo) {
        if (userMapper.isEmailExist(userInfo.email()))
            throw new BusinessException(HttpStatus.CONFLICT, "Email has already registered");
        User newUser = new User();
        newUser.setEmail(userInfo.email());
        newUser.setPasswordHash(passwordEncoder.encode(userInfo.password()));
        newUser.setUsername("user_" + SeathopUtils.randomString(8)); // default username: "user_(random 8 chars)"
        newUser.setRole(Role.PASSENGER);
        newUser.setNoShowCount(0);
        newUser.setTokenVersion(0);
        userMapper.insert(newUser);
        IssuedToken issuedToken = jwtService.generateToken(newUser.getId(), newUser.getRole().toString(),
                newUser.getTokenVersion());
        String token = issuedToken.token();
        Long exp = issuedToken.exp();
        return new LoginOrRegisterResponse(token, newUser.getRole().toString(), newUser.getUsername(), exp);
    }

    /**
     * validate a sign in request
     * 
     * @param req
     * @return LoginResponse(token, role, username) or 401 if failed
     */
    public LoginOrRegisterResponse validateUserSignIn(LoginOrRegisterRequest req) throws BusinessException {
        try {
            authenticationManager
                    .authenticate(UsernamePasswordAuthenticationToken.unauthenticated(req.email(), req.password()));
        } catch (AuthenticationException e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        }
        User user = userMapper.getUserByEmail(req.email());
        IssuedToken issuedToken = jwtService.generateToken(user.getId(), user.getRole().toString(),
                user.getTokenVersion());
        String token = issuedToken.token();
        Long exp = issuedToken.exp();
        return new LoginOrRegisterResponse(token, user.getRole().toString(), user.getUsername(), exp);
    }
}
