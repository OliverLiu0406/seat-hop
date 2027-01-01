package com.seathop.service;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.seathop.dto.*;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;
import com.seathop.model.User;
import com.seathop.util.SeathopUtils;

@Service
public class UserService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper,
            PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public void updateUserInfo(Long userId, UpdateUserInfoRequest req) {
        if (req.newUsername() == null && req.newEmail() == null)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "No fields to update");

        User user = new User();
        user.setId(userId);
        user.setUsername(req.newUsername());
        user.setEmail(req.newEmail());

        try {
            if (userMapper.updateById(user) == 0)
                throw new BusinessException(HttpStatus.NOT_FOUND, "User not found");
        } catch (DuplicateKeyException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict request (email/username has already in use)");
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

    public void updatePassword(Long userId, UpdatePasswordRequest req) {
        String oldPassword = req.oldPassword();
        String newPassword = req.newPassword();
        String oldPasswordHash = userMapper.getPasswordHash(userId);
        if (oldPasswordHash == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "User not found");
        }
        if (!passwordEncoder.matches(oldPassword, oldPasswordHash)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Incorrect Password");
        }
        if (passwordEncoder.matches(newPassword, oldPasswordHash)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Passwords cannot be same");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(newPassword));
    }

    public void modifyNoShow(Long userId, ModifyNoShowRequest req) {
        if (!userMapper.isIdExist(userId))
            throw new BusinessException(HttpStatus.NOT_FOUND, "User not found");
        if (req.noShowCount() < 0 || req.noShowCount() > 3)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Number must between 0-3");
        if (!userMapper.updateNoShow(userId, req.noShowCount()))
            throw new BusinessException(HttpStatus.BAD_REQUEST, "User is not a Passenger");
    }
}
