package com.seathop.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.seathop.ApiTestBase;
import com.seathop.model.Role;
import com.seathop.model.Stop;;

public class StopApiTest extends ApiTestBase {

        @BeforeEach
        // generate a default stop, auto rollback
        void stopTableSetUp() {
                Stop stop = new Stop(null, "defaultStop", new BigDecimal("11"), new BigDecimal("111"), null, null);
                stopMapper.insert(stop);
        }

        private void addStop(String name, BigDecimal lat, BigDecimal lon) {
                Stop stop = new Stop();
                stop.setName(name);
                stop.setLatitude(lat);
                stop.setLongitude(lon);
                stopMapper.insert(stop);
        }

        // --------------------------------------------------------------------------------------------------------------
        // CREATE_NEW_STOP-----------------------------------------------------------------------------------------------
        // --------------------------------------------------------------------------------------------------------------

        @Test
        void addStop_uniqueLatLon_addSuccess() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                mockMvc.perform(post("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "somewhere", "latitude": "12", "longitude": "123"}
                                                """))
                                .andExpect(status().isNoContent());

                Stop stop = stopMapper.findStopByName("somewhere").get(0);

                assertEquals("somewhere", stop.getName());
                assertEquals(0, new BigDecimal("12").compareTo(stop.getLatitude()));
                assertEquals(0, new BigDecimal("123").compareTo(stop.getLongitude()));
        }

        @Test
        void addStop_duplicateLatLon_addFailed() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                mockMvc.perform(post("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "somewhere", "latitude": "11", "longitude": "111"}
                                                """))
                                .andExpect(status().isConflict());

