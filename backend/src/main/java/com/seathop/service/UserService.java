package com.seathop.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.seathop.dto.*;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.RouteMapper;
import com.seathop.mapper.RouteStopMapper;
import com.seathop.mapper.StopMapper;
import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;
import com.seathop.model.User;
import com.seathop.security.JwtService;
import com.seathop.util.SeathopUtils;

@Service
public class UserService {
    private final UserMapper userMapper;
    private final StopMapper stopMapper;
    private final RouteMapper routeMapper;
    private final RouteStopMapper routeStopMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserService(UserMapper userMapper, StopMapper stopMapper, RouteMapper routeMapper,
            RouteStopMapper routeStopMapper,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userMapper = userMapper;
        this.stopMapper = stopMapper;
        this.routeMapper = routeMapper;
        this.routeStopMapper = routeStopMapper;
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
    public LoginOrRegisterResponse addNewPassenger(LoginOrRegisterRequest userInfo) {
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

    public void updateUserInfo(Long id, UpdateUserInfoRequest req) {
        // update both username and email
        if (req.newUsername() != null && req.newEmail() != null) {
            if (userMapper.isUsernameExist(req.newUsername()))
                throw new BusinessException(HttpStatus.CONFLICT, "Username has already taken");
            else if (userMapper.isEmailExist(req.newEmail()))
                throw new BusinessException(HttpStatus.CONFLICT, "Email has already taken");
            else {
                userMapper.updateUsername(id, req.newUsername());
                userMapper.updateUserEmail(id, req.newEmail());
            }
        }
        // update username or email
        else {
            if (req.newUsername() != null)
                if (!userMapper.isUsernameExist(req.newUsername()))
                    userMapper.updateUsername(id, req.newUsername());
                else
                    throw new BusinessException(HttpStatus.CONFLICT, "Username has already taken");
            if (req.newEmail() != null)
                if (!userMapper.isEmailExist(req.newEmail()))
                    userMapper.updateUserEmail(id, req.newEmail());
                else
                    throw new BusinessException(HttpStatus.CONFLICT, "Email has already taken");
        }
    }

    public void adminSignUp(LoginOrRegisterRequest req) {
        if (userMapper.isEmailExist(req.email()))
            throw new BusinessException(HttpStatus.CONFLICT, "Email has already registered");
        User admin = new User();
        admin.setEmail(req.email());
        admin.setPasswordHash(passwordEncoder.encode(req.password()));
        admin.setRole(Role.ADMIN);
        admin.setUsername("Admin_" + SeathopUtils.randomString(8));
        admin.setNoShowCount(0);
        admin.setTokenVersion(0);
        userMapper.insert(admin);
    }

    public void driverSignUp(LoginOrRegisterRequest req) {
        if (userMapper.isEmailExist(req.email()))
            throw new BusinessException(HttpStatus.CONFLICT, "Email has already registered");
        User driver = new User();
        driver.setEmail(req.email());
        driver.setPasswordHash(passwordEncoder.encode(req.password()));
        driver.setRole(Role.DRIVER);
        driver.setUsername("Driver_" + SeathopUtils.randomString(8));
        driver.setNoShowCount(0);
        driver.setTokenVersion(0);
        userMapper.insert(driver);
    }

    public void updatePassword(Long id, UpdatePasswordRequest req) {
        String oldPassword = req.oldPassword();
        String newPassword = req.newPassword();
        String oldPasswordHash = userMapper.getPasswordHash(id);
        if (oldPasswordHash == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "User not found");
        }
        if (!passwordEncoder.matches(oldPassword, oldPasswordHash)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Incorrect Password");
        }
        if (passwordEncoder.matches(newPassword, oldPasswordHash)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Passwords cannot be same");
        }
        userMapper.updatePassword(id, passwordEncoder.encode(newPassword));
    }

    public void modifyNoShow(Long id, ModifyNoShowRequest req) {
        if (!userMapper.isIdExist(id))
            throw new BusinessException(HttpStatus.NOT_FOUND, "User not found");
        if (req.noShowCount() < 0 || req.noShowCount() > 3)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Number must between 0-3");
        if (!userMapper.updateNoShow(id, req.noShowCount()))
            throw new BusinessException(HttpStatus.BAD_REQUEST, "User is not a Passenger");
    }

    public GetStopsRespond getAllStops() {
        return new GetStopsRespond(stopMapper.getAllStops());
    }

    public GetStopsRespond getStopsByName(String name) {
        return new GetStopsRespond(stopMapper.getAllStopsByName(name));
    }

    public GetRoutesRespond getAllRoutes() {
        return new GetRoutesRespond(routeMapper.getAllRoutes());
    }

    public GetRoutesRespond getRoutesByName(String name) {
        return new GetRoutesRespond(routeMapper.getAllRoutesByName(name));
    }

    public GetRouteStopsRespond getAllRouteStopsFromGivenRoute(GetRouteStopsRequest req) {
        if (routeMapper.getRouteById(req.routeId()) == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route not found");
        return new GetRouteStopsRespond(routeStopMapper.getAllRouteStops(req.routeId()));
    }
}
