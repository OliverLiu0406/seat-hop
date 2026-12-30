package com.seathop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.seathop.dto.*;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.RouteMapper;
import com.seathop.mapper.StopMapper;
import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;
import com.seathop.model.Route;
import com.seathop.model.Stop;
import com.seathop.model.User;
import com.seathop.security.JwtService;

@ExtendWith(MockitoExtension.class)
public class UserServiceTests {
    @Mock
    UserMapper userMapper;
    @Mock
    StopMapper stopMapper;
    @Mock
    RouteMapper routeMapper;
    @Mock
    JwtService jwtService;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    AuthenticationManager authenticationManager;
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
    void addNewPassenger_validEmailAndPassword_insertNewPassenger() {
        when(userMapper.isEmailExist("mockEmail@example.com")).thenReturn(false); // email not exist
        when(passwordEncoder.encode("rawPassword")).thenReturn("encrypedPassword");
        when(jwtService.generateToken(any(), any(), any())).thenReturn(new IssuedToken("fakeToken", 1970L));
        when(userMapper.insert(any(User.class))).thenReturn(1); // insert 1 user
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");
        var result = userService.addNewPassenger(req);

        assertEquals("fakeToken", result.token());
        assertEquals("PASSENGER", result.role());
        assertEquals(13, result.username().length()); // default username: user_{8 random chars}
        assertEquals(1970L, result.expiration());

        verify(userMapper).isEmailExist("mockEmail@example.com");
        verify(userMapper).insert(captor.capture());

        User newUser = captor.getValue();
        assertEquals(13, newUser.getUsername().length());
        assertEquals("mockEmail@example.com", newUser.getEmail());
        assertEquals("encrypedPassword", newUser.getPasswordHash());
        assertEquals(Role.PASSENGER, newUser.getRole());
        assertEquals(0, newUser.getNoShowCount());
        assertEquals(null, newUser.getSuspendedUntil());
        assertEquals(0, newUser.getTokenVersion());
    }

    @Test
    void addNewPassenger_emailExisted_throwException() {
        when(userMapper.isEmailExist("mockEmail@example.com")).thenReturn(true); // email exist

        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");

        var ex = assertThrows(BusinessException.class, () -> userService.addNewPassenger(req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Email has already registered", ex.getMessage());

        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void validateUserSignIn_validInfo_loginSuccessAndReturnToken() {
        User user = setUpPassenger();

        when(userMapper.getUserByEmail("mockEmail@example.com")).thenReturn(user);
        when(jwtService.generateToken(user.getId(), user.getRole().toString(), user.getTokenVersion()))
                .thenReturn(new IssuedToken("token", 1970L));

        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");
        var result = userService.validateUserSignIn(req);

        assertEquals("token", result.token());
        assertEquals("PASSENGER", result.role());
        assertEquals("user_example", result.username());
        assertEquals(1970L, result.expiration());

        verify(authenticationManager).authenticate(any());
    }

    @Test
    void validateUserSignIn_wrongUsernamePassword_loginFailed() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException(null));

        var req = new LoginOrRegisterRequest("mockEmail@example.com", "rawPassword");
        var ex = assertThrows(BusinessException.class, () -> userService.validateUserSignIn(req));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
        assertEquals("Wrong email or password", ex.getMessage());
    }

    @Test
    void updateUserInfo_validUsernameEmptyEmail_updateUsernameOnly() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest("newUsername", null);

        when(userMapper.isUsernameExist(req.newUsername())).thenReturn(false);
        when(userMapper.updateUsername(user.getId(), req.newUsername())).thenReturn(1);

        userService.updateUserInfo(user.getId(), req);

        verify(userMapper).updateUsername(user.getId(), req.newUsername());
        verify(userMapper, never()).updateUserEmail(any(), any());
    }

    @Test
    void updateUserInfo_validEmailEmptyUsername_updateEmailOnly() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest(null, "newemail@example.com");

        when(userMapper.isEmailExist(req.newEmail())).thenReturn(false);
        when(userMapper.updateUserEmail(user.getId(), req.newEmail())).thenReturn(1);

        userService.updateUserInfo(user.getId(), req);

