package com.seathop.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.seathop.ApiTestBase;
import com.seathop.dto.CreateTimetableEntryRequest;
import com.seathop.dto.UpdateTimetableEntryRequest;
import com.seathop.model.Role;
import com.seathop.model.Route;
import com.seathop.model.TimetableEntry;
import com.seathop.model.Weekday;

public class TimetableEntryApiTest extends ApiTestBase {
    private Long routeAId;
    private Long routeBId;

    @BeforeEach
    // two routes without timetable entries, auto rollback
    void setUp() {
        routeAId = addRoute("routeA");
        routeBId = addRoute("routeB");
    }

    private Long addRoute(String name) {
        Route route = new Route();
        route.setName(name);
        routeMapper.insert(route);
        return route.getId();
    }

    private Long addEntry(Long routeId, Weekday weekday, LocalTime departureTime, int capacity, boolean isActive) {
        TimetableEntry entry = new TimetableEntry();
        entry.setRouteId(routeId);
        entry.setWeekday(weekday);
        entry.setDepartureTime(departureTime);
        entry.setCapacity(capacity);
        entry.setIsActive(isActive);
        timetableEntryMapper.insert(entry);
        return entry.getId();
    }

    // --------------------------------------------------------------------------------------------------------------
    // CREATE_TIMETABLE_ENTRY----------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void createTimetableEntry_validInfo_createSuccess() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        List<Weekday> weekdays = List.of(Weekday.MONDAY, Weekday.WEDNESDAY);
        LocalTime departureTime = LocalTime.of(8, 30);
        Integer capacity = 20;
        CreateTimetableEntryRequest req = new CreateTimetableEntryRequest(routeAId, weekdays, departureTime, capacity,
                null);

        mockMvc.perform(post("/api/admin/timetable-entries").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(Weekday.MONDAY, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getWeekday());
        assertEquals(LocalTime.of(8, 30),
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getDepartureTime());
        assertEquals(20, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getCapacity());
        assertEquals(true, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getIsActive());

        assertEquals(Weekday.WEDNESDAY,
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(1).getWeekday());
        assertEquals(LocalTime.of(8, 30),
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(1).getDepartureTime());
        assertEquals(20, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(1).getCapacity());
        assertEquals(true, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(1).getIsActive());
    }

    @Test
    void createTimetableEntry_routeNotExist_throwException() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        List<Weekday> weekdays = List.of(Weekday.MONDAY, Weekday.WEDNESDAY);
        LocalTime departureTime = LocalTime.of(8, 30);
        Integer capacity = 20;
        CreateTimetableEntryRequest req = new CreateTimetableEntryRequest(-999L, weekdays, departureTime, capacity,
                null);

