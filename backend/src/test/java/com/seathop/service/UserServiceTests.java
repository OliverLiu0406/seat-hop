package com.seathop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.seathop.dto.*;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;
import com.seathop.model.User;

@ExtendWith(MockitoExtension.class)
public class UserServiceTests {
    @Mock
    UserMapper userMapper;
    @Mock
    PasswordEncoder passwordEncoder;
    @InjectMocks
    UserService userService;

    private User setUpPassenger() {
        User user = new User();
        user.setId(1L);
        user.setEmail("mockEmail@example.com");
        user.setPasswordHash("encrypedPassword");
        user.setRole(Role.PASSENGER);
        user.setUsername("user_example");
        user.setNoShowCount(0);
        user.setTokenVersion(0);
        return user;
    }

    @Test
    void updateUserInfo_validUsernameEmptyEmail_updateUsernameOnly() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest("newUsername", null);

        when(userMapper.updateById(any(User.class))).thenReturn(1);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        userService.updateUserInfo(user.getId(), req);

        verify(userMapper).updateById(captor.capture());

        User updatedUser = captor.getValue();
        assertEquals(user.getId(), updatedUser.getId());
        assertEquals("newUsername", updatedUser.getUsername());
        assertEquals(null, updatedUser.getEmail());
    }

    @Test
    void updateUserInfo_validEmailEmptyUsername_updateEmailOnly() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest(null, "newemail@example.com");

        when(userMapper.updateById(any(User.class))).thenReturn(1);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        userService.updateUserInfo(user.getId(), req);

        verify(userMapper).updateById(captor.capture());

        User updatedUser = captor.getValue();
        assertEquals(user.getId(), updatedUser.getId());
        assertEquals(null, updatedUser.getUsername());
        assertEquals("newemail@example.com", updatedUser.getEmail());
    }

    @Test
    void updateUserInfo_noInput_throwBussinessException() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest(null, null);

        var ex = assertThrows(BusinessException.class, () -> userService.updateUserInfo(user.getId(), req));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("No fields to update", ex.getMessage());

        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void updateUserInfo_validUsernameValidEmail_updateBoth() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest("newUsername", "newemail@example.com");

        when(userMapper.updateById(any(User.class))).thenReturn(1);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        userService.updateUserInfo(user.getId(), req);

        verify(userMapper).updateById(captor.capture());

        User updatedUser = captor.getValue();
        assertEquals(user.getId(), updatedUser.getId());
        assertEquals("newUsername", updatedUser.getUsername());
        assertEquals("newemail@example.com", updatedUser.getEmail());
    }

    @Test
    void updateUserInfo_invalidUsernameEmptyEmail_throwBussinessException() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest("newUsername", null);

        when(userMapper.updateById(any(User.class))).thenThrow(new DuplicateKeyException("duplicate"));

        var ex = assertThrows(BusinessException.class, () -> userService.updateUserInfo(user.getId(), req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Conflict request (email/username has already in use)", ex.getMessage());
    }

    @Test
    void updateUserInfo_invalidEmailEmptyUsername_throwBussinessException() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest(null, "newemail@example.com");

        when(userMapper.updateById(any(User.class))).thenThrow(new DuplicateKeyException("duplicate"));

        var ex = assertThrows(BusinessException.class, () -> userService.updateUserInfo(user.getId(), req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Conflict request (email/username has already in use)", ex.getMessage());
    }

    @Test
    void updateUserInfo_invalidUsernameOrEmail_throwBussinessException() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest("newUsername", "newemail@example.com");

        when(userMapper.updateById(any(User.class))).thenThrow(new DuplicateKeyException("duplicate"));

        var ex = assertThrows(BusinessException.class, () -> userService.updateUserInfo(user.getId(), req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Conflict request (email/username has already in use)", ex.getMessage());
    }

    @Test
    void adminSignUp_validEmailAndPassword_insertNewAdmin() {
        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");

        when(userMapper.isEmailExist(req.email())).thenReturn(false); // email not exist
        when(passwordEncoder.encode(req.password())).thenReturn("encrypedPassword");
        when(userMapper.insert(any(User.class))).thenReturn(1); // insert 1 user
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        userService.adminSignUp(req);

        verify(userMapper).isEmailExist("mockEmail@example.com");
        verify(userMapper).insert(captor.capture());

        User newUser = captor.getValue();
        assertEquals(14, newUser.getUsername().length());
        assertEquals("mockEmail@example.com", newUser.getEmail());
        assertEquals("encrypedPassword", newUser.getPasswordHash());
        assertEquals(Role.ADMIN, newUser.getRole());
        assertEquals(0, newUser.getNoShowCount());
        assertEquals(null, newUser.getSuspendedUntil());
        assertEquals(0, newUser.getTokenVersion());
    }

    @Test
    void adminSignUp_emailExisted_throwException() {
        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");

        when(userMapper.isEmailExist(req.email())).thenReturn(true); // email exist

        var ex = assertThrows(BusinessException.class, () -> userService.adminSignUp(req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Email has already registered", ex.getMessage());

        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void driverSignUp_validEmailAndPassword_insertNewAdmin() {
        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");

        when(userMapper.isEmailExist(req.email())).thenReturn(false); // email not exist
        when(passwordEncoder.encode(req.password())).thenReturn("encrypedPassword");
        when(userMapper.insert(any(User.class))).thenReturn(1); // insert 1 user
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        userService.driverSignUp(req);

        verify(userMapper).isEmailExist("mockEmail@example.com");
        verify(userMapper).insert(captor.capture());

        User newUser = captor.getValue();
        assertEquals(15, newUser.getUsername().length());
        assertEquals("mockEmail@example.com", newUser.getEmail());
        assertEquals("encrypedPassword", newUser.getPasswordHash());
        assertEquals(Role.DRIVER, newUser.getRole());
        assertEquals(0, newUser.getNoShowCount());
        assertEquals(null, newUser.getSuspendedUntil());
        assertEquals(0, newUser.getTokenVersion());
    }

    @Test
    void driverSignUp_emailExisted_throwException() {
        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");

        when(userMapper.isEmailExist(req.email())).thenReturn(true); // email exist

        var ex = assertThrows(BusinessException.class, () -> userService.driverSignUp(req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Email has already registered", ex.getMessage());

        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void updatePassword_validInput_updatePassword() {
        Long id = 1L;
        var req = new UpdatePasswordRequest("oldPassword", "newPassword");

        when(userMapper.getPasswordHash(id)).thenReturn("oldPasswordHash");
        when(passwordEncoder.matches(req.oldPassword(), "oldPasswordHash")).thenReturn(true);
        when(passwordEncoder.matches(req.newPassword(), "oldPasswordHash")).thenReturn(false);
        when(passwordEncoder.encode(req.newPassword())).thenReturn("newPasswordHash");

        userService.updatePassword(id, req);

        verify(userMapper).updatePassword(id, "newPasswordHash");
    }

    @Test
    void updatePassword_wrongOldPasswordValidNewPassword_nothingUpdate() {
        Long id = 1L;
        var req = new UpdatePasswordRequest("wrongOldPassword", "newPassword");

        when(userMapper.getPasswordHash(id)).thenReturn("oldPasswordHash");
        when(passwordEncoder.matches(req.oldPassword(), "oldPasswordHash")).thenReturn(false);

        var ex = assertThrows(BusinessException.class, () -> userService.updatePassword(id, req));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("Incorrect Password", ex.getMessage());

        verify(userMapper, never()).updatePassword(any(), any());
    }

    @Test
    void updatePassword_validOldPasswordRepeatedNewPassword_nothingUpdate() {
        Long id = 1L;
        var req = new UpdatePasswordRequest("oldPassword", "oldPassword");

        when(userMapper.getPasswordHash(id)).thenReturn("oldPasswordHash");
        when(passwordEncoder.matches(req.oldPassword(), "oldPasswordHash")).thenReturn(true);
        when(passwordEncoder.matches(req.newPassword(), "oldPasswordHash")).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> userService.updatePassword(id, req));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("Passwords cannot be same", ex.getMessage());

        verify(userMapper, never()).updatePassword(any(), any());
    }

    @Test
    void updatePassword_idNotFound_nothingUpdate() {
        Long id = 2L;
        var req = new UpdatePasswordRequest("oldPassword", "newPassword");

        when(userMapper.getPasswordHash(id)).thenReturn(null);

        var ex = assertThrows(BusinessException.class, () -> userService.updatePassword(id, req));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertEquals("User not found", ex.getMessage());

        verify(userMapper, never()).updatePassword(any(), any());
    }

    @Test
    void modifyNoShow_validIdSet0_noShowCountSetAs0() {
        Long id = 1L;
        var req = new ModifyNoShowRequest(0);

        when(userMapper.isIdExist(id)).thenReturn(true);
        when(userMapper.updateNoShow(id, req.noShowCount())).thenReturn(true);

        userService.modifyNoShow(id, req);

        verify(userMapper).isIdExist(1L);
        verify(userMapper).updateNoShow(1L, 0);
    }

    @Test
    void modifyNoShow_validIdSet3_noShowCountSetAs3() {
        Long id = 1L;
        var req = new ModifyNoShowRequest(3);

        when(userMapper.isIdExist(id)).thenReturn(true);
        when(userMapper.updateNoShow(id, req.noShowCount())).thenReturn(true);

        userService.modifyNoShow(id, req);

        verify(userMapper).isIdExist(1L);
        verify(userMapper).updateNoShow(1L, 3);
    }

    @Test
    void modifyNoShow_validIdSetNeg1_updateFailed() {
        Long id = 1L;
        var req = new ModifyNoShowRequest(-1);

        when(userMapper.isIdExist(id)).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> userService.modifyNoShow(id, req));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("Number must between 0-3", ex.getMessage());

        verify(userMapper).isIdExist(1L);
        verify(userMapper, never()).updateNoShow(1L, -1);
    }

    @Test
    void modifyNoShow_validIdSet4_updateFailed() {
        Long id = 1L;
        var req = new ModifyNoShowRequest(4);

        when(userMapper.isIdExist(id)).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> userService.modifyNoShow(id, req));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("Number must between 0-3", ex.getMessage());

        verify(userMapper).isIdExist(1L);
        verify(userMapper, never()).updateNoShow(1L, 4);
    }

    @Test
    void modifyNoShow_idNotFound_updateFailed() {
        Long id = 1L;
        var req = new ModifyNoShowRequest(0);

        when(userMapper.isIdExist(id)).thenReturn(false);

        var ex = assertThrows(BusinessException.class, () -> userService.modifyNoShow(id, req));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertEquals("User not found", ex.getMessage());

        verify(userMapper).isIdExist(1L);
        verify(userMapper, never()).updateNoShow(1L, 0);
    }

    @Test
    void modifyNoShow_userNotPassenger_updateFailed() {
        Long id = 1L;
        var req = new ModifyNoShowRequest(0);

        when(userMapper.isIdExist(id)).thenReturn(true);
        when(userMapper.updateNoShow(id, req.noShowCount())).thenReturn(false);

        var ex = assertThrows(BusinessException.class, () -> userService.modifyNoShow(id, req));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("User is not a Passenger", ex.getMessage());

        verify(userMapper).isIdExist(1L);
        verify(userMapper).updateNoShow(1L, 0);
    }
}
