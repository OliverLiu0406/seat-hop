package com.seathop.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.seathop.model.Role;
import com.seathop.model.User;

import org.springframework.beans.factory.annotation.Value;

import com.seathop.mapper.UserMapper;

@Service
public class AdminInitializer implements ApplicationRunner {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminInitializer(@Value("${ADMIN_EMAIL}") String email, @Value("${ADMIN_PASSWORD}") String password,
            UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.email = email;
        this.password = password;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!userMapper.isSuperAdminExist()) {
            User superAdmin = new User();
            superAdmin.setUsername("Admin_01");
            superAdmin.setEmail(email);
            superAdmin.setPasswordHash(passwordEncoder.encode(password));
            superAdmin.setRole(Role.SUPER_ADMIN);
            superAdmin.setNoShowCount(0);
            userMapper.insert(superAdmin);
        }
    }
}