                assertEquals(0, stopMapper.findStopByName("somewhere").size());
        }

        @Test
        void addStop_superAdminTokenValidInfo_addSuccess() throws Exception {
                String token = getTokenFor(9L, Role.SUPER_ADMIN);
                mockMvc.perform(post("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "somewhere", "latitude": "12", "longitude": "123"}
                                                """))
                                .andExpect(status().isNoContent());

                Stop stop = stopMapper.findStopByName("somewhere").get(0);

                assertEquals("somewhere", stop.getName());
                assertEquals(0, new BigDecimal("12").compareTo(stop.getLatitude()));
                assertEquals(0, new BigDecimal("123").compareTo(stop.getLongitude()));
        }

        @Test
        void addStop_driverTokenValidInfo_addFailed() throws Exception {
                String token = getTokenFor(9L, Role.DRIVER);
                mockMvc.perform(post("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "somewhere", "latitude": "12", "longitude": "123"}
                                                """))
                                .andExpect(status().isForbidden());

                assertEquals(0, stopMapper.findStopByName("somewhere").size());
        }

        @Test
        void addStop_passengerTokenValidInfo_addFailed() throws Exception {
                String token = getTokenFor(9L, Role.PASSENGER);
                mockMvc.perform(post("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "somewhere", "latitude": "12", "longitude": "123"}
                                                """))
                                .andExpect(status().isForbidden());

                assertEquals(0, stopMapper.findStopByName("somewhere").size());
        }

        // --------------------------------------------------------------------------------------------------------------
        // MODIFY_STOP---------------------------------------------------------------------------------------------------
        // --------------------------------------------------------------------------------------------------------------

        @Test
        void modifyStop_uniqueLatLon1_modifySuccess() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(patch("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s, "name": "%s", "latitude": %s, "longitude": %s}
                                                """.formatted(id, "newName", new BigDecimal(88), new BigDecimal(99))))
                                .andExpect(status().isNoContent());

                Stop stop = stopMapper.findStopById(id);

                assertEquals("newName", stop.getName());
                assertEquals(0, new BigDecimal("88").compareTo(stop.getLatitude()));
                assertEquals(0, new BigDecimal("99").compareTo(stop.getLongitude()));
        }

        @Test
        void modifyStop_uniqueLatLon2_modifySuccess() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(patch("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s, "name": "%s", "longitude": %s}
                                                """.formatted(id, "newName", new BigDecimal(99))))
                                .andExpect(status().isNoContent());

                Stop stop = stopMapper.findStopById(id);

                assertEquals("newName", stop.getName());
                assertEquals(0, new BigDecimal("11").compareTo(stop.getLatitude()));
                assertEquals(0, new BigDecimal("99").compareTo(stop.getLongitude()));
        }

        @Test
        void modifyStop_uniqueLatLon3_modifySuccess() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(patch("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s, "name": "%s", "latitude": %s}
                                                """.formatted(id, "newName", new BigDecimal(88))))
                                .andExpect(status().isNoContent());

                Stop stop = stopMapper.findStopById(id);

                assertEquals("newName", stop.getName());
                assertEquals(0, new BigDecimal("88").compareTo(stop.getLatitude()));
                assertEquals(0, new BigDecimal("111").compareTo(stop.getLongitude()));
        }

        @Test
        void modifyStop_uniqueLatLon4_modifySuccess() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(patch("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s, "latitude": %s, "longitude": %s}
                                                """.formatted(id, new BigDecimal(88), new BigDecimal("99"))))
                                .andExpect(status().isNoContent());

                Stop stop = stopMapper.findStopById(id);

                assertEquals("defaultStop", stop.getName());
                assertEquals(0, new BigDecimal("88").compareTo(stop.getLatitude()));
                assertEquals(0, new BigDecimal("99").compareTo(stop.getLongitude()));
        }

        @Test
        void modifyStop_duplicateLatLon1_throwException() throws Exception {
                addStop("somewhere", new BigDecimal(67), new BigDecimal(167));
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(patch("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s, "name": "%s", "latitude": %s, "longitude": %s}
                                                """.formatted(id, "newName", new BigDecimal(67), new BigDecimal(167))))
                                .andExpect(status().isConflict());

                Stop stop = stopMapper.findStopById(id);

                assertEquals("defaultStop", stop.getName());
                assertEquals(0, new BigDecimal("11").compareTo(stop.getLatitude()));
                assertEquals(0, new BigDecimal("111").compareTo(stop.getLongitude()));
        }

        @Test
        void modifyStop_duplicateLatLon2_throwException() throws Exception {
                addStop("somewhere1", new BigDecimal(67), new BigDecimal(167));
                addStop("somewhere2", new BigDecimal(67), new BigDecimal(-167));
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = stopMapper.findIdByName("somewhere2").get(0);
                mockMvc.perform(patch("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s, "name": "%s", "longitude": %s}
                                                """.formatted(id, "newName", new BigDecimal(167))))
                                .andExpect(status().isConflict());

                Stop stop = stopMapper.findStopById(id);

                assertEquals("somewhere2", stop.getName());
                assertEquals(0, new BigDecimal("67").compareTo(stop.getLatitude()));
                assertEquals(0, new BigDecimal("-167").compareTo(stop.getLongitude()));
        }

        @Test
        void modifyStop_superAdminValidInfo_modifySuccess() throws Exception {
                String token = getTokenFor(9L, Role.SUPER_ADMIN);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(patch("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s, "name": "%s", "latitude": %s, "longitude": %s}
                                                """.formatted(id, "newName", new BigDecimal(88), new BigDecimal(99))))
                                .andExpect(status().isNoContent());

                Stop stop = stopMapper.findStopById(id);

                assertEquals("newName", stop.getName());
                assertEquals(0, new BigDecimal("88").compareTo(stop.getLatitude()));
                assertEquals(0, new BigDecimal("99").compareTo(stop.getLongitude()));
        }

        @Test
        void modifyStop_driverValidInfo_throwException() throws Exception {
                String token = getTokenFor(9L, Role.DRIVER);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(patch("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s, "name": "%s", "latitude": %s, "longitude": %s}
                                                """.formatted(id, "newName", new BigDecimal(88), new BigDecimal(99))))
                                .andExpect(status().isForbidden());

                Stop stop = stopMapper.findStopById(id);

                assertEquals("defaultStop", stop.getName());
                assertEquals(0, new BigDecimal("11").compareTo(stop.getLatitude()));
                assertEquals(0, new BigDecimal("111").compareTo(stop.getLongitude()));
        }

        @Test
        void modifyStop_passengerValidInfo_throwException() throws Exception {
                String token = getTokenFor(9L, Role.PASSENGER);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(patch("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s, "name": "%s", "latitude": %s, "longitude": %s}
                                                """.formatted(id, "newName", new BigDecimal(88), new BigDecimal(99))))
                                .andExpect(status().isForbidden());

                Stop stop = stopMapper.findStopById(id);

                assertEquals("defaultStop", stop.getName());
                assertEquals(0, new BigDecimal("11").compareTo(stop.getLatitude()));
                assertEquals(0, new BigDecimal("111").compareTo(stop.getLongitude()));
        }

        @Test
        void modifyStop_stopNotExist_throwException() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = 999L;
                mockMvc.perform(patch("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s, "name": "%s", "latitude": %s, "longitude": %s}
                                                """.formatted(id, "newName", new BigDecimal(88), new BigDecimal(99))))
                                .andExpect(status().isNotFound());

                Stop stop = stopMapper.findStopById(id);

                assertNull(stop);
        }

        // --------------------------------------------------------------------------------------------------------------
        // DELETE_STOP---------------------------------------------------------------------------------------------------
        // --------------------------------------------------------------------------------------------------------------

        @Test
        void deleteStop_stopExist_deleteSuccess() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(delete("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s}
                                                """.formatted(id)))
                                .andExpect(status().isNoContent());

                Stop stop = stopMapper.findStopById(id);

                assertNull(stop);
        }

        @Test
        void deleteStop_superAdminStopExist_deleteSuccess() throws Exception {
                String token = getTokenFor(9L, Role.SUPER_ADMIN);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(delete("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s}
                                                """.formatted(id)))
                                .andExpect(status().isNoContent());

                Stop stop = stopMapper.findStopById(id);

                assertNull(stop);
        }

        @Test
        void deleteStop_driverStopExist_throwException() throws Exception {
                String token = getTokenFor(9L, Role.DRIVER);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(delete("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s}
                                                """.formatted(id)))
                                .andExpect(status().isForbidden());

                Stop stop = stopMapper.findStopById(id);

                assertNotNull(stop);
        }

        @Test
        void deleteStop_passengerStopExist_throwException() throws Exception {
                String token = getTokenFor(9L, Role.PASSENGER);
                Long id = stopMapper.findIdByName("defaultStop").get(0);
                mockMvc.perform(delete("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s}
                                                """.formatted(id)))
                                .andExpect(status().isForbidden());

                Stop stop = stopMapper.findStopById(id);

                assertNotNull(stop);
        }

        @Test
        void deleteStop_stopNotExist_throwException() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = 999L;
                mockMvc.perform(delete("/api/admin/stops/stop").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"id": %s}
                                                """.formatted(id)))
                                .andExpect(status().isNotFound());

                Stop stop = stopMapper.findStopById(id);

                assertNull(stop);
        }
}
