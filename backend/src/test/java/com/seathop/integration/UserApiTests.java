package com.seathop.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.startsWith;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.seathop.ApiTestBase;
import com.seathop.model.Role;
import com.seathop.model.Route;
import com.seathop.model.Stop;
import com.seathop.model.User;
import com.seathop.util.SeathopUtils;

public class UserApiTests extends ApiTestBase {

        // generate a default user, auto rollback
        @BeforeEach
        void usersTableSetUp() {
                User user = new User();
                user.setEmail("default@passenger.com");
                user.setPasswordHash(passwordEncoder.encode("1234qwer"));
                user.setUsername("defaultUsername");
                user.setRole(Role.PASSENGER);
                user.setNoShowCount(0);
                user.setTokenVersion(0);
                userMapper.insert(user);
        }

        private void addStop(String name, BigDecimal lat, BigDecimal lon) {
                Stop stop = new Stop();
                stop.setName(name);
                stop.setLatitude(lat);
                stop.setLongitude(lon);
                stopMapper.insert(stop);
        }

        private void addRoute(String name) {
                Route route = new Route();
                route.setName(name);
                routeMapper.insert(route);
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
                                                jsonPath("$.username").value(userMapper
                                                                .getUserByEmail("default@passenger.com").getUsername()))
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

        // --------------------------------------------------------------------------------------------------------------
        // GET_ALL_STOPS-------------------------------------------------------------------------------------------------
        // --------------------------------------------------------------------------------------------------------------

