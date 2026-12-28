package com.seathop.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.startsWith;

import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.seathop.dto.IssuedToken;
import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;
import com.seathop.model.User;
import com.seathop.security.JwtService;
import com.seathop.util.SeathopUtils;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserApiTests {
    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserMapper userMapper;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    JwtService jwtService;

    // generate a default user, auto rollback
    @BeforeEach
    void usersTableSetUp() throws Exception {
        // username: defaultUsername
        // email: default@passenger.com
        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "default@passenger.com", "password": "1234qwer"}
                """)).andExpect(status().isOk());
        userMapper.updateUsername(userMapper.getIdByEmail("default@passenger.com"), "defaultUsername");
    }

    private String getTokenFor(Long id, Role role) {
        User user = new User();
        user.setEmail("temp@" + role.toString().toLowerCase() + ".com");
        user.setId(id);
        user.setNoShowCount(0);
        user.setPasswordHash(passwordEncoder.encode("rawPassword"));
        user.setRole(role);
        user.setTokenVersion(0);
        user.setUsername("temp");
        userMapper.insert(user);
        IssuedToken issuedToken = jwtService.generateToken(user.getId(), user.getRole().toString(),
                user.getTokenVersion());
        return issuedToken.token();
    }

    // --------------------------------------------------------------------------------------------------------------
    // REGISTER------------------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void signUp_validInfo_insertNewPassengerAndReturnToken() throws Exception {
        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "new@passenger.com", "password": "1234qwer"}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("PASSENGER"))
                .andExpect(jsonPath("$.username").value(startsWith("user_")))
                .andExpect(jsonPath("$.expiration").isNotEmpty())
                .andExpect(jsonPath("$.password").doesNotExist());
        User user = userMapper.getUserByEmail("new@passenger.com");
        assertNotNull(user);
        assertEquals("new@passenger.com", user.getEmail());
        assertEquals(Role.PASSENGER, user.getRole());
        assertEquals(0, user.getTokenVersion());
        assertEquals(0, user.getNoShowCount());
        assertNotEquals("1234qwer", user.getPasswordHash());
        assertTrue(passwordEncoder.matches("1234qwer", user.getPasswordHash()));
    }

    @Test
    void signUp_invalidEmailValidPassword_throwException() throws Exception {
        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "invalidEmailFormat", "password": "1234qwer"}
                """)).andExpect(status().isBadRequest());
        User user = userMapper.getUserByEmail("invalidEmailFormat");
        assertNull(user);
    }

    @Test
    void signUp_invalidPassword_throwException() throws Exception {
        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "new@passenger.com", "password": "非法密码(invalidPassword)"}
                """)).andExpect(status().isBadRequest());
        User user = userMapper.getUserByEmail("new@passenger.com");
        assertNull(user);
    }

    @Test
    void signUp_password16_insertNewUserAndReturnToken() throws Exception {
        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "new@passenger.com", "password": "1234567890123456"}
                """)).andExpect(status().isOk());
        User user = userMapper.getUserByEmail("new@passenger.com");
        assertNotNull(user);
        assertEquals("new@passenger.com", user.getEmail());
        assertEquals(Role.PASSENGER, user.getRole());
        assertEquals(0, user.getTokenVersion());
        assertEquals(0, user.getNoShowCount());
        assertNotEquals("1234567890123456", user.getPasswordHash());
        assertTrue(passwordEncoder.matches("1234567890123456", user.getPasswordHash()));
    }

    @Test
    void signUp_password8_insertNewUserAndReturnToken() throws Exception {
        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "new@passenger.com", "password": "12345678"}
                """)).andExpect(status().isOk());
        User user = userMapper.getUserByEmail("new@passenger.com");
        assertNotNull(user);
        assertEquals("new@passenger.com", user.getEmail());
        assertEquals(Role.PASSENGER, user.getRole());
        assertEquals(0, user.getTokenVersion());
        assertEquals(0, user.getNoShowCount());
        assertNotEquals("12345678", user.getPasswordHash());
        assertTrue(passwordEncoder.matches("12345678", user.getPasswordHash()));
    }

    @Test
    void signUp_passwordTooLong17_throwException() throws Exception {
        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "new@passenger.com", "password": "12345678901234567"}
                """)).andExpect(status().isBadRequest());
        User user = userMapper.getUserByEmail("invalidEmailFormat");
        assertNull(user);
    }

    @Test
    void signUp_passwordTooShort7_throwException() throws Exception {
        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "new@passenger.com", "password": "1234567"}
                """)).andExpect(status().isBadRequest());
        User user = userMapper.getUserByEmail("invalidEmailFormat");
        assertNull(user);
    }

    // --------------------------------------------------------------------------------------------------------------
    // Login---------------------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void signIn_invalidEmailOrPassword1_throwException() throws Exception {
        mockMvc.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "fake@passenger.com", "password": "1234qwer"}
                """)).andExpect(status().isUnauthorized());
    }

    @Test
    void signIn_invalidEmailOrPassword2_throwException() throws Exception {
        mockMvc.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "default@passenger.com", "password": "invalidPassword"}
                """)).andExpect(status().isUnauthorized());
    }

    @Test
    void signIn_validEmailAndPassowrd_throwException() throws Exception {
        mockMvc.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "default@passenger.com", "password": "1234qwer"}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("PASSENGER"))
                .andExpect(
                        jsonPath("$.username").value(userMapper.getUserByEmail("default@passenger.com").getUsername()))
                .andExpect(jsonPath("$.expiration").isNotEmpty());
    }

    // --------------------------------------------------------------------------------------------------------------
    // UPDATE_USER_INFO_(USERNAME_OR_EMAIL)--------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void updateUsername_validUsername_returnNewUsername() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newUsername": "newUsername"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("newUsername"));
        User user = userMapper.getUserById(9L);
        assertEquals("newUsername", user.getUsername());
        assertEquals("temp@passenger.com", user.getEmail());
    }

    @Test
    void updateEmail_validEmail_returnNewUsername() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newEmail": "newEmail@gmail.com"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").isEmpty());
        User user = userMapper.getUserById(9L);
        assertEquals("temp", user.getUsername());
        assertEquals("newEmail@gmail.com", user.getEmail());
    }

    @Test
    void updateUsername_usernameExist_throwException() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newUsername": "defaultUsername"}
                        """)) // usernmae exsited
                .andExpect(status().isConflict());
        User user = userMapper.getUserById(9L);
        assertEquals("temp", user.getUsername());
        assertEquals("temp@passenger.com", user.getEmail());
    }

    @Test
    void updateEmail_emailExist_throwException() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newEmail": "default@passenger.com"}
                        """)) // email exsited
                .andExpect(status().isConflict());
        User user = userMapper.getUserById(9L);
        assertEquals("temp", user.getUsername());
        assertEquals("temp@passenger.com", user.getEmail());
    }

    @Test
    void updateUsername_usernameTooLong17_throwException() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newUsername": "12345678901234567"}
                        """))
                .andExpect(status().isBadRequest());
        User user = userMapper.getUserById(9L);
        assertEquals("temp", user.getUsername());
        assertEquals("temp@passenger.com", user.getEmail());
    }

    @Test
    void updateUsername_usernameTooShort2_throwException() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newUsername": "12"}
                        """))
                .andExpect(status().isBadRequest());
        User user = userMapper.getUserById(9L);
        assertEquals("temp", user.getUsername());
        assertEquals("temp@passenger.com", user.getEmail());
    }

    @Test
    void updateUsername_usernameLen16_updateUsername() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newUsername": "1234567890123456"}
                        """))
                .andExpect(status().isOk());
        User user = userMapper.getUserById(9L);
        assertEquals("1234567890123456", user.getUsername());
        assertEquals("temp@passenger.com", user.getEmail());
    }

    @Test
    void updateUsername_usernameLen3_updateUsername() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newUsername": "123"}
                        """))
                .andExpect(status().isOk());
        User user = userMapper.getUserById(9L);
        assertEquals("123", user.getUsername());
        assertEquals("temp@passenger.com", user.getEmail());
    }

    @Test
    void updateEmail_invalidEmailFormat_throwException() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newEmail": "invalidEmailFormat"}
                        """))
                .andExpect(status().isBadRequest());
        User user = userMapper.getUserById(9L);
        assertEquals("temp", user.getUsername());
        assertEquals("temp@passenger.com", user.getEmail());
    }

    @Test
    void updateUsernameAndEmail_validUsernameInvalidEmail_throwException() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newUsername": "newUsername",newEmail": "invalidEmailFormat"}
                        """))
                .andExpect(status().isBadRequest());
        User user = userMapper.getUserById(9L);
        assertEquals("temp", user.getUsername());
        assertEquals("temp@passenger.com", user.getEmail());
    }

    @Test
    void updateUsernameAndEmail_invalidUsernameValidEmail_throwException() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newUsername": "nameIsTooLooooooong",newEmail": "new@gmail.com"}
                        """))
                .andExpect(status().isBadRequest());
        User user = userMapper.getUserById(9L);
        assertEquals("temp", user.getUsername());
        assertEquals("temp@passenger.com", user.getEmail());
    }

    @Test
    void updateUserInfo_noToken_throwException() throws Exception {
        mockMvc.perform(patch("/api/users/me").contentType(MediaType.APPLICATION_JSON).content("""
                {"newUsername": "newUsername",newEmail": "new@gmail.com"}
                """))
                .andExpect(status().isForbidden());
    }

    // --------------------------------------------------------------------------------------------------------------
    // UPDATE_PASSWORD-----------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void updatePassword_correctOldPasswordUniqueNewPassword_updateSuccess() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(put("/api/users/me/password").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"oldPassword": "rawPassword", "newPassword": "newPassword"}
                        """))
                .andExpect(status().isNoContent());
        assertTrue(passwordEncoder.matches("newPassword",
                userMapper.getUserById(9L).getPasswordHash()));
    }

    @Test
    void updatePassword_incorrectOldPasswordUniqueNewPassword_updateFailed() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(put("/api/users/me/password").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"oldPassword": "wrongPassword", "newPassword": "newPassword"}
                        """))
                .andExpect(status().isBadRequest());
        assertTrue(passwordEncoder.matches("rawPassword",
                userMapper.getUserById(9L).getPasswordHash()));
    }

    @Test
    void updatePassword_correctOldPasswordNewPasswordLen17_updateFailed() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(put("/api/users/me/password").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"oldPassword": "rawPassword", "newPassword": "12345678901234567"}
                        """))
                .andExpect(status().isBadRequest());
        assertTrue(passwordEncoder.matches("rawPassword",
                userMapper.getUserById(9L).getPasswordHash()));
    }

    @Test
    void updatePassword_correctOldPasswordNewPasswordLen7_updateFailed() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(put("/api/users/me/password").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"oldPassword": "rawPassword", "newPassword": "1234567"}
                        """))
                .andExpect(status().isBadRequest());
        assertTrue(passwordEncoder.matches("rawPassword",
                userMapper.getUserById(9L).getPasswordHash()));
    }

    @Test
    void updatePassword_correctOldPasswordNewPasswordLen16_updateSuccess() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(put("/api/users/me/password").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"oldPassword": "rawPassword", "newPassword": "1234567890123456"}
                        """))
                .andExpect(status().isNoContent());
        assertTrue(passwordEncoder.matches("1234567890123456",
                userMapper.getUserById(9L).getPasswordHash()));
    }

    @Test
    void updatePassword_correctOldPasswordNewPasswordLen8_updateSuccess() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(put("/api/users/me/password").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"oldPassword": "rawPassword", "newPassword": "12345678"}
                        """))
                .andExpect(status().isNoContent());
        assertTrue(passwordEncoder.matches("12345678",
                userMapper.getUserById(9L).getPasswordHash()));
    }

    @Test
    void updatePassword_noToken_updateFailed() throws Exception {
        mockMvc.perform(put("/api/users/me/password")
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"oldPassword": "rawPassword", "newPassword": "12345678"}
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void updatePassword_illegalToken_updateFailed() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        String illegalToken = SeathopUtils.randomString(token.length());
        mockMvc.perform(put("/api/users/me/password").header("Authorization", "Bearer " + illegalToken)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"oldPassword": "rawPassword", "newPassword": "12345678"}
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void updatePassword_tryToUpdateUseOldToken_updateFailed() throws Exception {
        String oldToken = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(put("/api/users/me/password").header("Authorization", "Bearer " + oldToken)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"oldPassword": "rawPassword", "newPassword": "newPassword"}
                        """))
                .andExpect(status().isNoContent());
        mockMvc.perform(patch("/api/users/me").header("Authorization", "Bearer " + oldToken)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"newUsername": "newUsername"}
                        """))
                .andExpect(status().isForbidden());
        assertNotEquals("newUsername", userMapper.getUserById(9L).getUsername());
    }

    // --------------------------------------------------------------------------------------------------------------
    // Driver_SIGN_UP------------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void driverSignUp_adminTokenValidInfo_signUpSuccess() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/drivers").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@driver.com", "password": "1234qwer"}
                        """))
                .andExpect(status().isCreated());
        User user = userMapper.getUserByEmail("new@driver.com");
        assertEquals(Role.DRIVER, user.getRole());
        assertTrue(passwordEncoder.matches("1234qwer", user.getPasswordHash()));
    }

    @Test
    void driverSignUp_adminTokenEmailExist_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/drivers").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "default@passenger.com", "password": "1234qwer"}
                        """))
                .andExpect(status().isConflict());
        User user = userMapper.getUserByEmail("default@passenger.com");
        assertNotEquals(9L, user.getId());
    }

    @Test
    void driverSignUp_adminTokenIlegalEmailFormat_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/drivers").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "ilegalEmailFormat", "password": "1234qwer"}
                        """))
                .andExpect(status().isBadRequest());
        User user = userMapper.getUserByEmail("ilegalEmailFormat");
        assertNull(user);
    }

    @Test
    void driverSignUp_adminTokenPasswordLen7_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/drivers").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@driver.com", "password": "1234567"}
                        """))
                .andExpect(status().isBadRequest());
        User user = userMapper.getUserByEmail("new@driver.com");
        assertNull(user);
    }

    @Test
    void driverSignUp_adminTokenPasswordLen17_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/drivers").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@driver.com", "password": "12345678901234567"}
                        """))
                .andExpect(status().isBadRequest());
        User user = userMapper.getUserByEmail("new@driver.com");
        assertNull(user);
    }

    @Test
    void driverSignUp_adminTokenPasswordLen8_signUpSuccess() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/drivers").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@driver.com", "password": "12345678"}
                        """))
                .andExpect(status().isCreated());
        User user = userMapper.getUserByEmail("new@driver.com");
        assertNotNull(user);
    }

    @Test
    void driverSignUp_adminTokenPasswordLen16_signUpSuccess() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/drivers").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@driver.com", "password": "1234567890123456"}
                        """))
                .andExpect(status().isCreated());
        User user = userMapper.getUserByEmail("new@driver.com");
        assertNotNull(user);
    }

    @Test
    void driverSignUp_passengerToken_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(post("/api/admin/drivers").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@driver.com", "password": "1234qwer"}
                        """))
                .andExpect(status().isForbidden());
        User user = userMapper.getUserByEmail("new@driver.com");
        assertNull(user);
    }

    @Test
    void driverSignUp_driverToken_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.DRIVER);
        mockMvc.perform(post("/api/admin/drivers").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@driver.com", "password": "1234qwer"}
                        """))
                .andExpect(status().isForbidden());
        User user = userMapper.getUserByEmail("new@driver.com");
        assertNull(user);
    }

    @Test
    void driverSignUp_superAdminToken_signUpSuccess() throws Exception {
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(post("/api/admin/drivers").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@driver.com", "password": "1234qwer"}
                        """))
                .andExpect(status().isCreated());
        User user = userMapper.getUserByEmail("new@driver.com");
        assertNotNull(user);
    }

    // --------------------------------------------------------------------------------------------------------------
    // MODIFY_NO_SHOW------------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void modifyNoSHow_adminTokenSet3_modifySuccess() throws Exception {
        Long targetUserId = userMapper.getIdByEmail("default@passenger.com");
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/users/{id}", targetUserId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"noShowCount": 3}
                        """))
                .andExpect(status().isNoContent());
        assertEquals(3, userMapper.getUserByEmail("default@passenger.com").getNoShowCount());
    }

    @Test
    void modifyNoSHow_adminTokenSet0_modifySuccess() throws Exception {
        Long targetUserId = userMapper.getIdByEmail("default@passenger.com");
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/users/{id}", targetUserId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"noShowCount": 0}
                        """))
                .andExpect(status().isNoContent());
        assertEquals(0, userMapper.getUserByEmail("default@passenger.com").getNoShowCount());
    }

    @Test
    void modifyNoSHow_adminTokenSet4_modifyFailed() throws Exception {
        Long targetUserId = userMapper.getIdByEmail("default@passenger.com");
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/users/{id}", targetUserId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"noShowCount": 4}
                        """))
                .andExpect(status().isBadRequest());
        assertNotEquals(4, userMapper.getUserByEmail("default@passenger.com").getNoShowCount());
    }

    @Test
    void modifyNoSHow_adminTokenSetNeg1_modifyFailed() throws Exception {
        Long targetUserId = userMapper.getIdByEmail("default@passenger.com");
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/users/{id}", targetUserId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"noShowCount": -1}
                        """))
                .andExpect(status().isBadRequest());
        assertNotEquals(-1, userMapper.getUserByEmail("default@passenger.com").getNoShowCount());
    }

    @Test
    void modifyNoSHow_superAdminToken_modifySuccess() throws Exception {
        Long targetUserId = userMapper.getIdByEmail("default@passenger.com");
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(patch("/api/admin/users/{id}", targetUserId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"noShowCount": 2}
                        """))
                .andExpect(status().isNoContent());
        assertEquals(2, userMapper.getUserByEmail("default@passenger.com").getNoShowCount());
    }

    @Test
    void modifyNoSHow_driverToken_modifyFailed() throws Exception {
        Long targetUserId = userMapper.getIdByEmail("default@passenger.com");
        String token = getTokenFor(9L, Role.DRIVER);
        mockMvc.perform(patch("/api/admin/users/{id}", targetUserId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"noShowCount": 2}
                        """))
                .andExpect(status().isForbidden());
        assertNotEquals(2, userMapper.getUserByEmail("default@passenger.com").getNoShowCount());
    }

    @Test
    void modifyNoSHow_passengerToken_modifyFailed() throws Exception {
        Long targetUserId = userMapper.getIdByEmail("default@passenger.com");
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/admin/users/{id}", targetUserId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"noShowCount": 2}
                        """))
                .andExpect(status().isForbidden());
        assertNotEquals(2, userMapper.getUserByEmail("default@passenger.com").getNoShowCount());
    }

    // --------------------------------------------------------------------------------------------------------------
    // ADMIN_SIGN_UP--------------------------------------------------------_----------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void adminSignUp_superAdminTokenValidInfo_signUpSuccess() throws Exception {
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(post("/api/super-admin/admins").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@admin.com", "password": "1234qwer"}
                        """))
                .andExpect(status().isCreated());
        User user = userMapper.getUserByEmail("new@admin.com");
        assertEquals(Role.ADMIN, user.getRole());
        assertTrue(passwordEncoder.matches("1234qwer", user.getPasswordHash()));
    }

    @Test
    void adminSignUp_superAdminEmailexist_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(post("/api/super-admin/admins").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "default@passenger.com", "password": "1234qwer"}
                        """))
                .andExpect(status().isConflict());
        User user = userMapper.getUserByEmail("default@passenger.com");
        assertNotEquals(Role.ADMIN, user.getRole());
    }

    @Test
    void adminSignUp_superAdminTokenIlegalEmailFormat_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(post("/api/super-admin/admins").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "ilegalEmailFormat", "password": "1234qwer"}
                        """))
                .andExpect(status().isBadRequest());
        User user = userMapper.getUserByEmail("ilegalEmailFormat");
        assertNull(user);
    }

    @Test
    void adminSignUp_superAdminTokenPasswordLen7_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(post("/api/super-admin/admins").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@admin.com", "password": "1234567"}
                        """))
                .andExpect(status().isBadRequest());
        User user = userMapper.getUserByEmail("new@admin.com");
        assertNull(user);
    }

    @Test
    void adminSignUp_superAdminTokenPasswordLen17_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(post("/api/super-admin/admins").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@admin.com", "password": "12345678901234567"}
                        """))
                .andExpect(status().isBadRequest());
        User user = userMapper.getUserByEmail("new@admin.com");
        assertNull(user);
    }

    @Test
    void adminSignUp_superAdminTokenPasswordLen8_signUpSuccess() throws Exception {
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(post("/api/super-admin/admins").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@admin.com", "password": "12345678"}
                        """))
                .andExpect(status().isCreated());
        User user = userMapper.getUserByEmail("new@admin.com");
        assertNotNull(user);
    }

    @Test
    void adminSignUp_superAdminTokenPasswordLen16_signUpSuccess() throws Exception {
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(post("/api/super-admin/admins").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@admin.com", "password": "1234567890123456"}
                        """))
                .andExpect(status().isCreated());
        User user = userMapper.getUserByEmail("new@admin.com");
        assertNotNull(user);
    }

    @Test
    void adminSignUp_passengerToken_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(post("/api/super-admin/admins").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@admin.com", "password": "1234qwer"}
                        """))
                .andExpect(status().isForbidden());
        User user = userMapper.getUserByEmail("new@admin.com");
        assertNull(user);
    }

    @Test
    void adminSignUp_driverToken_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.DRIVER);
        mockMvc.perform(post("/api/super-admin/admins").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@admin.com", "password": "1234qwer"}
                        """))
                .andExpect(status().isForbidden());
        User user = userMapper.getUserByEmail("new@admin.com");
        assertNull(user);
    }

    @Test
    void driverSignUp_adminToken_signUpFailed() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/super-admin/admins").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "new@admin.com", "password": "1234qwer"}
                        """))
                .andExpect(status().isForbidden());
        User user = userMapper.getUserByEmail("new@admin.com");
        assertNull(user);
    }
}