        verify(userMapper).updateUserEmail(user.getId(), req.newEmail());
        verify(userMapper, never()).updateUsername(any(), any());
    }

    @Test
    void updateUserInfo_noInput_nothingUpdate() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest(null, null);

        userService.updateUserInfo(user.getId(), req);

        verify(userMapper, never()).updateUsername(any(), any());
        verify(userMapper, never()).updateUserEmail(any(), any());
    }

    @Test
    void updateUserInfo_validUsernameValidEmail_updateBoth() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest("newUsername", "newemail@example.com");

        when(userMapper.updateUsername(user.getId(), req.newUsername())).thenReturn(1);
        when(userMapper.updateUserEmail(user.getId(), req.newEmail())).thenReturn(1);
        when(userMapper.isUsernameExist(req.newUsername())).thenReturn(false);
        when(userMapper.isEmailExist(req.newEmail())).thenReturn(false);

        userService.updateUserInfo(user.getId(), req);

        verify(userMapper).updateUsername(user.getId(), req.newUsername());
        verify(userMapper).updateUserEmail(user.getId(), req.newEmail());
    }

    @Test
    void updateUserInfo_invalidUsernameEmptyEmail_throwBussinessException() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest("newUsername", null);

        when(userMapper.isUsernameExist(req.newUsername())).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> userService.updateUserInfo(user.getId(), req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Username has already taken", ex.getMessage());

        verify(userMapper, never()).updateUsername(any(), any());
        verify(userMapper, never()).updateUserEmail(any(), any());
    }

    @Test
    void updateUserInfo_invalidEmailEmptyUsername_throwBussinessException() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest(null, "newemail@example.com");

        when(userMapper.isEmailExist(req.newEmail())).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> userService.updateUserInfo(user.getId(), req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Email has already taken", ex.getMessage());

        verify(userMapper, never()).updateUsername(any(), any());
        verify(userMapper, never()).updateUserEmail(any(), any());
    }

    @Test
    void updateUserInfo_invalidUsernameInvalidEmail_throwBussinessException() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest("newUsername", "newemail@example.com");

        when(userMapper.isUsernameExist(req.newUsername())).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> userService.updateUserInfo(user.getId(), req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Username has already taken", ex.getMessage());

        verify(userMapper, never()).updateUsername(any(), any());
        verify(userMapper, never()).updateUserEmail(any(), any());
    }

    @Test
    void updateUserInfo_validUsernameInvalidEmail_throwBussinessException() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest("newUsername", "newemail@example.com");

        when(userMapper.isUsernameExist(req.newUsername())).thenReturn(false);
        when(userMapper.isEmailExist(req.newEmail())).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> userService.updateUserInfo(user.getId(), req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Email has already taken", ex.getMessage());

        verify(userMapper, never()).updateUsername(any(), any());
        verify(userMapper, never()).updateUserEmail(any(), any());
    }

    @Test
    void updateUserInfo_invalidUsernameValidEmail_throwBussinessException() {
        User user = setUpPassenger();

        var req = new UpdateUserInfoRequest("newUsername", "newemail@example.com");

        when(userMapper.isUsernameExist(req.newUsername())).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> userService.updateUserInfo(user.getId(), req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Username has already taken", ex.getMessage());

        verify(userMapper, never()).updateUsername(any(), any());
        verify(userMapper, never()).updateUserEmail(any(), any());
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

    @Test
    void getAllStops_stopsExist_returnAllStops() {
        Stop stop1 = new Stop(1L, "defaultStop", new BigDecimal(11), new BigDecimal(111), null, null);
        Stop stop2 = new Stop(2L, "someWhere", new BigDecimal(21), new BigDecimal(211), null, null);

        when(stopMapper.getAllStops()).thenReturn(List.of(stop1, stop2));

        var result = userService.getAllStops();

        assertEquals(List.of(stop1, stop2), result.stops());
    }

    @Test
    void getStopsByName_nameExist_returnStops() {
        Stop stop = new Stop(1L, "someWhere", new BigDecimal(11), new BigDecimal(111), null, null);

        when(stopMapper.getAllStopsByName("someWhere")).thenReturn(List.of(stop));

        var result = userService.getStopsByName("someWhere");

        assertEquals(List.of(stop), result.stops());
    }

    @Test
    void getStopsByName_nameNotExist_returnEmptyList() {
        when(stopMapper.getAllStopsByName("someWhereDoesntExist")).thenReturn(List.of());

        var result = userService.getStopsByName("someWhereDoesntExist");

        assertEquals(0, result.stops().size());
    }

    @Test
    void getAllRoutes_routesExist_returnAllRoutes() {
        Route route1 = new Route(1L, "defaultRoute", null, null);
        Route route2 = new Route(2L, "someWhere", null, null);

        when(routeMapper.getAllRoutes()).thenReturn(List.of(route1, route2));

        var result = userService.getAllRoutes();

        assertEquals(List.of(route1, route2), result.routes());
    }

    @Test
    void getRoutesByName_nameExist_returnRoutes() {
        Route route = new Route(1L, "someWhere", null, null);

        when(routeMapper.getAllRoutesByName("someWhere")).thenReturn(List.of(route));

        var result = userService.getRoutesByName("someWhere");

        assertEquals(List.of(route), result.routes());
    }

    @Test
    void getRoutesByName_nameNotExist_returnEmptyList() {
        when(routeMapper.getAllRoutesByName("someWhereDoesntExist")).thenReturn(List.of());

        var result = userService.getRoutesByName("someWhereDoesntExist");

        assertEquals(0, result.routes().size());
    }
}
