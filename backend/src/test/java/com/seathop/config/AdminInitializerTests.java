package com.seathop.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.seathop.model.User;

import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;

@ExtendWith(MockitoExtension.class)
public class AdminInitializerTests {
    @Mock
    UserMapper userMapper;
    @Mock
    PasswordEncoder passwordEncoder;
    private final String superAdminEmail = "default@superadmin.com";
    private final String superAdminPassword = "rawPassword";

    @Test
    void run_superAdminNotExist_initSuperAdmin() {
        when(userMapper.isSuperAdminExist()).thenReturn(false);
        when(passwordEncoder.encode(superAdminPassword)).thenReturn("hashPassword");
        AdminInitializer adminInitializer = new AdminInitializer(superAdminEmail, superAdminPassword, userMapper,
                passwordEncoder);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        adminInitializer.run(new DefaultApplicationArguments());

        verify(userMapper).insert(captor.capture());
        User superAdmin = captor.getValue();
        assertEquals("Admin_01", superAdmin.getUsername());
        assertEquals(superAdminEmail, superAdmin.getEmail());
        assertEquals("hashPassword", superAdmin.getPasswordHash());
        assertEquals(Role.SUPER_ADMIN, superAdmin.getRole());
        assertEquals(0, superAdmin.getNoShowCount());
    }

    @Test
    void run_superAdminExist_noAction() {
        when(userMapper.isSuperAdminExist()).thenReturn(true);
        AdminInitializer adminInitializer = new AdminInitializer(superAdminEmail, superAdminPassword, userMapper,
                passwordEncoder);
        adminInitializer.run(new DefaultApplicationArguments());

        verify(userMapper, never()).insert(any(User.class));
    }
}