        @Test
        void getAllStops_withAuthenticate_getSuccess() throws Exception {
                addStop("defaultStop", new BigDecimal("11"), new BigDecimal("111"));
                addStop("someWhere", new BigDecimal("67"), new BigDecimal("167"));
                String token = getTokenFor(9L, Role.PASSENGER);
                mockMvc.perform(get("/api/users/stops").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.stops[0].id").exists())
                                .andExpect(jsonPath("$.stops[0].name").value("defaultStop"))
                                .andExpect(jsonPath("$.stops[0].latitude").value(11))
                                .andExpect(jsonPath("$.stops[0].longitude").value(111))
                                .andExpect(jsonPath("$.stops[1].id").exists())
                                .andExpect(jsonPath("$.stops[1].name").value("someWhere"))
                                .andExpect(jsonPath("$.stops[1].latitude").value(67))
                                .andExpect(jsonPath("$.stops[1].longitude").value(167));
        }

        @Test
        void getAllStops_withoutAuthenticate_throwException() throws Exception {
                addStop("defaultStop", new BigDecimal("11"), new BigDecimal("111"));
                addStop("someWhere", new BigDecimal("67"), new BigDecimal("167"));
                mockMvc.perform(get("/api/users/stops")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isForbidden());
        }

        @Test
        void getAllStops_noStop_noResult() throws Exception {
                String token = getTokenFor(9L, Role.PASSENGER);
                mockMvc.perform(get("/api/users/stops").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.stops").isEmpty());
        }

        // --------------------------------------------------------------------------------------------------------------
        // GET_STOPS_BY_NAME-------------------------------------------------------------------------------------------------
        // --------------------------------------------------------------------------------------------------------------

        @Test
        void getStopsByName_uniqueName_oneResult() throws Exception {
                addStop("defaultStop", new BigDecimal("11"), new BigDecimal("11"));
                addStop("someWhere", new BigDecimal("67"), new BigDecimal("167"));
                String searchName = "someWhere";
                String token = getTokenFor(9L, Role.PASSENGER);
                mockMvc.perform(get("/api/users/stops/%s".formatted(searchName))
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.stops[0].id").exists())
                                .andExpect(jsonPath("$.stops[0].name").value("someWhere"))
                                .andExpect(jsonPath("$.stops[0].latitude").value(67))
                                .andExpect(jsonPath("$.stops[0].longitude").value(167));

        }

        @Test
        void getStopsByName_duplicateName_twoResult() throws Exception {
                addStop("defaultStop", new BigDecimal("11"), new BigDecimal("11"));
                addStop("someWhere", new BigDecimal("67"), new BigDecimal("167"));
                addStop("someWhere", new BigDecimal("-67"), new BigDecimal("-167"));
                String searchName = "someWhere";
                String token = getTokenFor(9L, Role.PASSENGER);
                mockMvc.perform(get("/api/users/stops/%s".formatted(searchName))
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.stops[0].id").exists())
                                .andExpect(jsonPath("$.stops[0].name").value("someWhere"))
                                .andExpect(jsonPath("$.stops[0].latitude").value(67))
                                .andExpect(jsonPath("$.stops[0].longitude").value(167))
                                .andExpect(jsonPath("$.stops[1].id").exists())
                                .andExpect(jsonPath("$.stops[1].name").value("someWhere"))
                                .andExpect(jsonPath("$.stops[1].latitude").value(-67))
                                .andExpect(jsonPath("$.stops[1].longitude").value(-167));

        }

        @Test
        void getStopsByName_nameNotExist_noResult() throws Exception {
                addStop("defaultStop", new BigDecimal("11"), new BigDecimal("11"));
                addStop("someWhere", new BigDecimal("67"), new BigDecimal("167"));
                String searchName = "someWhereDoesntExist";
                String token = getTokenFor(9L, Role.PASSENGER);
                mockMvc.perform(get("/api/users/stops/%s".formatted(searchName))
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.stops").isEmpty());

        }

        @Test
        void getStopsByName_noAuthenticate_throwException() throws Exception {
                addStop("defaultStop", new BigDecimal("11"), new BigDecimal("11"));
                addStop("someWhere", new BigDecimal("67"), new BigDecimal("167"));
                String searchName = "someWhere";
                mockMvc.perform(get("/api/users/stops/%s".formatted(searchName))
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isForbidden());

        }

        // --------------------------------------------------------------------------------------------------------------
        // GET_ALL_ROUTES------------------------------------------------------------------------------------------------
        // --------------------------------------------------------------------------------------------------------------

        @Test
        void getAllRoutes_withAuthenticate_getSuccess() throws Exception {
                addRoute("defaultRoute");
                addRoute("someWhere");
                String token = getTokenFor(9L, Role.PASSENGER);
                mockMvc.perform(get("/api/users/routes").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.routes[0].id").exists())
                                .andExpect(jsonPath("$.routes[0].name").value("defaultRoute"))
                                .andExpect(jsonPath("$.routes[1].id").exists())
                                .andExpect(jsonPath("$.routes[1].name").value("someWhere"));
        }

        @Test
        void getAllRoutes_noRoute_noResult() throws Exception {
                String token = getTokenFor(9L, Role.PASSENGER);
                mockMvc.perform(get("/api/users/routes").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.routes").isEmpty());
        }

        @Test
        void getAllRoutes_withoutAuthenticate_throwException() throws Exception {
                addRoute("defaultRoute");
                addRoute("someWhere");
                mockMvc.perform(get("/api/users/routes")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isForbidden());
        }

        // --------------------------------------------------------------------------------------------------------------
        // GET_ROUTES_BY_NAME--------------------------------------------------------------------------------------------
        // --------------------------------------------------------------------------------------------------------------

        @Test
        void getRoutesByName_nameExist_oneResult() throws Exception {
                addRoute("defaultRoute");
                addRoute("someWhere");
                String searchName = "someWhere";
                String token = getTokenFor(9L, Role.PASSENGER);
                mockMvc.perform(get("/api/users/routes/%s".formatted(searchName))
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.routes.length()").value(1))
                                .andExpect(jsonPath("$.routes[0].id").exists())
                                .andExpect(jsonPath("$.routes[0].name").value("someWhere"));
        }

        @Test
        void getRoutesByName_nameNotExist_noResult() throws Exception {
                addRoute("defaultRoute");
                addRoute("someWhere");
                String searchName = "someWhereDoesntExist";
                String token = getTokenFor(9L, Role.PASSENGER);
                mockMvc.perform(get("/api/users/routes/%s".formatted(searchName))
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.routes").isEmpty());
        }

        @Test
        void getRoutesByName_noAuthenticate_throwException() throws Exception {
                addRoute("defaultRoute");
                addRoute("someWhere");
                String searchName = "someWhere";
                mockMvc.perform(get("/api/users/routes/%s".formatted(searchName))
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isForbidden());
        }
}
