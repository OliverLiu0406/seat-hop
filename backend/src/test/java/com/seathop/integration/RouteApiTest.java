package com.seathop.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.seathop.ApiTestBase;
import com.seathop.model.Role;
import com.seathop.model.Route;
import com.seathop.model.RouteStop;
import com.seathop.model.Stop;
import com.seathop.model.TimetableEntry;
import com.seathop.model.Weekday;

public class RouteApiTest extends ApiTestBase {

        @BeforeEach
        // generate a default route, auto rollback
        void routeTableSetUp() {
                Route route = new Route(null, "defaultRoute", null, null);
                routeMapper.insert(route);
        }

        private void addRoute(String name) {
                Route route = new Route();
                route.setName(name);
                routeMapper.insert(route);
        }

        // add a new stop at the end of a route without stops
        private Long addRouteStop(Long routeId) {
                Stop stop = new Stop(null, "defaultStop", new BigDecimal("11"), new BigDecimal("111"), null, null);
                stopMapper.insert(stop);
                routeStopMapper.insert(new RouteStop(routeId, stop.getId(), 1, 0));
                return stop.getId();
        }

        private void addTimetableEntry(Long routeId) {
                TimetableEntry entry = new TimetableEntry();
                entry.setRouteId(routeId);
                entry.setWeekday(Weekday.MONDAY);
                entry.setDepartureTime(LocalTime.of(8, 30));
                entry.setCapacity(20);
                entry.setIsActive(true);
                timetableEntryMapper.insert(entry);
        }

        // --------------------------------------------------------------------------------------------------------------
        // CREATE_NEW_ROUTE----------------------------------------------------------------------------------------------
        // --------------------------------------------------------------------------------------------------------------