        mockMvc.perform(post("/api/admin/timetable-entries").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createTimetableEntry_duplicateTimetable_throwException() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        List<Weekday> weekdays = List.of(Weekday.MONDAY, Weekday.MONDAY);
        LocalTime departureTime = LocalTime.of(8, 30);
        Integer capacity = 20;
        CreateTimetableEntryRequest req = new CreateTimetableEntryRequest(routeBId, weekdays, departureTime, capacity,
                null);

        mockMvc.perform(post("/api/admin/timetable-entries").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    @Test
    void createTimetableEntry_negativeCapacity_throwException() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);
        List<Weekday> weekdays = List.of(Weekday.MONDAY, Weekday.TUESDAY);
        LocalTime departureTime = LocalTime.of(8, 30);
        Integer capacity = -5;
        CreateTimetableEntryRequest req = new CreateTimetableEntryRequest(routeBId, weekdays, departureTime, capacity,
                null);

        mockMvc.perform(post("/api/admin/timetable-entries").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    // --------------------------------------------------------------------------------------------------------------
    // UPDATE_TIMETABLE_ENTRY----------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void updateTimetableEntry_validFullInfo_updateSuccess() throws Exception {
        Long timetableEntryId = addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);

        String token = getTokenFor(9L, Role.ADMIN);
        UpdateTimetableEntryRequest req = new UpdateTimetableEntryRequest(routeBId, Weekday.FRIDAY,
                LocalTime.of(13, 15), 50, false);

        mockMvc.perform(patch("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(0, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
        assertEquals(1, timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).size());
        assertEquals(Weekday.FRIDAY,
                timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).get(0).getWeekday());
        assertEquals(LocalTime.of(13, 15),
                timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).get(0).getDepartureTime());
        assertEquals(50, timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).get(0).getCapacity());
        assertEquals(false, timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).get(0).getIsActive());
    }

    @Test
    void updateTimetableEntry_validPartialInfo_updateSuccess() throws Exception {
        Long timetableEntryId = addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);

        String token = getTokenFor(9L, Role.ADMIN);
        UpdateTimetableEntryRequest req = new UpdateTimetableEntryRequest(null, null,
                LocalTime.of(13, 15), 50, null);

        mockMvc.perform(patch("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(1, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
        assertEquals(Weekday.SUNDAY,
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getWeekday());
        assertEquals(LocalTime.of(13, 15),
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getDepartureTime());
        assertEquals(50, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getCapacity());
        assertEquals(true, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getIsActive());
    }

    @Test
    void updateTimetableEntry_duplicateTimetable_throwException() throws Exception {
        addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);
        Long timetableEntryId2 = addEntry(routeAId, Weekday.MONDAY, LocalTime.of(12, 0), 25, true);

        String token = getTokenFor(9L, Role.ADMIN);
        UpdateTimetableEntryRequest req = new UpdateTimetableEntryRequest(null, Weekday.SUNDAY,
                LocalTime.of(10, 00), null, null);

        mockMvc.perform(patch("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId2)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());

        assertEquals(2, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
        assertEquals(Weekday.MONDAY,
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getWeekday());
        assertEquals(Weekday.SUNDAY,
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(1).getWeekday());

        assertEquals(LocalTime.of(12, 0),
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getDepartureTime());

        assertEquals(LocalTime.of(10, 0),
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(1).getDepartureTime());
    }

    @Test
    void updateTimetableEntry_sameWeekdayDifferentDepartTime_updateSuccess() throws Exception {
        addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);
        Long timetableEntryId2 = addEntry(routeAId, Weekday.MONDAY, LocalTime.of(12, 0), 25, true);

        String token = getTokenFor(9L, Role.ADMIN);
        UpdateTimetableEntryRequest req = new UpdateTimetableEntryRequest(null, Weekday.SUNDAY,
                LocalTime.of(21, 30), null, null);

        mockMvc.perform(patch("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId2)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(2, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
        assertEquals(Weekday.SUNDAY,
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getWeekday());
        assertEquals(Weekday.SUNDAY,
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(1).getWeekday());

        assertEquals(LocalTime.of(10, 0),
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getDepartureTime());

        assertEquals(LocalTime.of(21, 30),
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(1).getDepartureTime());
    }

    @Test
    void updateTimetableEntry_differenyWeekdaySameDepartTime_updateSuccess() throws Exception {
        addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);
        Long timetableEntryId2 = addEntry(routeAId, Weekday.MONDAY, LocalTime.of(12, 0), 25, true);

        String token = getTokenFor(9L, Role.ADMIN);
        UpdateTimetableEntryRequest req = new UpdateTimetableEntryRequest(null, Weekday.TUESDAY,
                LocalTime.of(10, 0), null, null);

        mockMvc.perform(patch("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId2)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(2, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
        assertEquals(Weekday.TUESDAY,
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getWeekday());
        assertEquals(Weekday.SUNDAY,
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(1).getWeekday());

        assertEquals(LocalTime.of(10, 0),
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(0).getDepartureTime());

        assertEquals(LocalTime.of(10, 0),
                timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).get(1).getDepartureTime());
    }

    @Test
    void updateTimetableEntry_validFullInfoSuperAdminToken_updateSuccess() throws Exception {
        Long timetableEntryId = addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);

        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        UpdateTimetableEntryRequest req = new UpdateTimetableEntryRequest(routeBId, Weekday.FRIDAY,
                LocalTime.of(13, 15), 50, false);

        mockMvc.perform(patch("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(0, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
        assertEquals(1, timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).size());
        assertEquals(Weekday.FRIDAY,
                timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).get(0).getWeekday());
        assertEquals(LocalTime.of(13, 15),
                timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).get(0).getDepartureTime());
        assertEquals(50, timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).get(0).getCapacity());
        assertEquals(false, timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).get(0).getIsActive());
    }

    @Test
    void updateTimetableEntry_validFullInforDriverToken_throwException() throws Exception {
        Long timetableEntryId = addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);

        String token = getTokenFor(9L, Role.DRIVER);
        UpdateTimetableEntryRequest req = new UpdateTimetableEntryRequest(routeBId, Weekday.FRIDAY,
                LocalTime.of(13, 15), 50, false);

        mockMvc.perform(patch("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());

        assertEquals(1, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
        assertEquals(0, timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).size());
    }

    @Test
    void updateTimetableEntry_validFullInforPassengerToken_throwException() throws Exception {
        Long timetableEntryId = addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);

        String token = getTokenFor(9L, Role.PASSENGER);
        UpdateTimetableEntryRequest req = new UpdateTimetableEntryRequest(routeBId, Weekday.FRIDAY,
                LocalTime.of(13, 15), 50, false);

        mockMvc.perform(patch("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());

        assertEquals(1, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
        assertEquals(0, timetableEntryMapper.getTimetableEntriesByRouteId(routeBId).size());
    }

    // --------------------------------------------------------------------------------------------------------------
    // DELETE_TIMETABLE_ENTRY----------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void deleteTimetableEntry_validInfo_deleteSuccess() throws Exception {
        Long timetableEntryId = addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(delete("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        assertEquals(0, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
    }

    @Test
    void deleteTimetableEntry_validInfoSuperAdminToken_deleteSuccess() throws Exception {
        Long timetableEntryId = addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);
        String token = getTokenFor(9L, Role.SUPER_ADMIN);

        mockMvc.perform(delete("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        assertEquals(0, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
    }

    @Test
    void deleteTimetableEntry_validInfoDriverToken_throwException() throws Exception {
        Long timetableEntryId = addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);
        String token = getTokenFor(9L, Role.DRIVER);

        mockMvc.perform(delete("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        assertEquals(1, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
    }

    @Test
    void deleteTimetableEntry_validInfoPassengerToken_throwException() throws Exception {
        Long timetableEntryId = addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);
        String token = getTokenFor(9L, Role.PASSENGER);

        mockMvc.perform(delete("/api/admin/timetable-entries/{timetableEntryId}", timetableEntryId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        assertEquals(1, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
    }

    @Test
    void deleteTimetableEntry_entryNotExist_throwException() throws Exception {
        addEntry(routeAId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, true);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(delete("/api/admin/timetable-entries/{timetableEntryId}", -999L)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        assertEquals(1, timetableEntryMapper.getTimetableEntriesByRouteId(routeAId).size());
    }

    // --------------------------------------------------------------------------------------------------------------
    // GET_ALL_TIMETABLE_ENTRY---------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void getAllTimetableEntries_timetableNotEmpty_getSuccess() throws Exception {
        Long timetableEntryId1 = addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        Long timetableEntryId2 = addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(get("/api/admin/timetable-entries")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timetableEntries[0].id").value(timetableEntryId1))
                .andExpect(jsonPath("$.timetableEntries[1].id").value(timetableEntryId2))
                .andExpect(jsonPath("$.timetableEntries[0].routeId").value(routeAId))
                .andExpect(jsonPath("$.timetableEntries[1].routeId").value(routeBId))
                .andExpect(jsonPath("$.timetableEntries[0].weekday").value(Weekday.MONDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[1].weekday").value(Weekday.SUNDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[0].departureTime").value("22:00:00"))
                .andExpect(jsonPath("$.timetableEntries[1].departureTime").value("10:00:00"));
    }

    @Test
    void getAllTimetableEntries_timetableNotEmptySuperAdminToken_getSuccess() throws Exception {
        Long timetableEntryId1 = addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        Long timetableEntryId2 = addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        String token = getTokenFor(9L, Role.SUPER_ADMIN);

        mockMvc.perform(get("/api/admin/timetable-entries")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timetableEntries[0].id").value(timetableEntryId1))
                .andExpect(jsonPath("$.timetableEntries[1].id").value(timetableEntryId2))
                .andExpect(jsonPath("$.timetableEntries[0].routeId").value(routeAId))
                .andExpect(jsonPath("$.timetableEntries[1].routeId").value(routeBId))
                .andExpect(jsonPath("$.timetableEntries[0].weekday").value(Weekday.MONDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[1].weekday").value(Weekday.SUNDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[0].departureTime").value("22:00:00"))
                .andExpect(jsonPath("$.timetableEntries[1].departureTime").value("10:00:00"));
    }

    @Test
    void getAllTimetableEntries_timetableNotEmptyDriverToken_throwException() throws Exception {
        addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        String token = getTokenFor(9L, Role.DRIVER);

        mockMvc.perform(get("/api/admin/timetable-entries")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void getAllTimetableEntries_timetableNotEmptyPassengerToken_throwException() throws Exception {
        addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        String token = getTokenFor(9L, Role.PASSENGER);

        mockMvc.perform(get("/api/admin/timetable-entries")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void getAllTimetableEntries_timetableEmpty_getSuccessWithSizeZero() throws Exception {
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(get("/api/admin/timetable-entries")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timetableEntries.size()").value(0));
    }

    // --------------------------------------------------------------------------------------------------------------
    // GET_TIMETABLE_ENTRY_BY_ROUTE_ID-------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void getAllTimetableEntries_routeIdExist_getSuccess() throws Exception {
        Long timetableEntryId1 = addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        Long timetableEntryId2 = addEntry(routeAId, Weekday.THURSDAY, LocalTime.of(23, 0), 25, false);
        addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(get("/api/admin/timetable-entries")
                .param("routeId", "%d".formatted(routeAId))
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timetableEntries.size()").value(2))
                .andExpect(jsonPath("$.timetableEntries[0].id").value(timetableEntryId1))
                .andExpect(jsonPath("$.timetableEntries[1].id").value(timetableEntryId2))
                .andExpect(jsonPath("$.timetableEntries[0].weekday").value(Weekday.MONDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[1].weekday").value(Weekday.THURSDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[0].departureTime").value("22:00:00"))
                .andExpect(jsonPath("$.timetableEntries[1].departureTime").value("23:00:00"));
    }

    @Test
    void getAllTimetableEntries_routeIdExistSuperAdminToken_getSuccess() throws Exception {
        Long timetableEntryId1 = addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        Long timetableEntryId2 = addEntry(routeAId, Weekday.THURSDAY, LocalTime.of(23, 0), 25, false);
        addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        String token = getTokenFor(9L, Role.SUPER_ADMIN);

        mockMvc.perform(get("/api/admin/timetable-entries")
                .param("routeId", "%d".formatted(routeAId))
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timetableEntries.size()").value(2))
                .andExpect(jsonPath("$.timetableEntries[0].id").value(timetableEntryId1))
                .andExpect(jsonPath("$.timetableEntries[1].id").value(timetableEntryId2))
                .andExpect(jsonPath("$.timetableEntries[0].weekday").value(Weekday.MONDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[1].weekday").value(Weekday.THURSDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[0].departureTime").value("22:00:00"))
                .andExpect(jsonPath("$.timetableEntries[1].departureTime").value("23:00:00"));
    }

    @Test
    void getAllTimetableEntries_routeIdExistDriverToken_throwException() throws Exception {
        addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        addEntry(routeAId, Weekday.THURSDAY, LocalTime.of(23, 0), 25, false);
        addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        String token = getTokenFor(9L, Role.DRIVER);

        mockMvc.perform(get("/api/admin/timetable-entries")
                .param("routeId", "%d".formatted(routeAId))
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void getAllTimetableEntries_routeIdExistPassengerToken_throwException() throws Exception {
        addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        addEntry(routeAId, Weekday.THURSDAY, LocalTime.of(23, 0), 25, false);
        addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        String token = getTokenFor(9L, Role.PASSENGER);

        mockMvc.perform(get("/api/admin/timetable-entries")
                .param("routeId", "%d".formatted(routeAId))
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void getAllTimetableEntries_routeIdNotExist_getSuccess() throws Exception {
        addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        addEntry(routeAId, Weekday.THURSDAY, LocalTime.of(23, 0), 25, false);
        addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(get("/api/admin/timetable-entries")
                .param("routeId", "-999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    // --------------------------------------------------------------------------------------------------------------
    // GET_ALL_ACTIVE_TIMETABLE_ENTRY---------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void getAllActiveTimetableEntries_timetableNotEmpty_getSuccess() throws Exception {
        Long timetableEntryId1 = addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        Long timetableEntryId3 = addEntry(routeBId, Weekday.WEDNESDAY, LocalTime.of(15, 0), 25, true);
        String token = getTokenFor(9L, Role.PASSENGER);

        mockMvc.perform(get("/api/timetable-entries")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timetableEntries[0].id").value(timetableEntryId1))
                .andExpect(jsonPath("$.timetableEntries[1].id").value(timetableEntryId3))
                .andExpect(jsonPath("$.timetableEntries[0].routeId").value(routeAId))
                .andExpect(jsonPath("$.timetableEntries[1].routeId").value(routeBId))
                .andExpect(jsonPath("$.timetableEntries[0].weekday").value(Weekday.MONDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[1].weekday").value(Weekday.WEDNESDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[0].departureTime").value("22:00:00"))
                .andExpect(jsonPath("$.timetableEntries[1].departureTime").value("15:00:00"));
    }

    @Test
    void getAllActiveTimetableEntries_timetableNotEmptySuperAdminToken_getSuccess() throws Exception {
        Long timetableEntryId1 = addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        Long timetableEntryId3 = addEntry(routeBId, Weekday.WEDNESDAY, LocalTime.of(15, 0), 25, true);
        String token = getTokenFor(9L, Role.SUPER_ADMIN);

        mockMvc.perform(get("/api/timetable-entries")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timetableEntries[0].id").value(timetableEntryId1))
                .andExpect(jsonPath("$.timetableEntries[1].id").value(timetableEntryId3))
                .andExpect(jsonPath("$.timetableEntries[0].routeId").value(routeAId))
                .andExpect(jsonPath("$.timetableEntries[1].routeId").value(routeBId))
                .andExpect(jsonPath("$.timetableEntries[0].weekday").value(Weekday.MONDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[1].weekday").value(Weekday.WEDNESDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[0].departureTime").value("22:00:00"))
                .andExpect(jsonPath("$.timetableEntries[1].departureTime").value("15:00:00"));
    }

    @Test
    void getAllActiveTimetableEntries_timetableNotEmptyAdminToken_getSuccess() throws Exception {
        Long timetableEntryId1 = addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        Long timetableEntryId3 = addEntry(routeBId, Weekday.WEDNESDAY, LocalTime.of(15, 0), 25, true);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(get("/api/timetable-entries")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timetableEntries[0].id").value(timetableEntryId1))
                .andExpect(jsonPath("$.timetableEntries[1].id").value(timetableEntryId3))
                .andExpect(jsonPath("$.timetableEntries[0].routeId").value(routeAId))
                .andExpect(jsonPath("$.timetableEntries[1].routeId").value(routeBId))
                .andExpect(jsonPath("$.timetableEntries[0].weekday").value(Weekday.MONDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[1].weekday").value(Weekday.WEDNESDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[0].departureTime").value("22:00:00"))
                .andExpect(jsonPath("$.timetableEntries[1].departureTime").value("15:00:00"));
    }

    @Test
    void getAllActiveTimetableEntries_timetableNotEmptyDriverToken_getSuccess() throws Exception {
        Long timetableEntryId1 = addEntry(routeAId, Weekday.MONDAY, LocalTime.of(22, 0), 25, true);
        addEntry(routeBId, Weekday.SUNDAY, LocalTime.of(10, 0), 25, false);
        Long timetableEntryId3 = addEntry(routeBId, Weekday.WEDNESDAY, LocalTime.of(15, 0), 25, true);
        String token = getTokenFor(9L, Role.DRIVER);

        mockMvc.perform(get("/api/timetable-entries")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timetableEntries[0].id").value(timetableEntryId1))
                .andExpect(jsonPath("$.timetableEntries[1].id").value(timetableEntryId3))
                .andExpect(jsonPath("$.timetableEntries[0].routeId").value(routeAId))
                .andExpect(jsonPath("$.timetableEntries[1].routeId").value(routeBId))
                .andExpect(jsonPath("$.timetableEntries[0].weekday").value(Weekday.MONDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[1].weekday").value(Weekday.WEDNESDAY.toString()))
                .andExpect(jsonPath("$.timetableEntries[0].departureTime").value("22:00:00"))
                .andExpect(jsonPath("$.timetableEntries[1].departureTime").value("15:00:00"));
    }

    @Test
    void getAllActiveTimetableEntries_timetableEmpty_getSuccessWithSizeZero() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);

        mockMvc.perform(get("/api/timetable-entries")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timetableEntries.size()").value(0));
    }
}