        @Test
        void addRoute_uniqueName_addSuccess() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                mockMvc.perform(post("/api/admin/routes").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "somewhere"}
                                                """))
                                .andExpect(status().isNoContent());

                Route route = routeMapper.getAllRoutesByName("somewhere").get(0);

                assertEquals("somewhere", route.getName());
        }

        @Test
        void addRoute_duplicateName_addFailed() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                mockMvc.perform(post("/api/admin/routes").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "defaultRoute"}
                                                """))
                                .andExpect(status().isConflict());

                assertEquals(1, routeMapper.getAllRoutesByName("defaultRoute").size());
        }

        @Test
        void addRoute_duplicateNameDifferentCase_addFailed() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                mockMvc.perform(post("/api/admin/routes").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "DEFAULTROUTE"}
                                                """))
                                .andExpect(status().isConflict());

                assertEquals(1, routeMapper.getAllRoutesByName("defaultRoute").size());
        }

        @Test
        void addRoute_nullName_addFailed() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                int routeCount = routeMapper.getAllRoutes().size();
                mockMvc.perform(post("/api/admin/routes").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {}
                                                """))
                                .andExpect(status().isBadRequest());

                assertEquals(routeCount, routeMapper.getAllRoutes().size());
        }

        @Test
        void addRoute_blankName_addFailed() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                int routeCount = routeMapper.getAllRoutes().size();
                mockMvc.perform(post("/api/admin/routes").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "   "}
                                                """))
                                .andExpect(status().isBadRequest());

                assertEquals(routeCount, routeMapper.getAllRoutes().size());
        }

        @Test
        void addRoute_nameTooLong_addFailed() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                int routeCount = routeMapper.getAllRoutes().size();
                mockMvc.perform(post("/api/admin/routes").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("a".repeat(101))))
                                .andExpect(status().isBadRequest());

                assertEquals(routeCount, routeMapper.getAllRoutes().size());
        }

        @Test
        void addRoute_superAdminTokenValidInfo_addSuccess() throws Exception {
                String token = getTokenFor(9L, Role.SUPER_ADMIN);
                mockMvc.perform(post("/api/admin/routes").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "somewhere"}
                                                """))
                                .andExpect(status().isNoContent());

                Route route = routeMapper.getAllRoutesByName("somewhere").get(0);

                assertEquals("somewhere", route.getName());
        }

        @Test
        void addRoute_driverTokenValidInfo_addFailed() throws Exception {
                String token = getTokenFor(9L, Role.DRIVER);
                mockMvc.perform(post("/api/admin/routes").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "somewhere"}
                                                """))
                                .andExpect(status().isForbidden());

                assertEquals(0, routeMapper.getAllRoutesByName("somewhere").size());
        }

        @Test
        void addRoute_passengerTokenValidInfo_addFailed() throws Exception {
                String token = getTokenFor(9L, Role.PASSENGER);
                mockMvc.perform(post("/api/admin/routes").header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "somewhere"}
                                                """))
                                .andExpect(status().isForbidden());

                assertEquals(0, routeMapper.getAllRoutesByName("somewhere").size());
        }

        // --------------------------------------------------------------------------------------------------------------
        // MODIFY_ROUTE--------------------------------------------------------------------------------------------------
        // --------------------------------------------------------------------------------------------------------------

        @Test
        void modifyRoute_uniqueName_modifySuccess() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("newName")))
                                .andExpect(status().isNoContent());

                Route route = routeMapper.getRouteById(id);

                assertEquals("newName", route.getName());
        }

        @Test
        void modifyRoute_sameName_modifySuccess() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("defaultRoute")))
                                .andExpect(status().isNoContent());

                Route route = routeMapper.getRouteById(id);

                assertEquals("defaultRoute", route.getName());
        }

        @Test
        void modifyRoute_sameNameDifferentCase_modifySuccess() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("DefaultRoute")))
                                .andExpect(status().isNoContent());

                Route route = routeMapper.getRouteById(id);

                assertEquals("DefaultRoute", route.getName());
        }

        @Test
        void modifyRoute_duplicateName_throwException() throws Exception {
                addRoute("somewhere");
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("somewhere")))
                                .andExpect(status().isConflict());

                Route route = routeMapper.getRouteById(id);

                assertEquals("defaultRoute", route.getName());
        }

        @Test
        void modifyRoute_nullName_throwException() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {}
                                                """))
                                .andExpect(status().isBadRequest());

                Route route = routeMapper.getRouteById(id);

                assertEquals("defaultRoute", route.getName());
        }

        @Test
        void modifyRoute_emptyName_throwException() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("")))
                                .andExpect(status().isBadRequest());

                Route route = routeMapper.getRouteById(id);

                assertEquals("defaultRoute", route.getName());
        }

        @Test
        void modifyRoute_blankName_throwException() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("   ")))
                                .andExpect(status().isBadRequest());

                Route route = routeMapper.getRouteById(id);

                assertEquals("defaultRoute", route.getName());
        }

        @Test
        void modifyRoute_nameTooLong_throwException() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("a".repeat(101))))
                                .andExpect(status().isBadRequest());

                Route route = routeMapper.getRouteById(id);

                assertEquals("defaultRoute", route.getName());
        }

        @Test
        void modifyRoute_superAdminValidInfo_modifySuccess() throws Exception {
                String token = getTokenFor(9L, Role.SUPER_ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("newName")))
                                .andExpect(status().isNoContent());

                Route route = routeMapper.getRouteById(id);

                assertEquals("newName", route.getName());
        }

        @Test
        void modifyRoute_driverValidInfo_throwException() throws Exception {
                String token = getTokenFor(9L, Role.DRIVER);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("newName")))
                                .andExpect(status().isForbidden());

                Route route = routeMapper.getRouteById(id);

                assertEquals("defaultRoute", route.getName());
        }

        @Test
        void modifyRoute_passengerValidInfo_throwException() throws Exception {
                String token = getTokenFor(9L, Role.PASSENGER);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("newName")))
                                .andExpect(status().isForbidden());

                Route route = routeMapper.getRouteById(id);

                assertEquals("defaultRoute", route.getName());
        }

        @Test
        void modifyRoute_routeNotExist_throwException() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = -1L; // AUTO_INCREMENT never generates a negative id
                mockMvc.perform(patch("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                {"name": "%s"}
                                                """.formatted("newName")))
                                .andExpect(status().isNotFound());

                Route route = routeMapper.getRouteById(id);

                assertNull(route);
        }

        // --------------------------------------------------------------------------------------------------------------
        // DELETE_ROUTE--------------------------------------------------------------------------------------------------
        // --------------------------------------------------------------------------------------------------------------

        @Test
        void deleteRoute_routeExist_deleteSuccess() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(delete("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token))
                                .andExpect(status().isNoContent());

                Route route = routeMapper.getRouteById(id);

                assertNull(route);
        }

        @Test
        void deleteRoute_routeHasStops_deleteRouteAndRouteStops() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                Long stopId = addRouteStop(id);
                mockMvc.perform(delete("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token))
                                .andExpect(status().isNoContent());

                assertNull(routeMapper.getRouteById(id));
                assertEquals(0, routeStopMapper.getAllRouteStops(id).size());
                assertNotNull(stopMapper.getStopById(stopId));
        }

        @Test
        void deleteRoute_routeHasTimetableEntries_throwException() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                addTimetableEntry(id);
                mockMvc.perform(delete("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token))
                                .andExpect(status().isConflict());

                assertNotNull(routeMapper.getRouteById(id));
                assertEquals(1, timetableEntryMapper.getTimetableEntriesByRouteId(id).size());
        }

        @Test
        void deleteRoute_superAdminRouteExist_deleteSuccess() throws Exception {
                String token = getTokenFor(9L, Role.SUPER_ADMIN);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(delete("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token))
                                .andExpect(status().isNoContent());

                Route route = routeMapper.getRouteById(id);

                assertNull(route);
        }

        @Test
        void deleteRoute_driverRouteExist_throwException() throws Exception {
                String token = getTokenFor(9L, Role.DRIVER);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(delete("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token))
                                .andExpect(status().isForbidden());

                Route route = routeMapper.getRouteById(id);

                assertNotNull(route);
        }

        @Test
        void deleteRoute_passengerRouteExist_throwException() throws Exception {
                String token = getTokenFor(9L, Role.PASSENGER);
                Long id = routeMapper.getAllRoutesByName("defaultRoute").get(0).getId();
                mockMvc.perform(delete("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token))
                                .andExpect(status().isForbidden());

                Route route = routeMapper.getRouteById(id);

                assertNotNull(route);
        }

        @Test
        void deleteRoute_routeNotExist_throwException() throws Exception {
                String token = getTokenFor(9L, Role.ADMIN);
                Long id = -1L; // AUTO_INCREMENT never generates a negative id
                mockMvc.perform(delete("/api/admin/routes/{id}", id).header("Authorization", "Bearer " + token))
                                .andExpect(status().isNotFound());

                Route route = routeMapper.getRouteById(id);

                assertNull(route);
        }
}
