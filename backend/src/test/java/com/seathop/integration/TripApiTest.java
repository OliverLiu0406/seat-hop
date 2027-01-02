package com.seathop.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.seathop.ApiTestBase;
import com.seathop.dto.CreateExtraTripRequest;
import com.seathop.dto.CreateTripRequest;
import com.seathop.dto.UpdateTripRequest;
import com.seathop.model.Role;
import com.seathop.model.Route;
import com.seathop.model.RouteStop;
import com.seathop.model.Stop;
import com.seathop.model.TimetableEntry;
import com.seathop.model.Trip;
import com.seathop.model.TripSegment;
import com.seathop.model.TripStatus;
import com.seathop.model.User;
import com.seathop.model.Weekday;

public class TripApiTest extends ApiTestBase {
    private final LocalDate serviceDate = LocalDate.now().plusDays(7);
    private final LocalTime departureTime = LocalTime.of(8, 0);

    private Long routeId;
    private Long entryId;

    @BeforeEach
    // one route with three stops and one active timetable entry, auto rollback
    void setUp() {
        routeId = addRouteWithStops("routeA");
        entryId = addEntry(routeId);
    }

    // stop name format: "routeName_stopi", e.g."routeA_stop3"
    private Long addRouteWithStops(String name) {
        Route route = new Route();
        route.setName(name);
        routeMapper.insert(route);

        for (int i = 0; i < 3; i++) {
            Stop stop = new Stop();
            stop.setName(name + "_stop" + (i + 1));
            stop.setLatitude(new BigDecimal(i + 1));
            stop.setLongitude(new BigDecimal(i + 1));
            stopMapper.insert(stop);
            routeStopMapper.insert(new RouteStop(route.getId(), stop.getId(), i + 1, i * 10));
        }
        return route.getId();
    }

    private Long addEntry(Long routeId) {
        TimetableEntry entry = new TimetableEntry();
        entry.setRouteId(routeId);
        entry.setWeekday(Weekday.valueOf(serviceDate.getDayOfWeek().name()));
        entry.setDepartureTime(departureTime);
        entry.setCapacity(15);
        entry.setIsActive(true);
        timetableEntryMapper.insert(entry);
        return entry.getId();
    }

    private Long addDriver(String username) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPasswordHash("encryptedPassword");
        user.setRole(Role.DRIVER);
        user.setNoShowCount(0);
        user.setTokenVersion(0);
        userMapper.insert(user);
        return user.getId();
    }

    private Long addTrip(TripStatus status, Long driverId) {
        Trip trip = new Trip();
        trip.setTimetableEntryId(entryId);
        trip.setRouteId(routeId);
        trip.setServiceDate(serviceDate);
        trip.setDepartureTime(departureTime);
        trip.setCapacity(15);
        trip.setDriverId(driverId);
        trip.setStatus(status);
        tripMapper.insert(trip);
        return trip.getId();
    }

    private void addSegments(Long tripId) {
        List<RouteStop> stops = routeStopMapper.getAllRouteStops(routeId);
        LocalDateTime start = LocalDateTime.of(serviceDate, departureTime);

        for (int i = 0; i < stops.size() - 1; i++) {
            RouteStop from = stops.get(i);
            RouteStop to = stops.get(i + 1);

            TripSegment segment = new TripSegment();
            segment.setTripId(tripId);
            segment.setFromStopId(from.getStopId());
            segment.setToStopId(to.getStopId());
            segment.setSequence(i + 1);
            segment.setRemainingSeats(15);
            segment.setDepartsAt(start.plusMinutes(from.getMinutesFromStart()));
            segment.setArrivesAt(start.plusMinutes(to.getMinutesFromStart()));
            tripSegmentMapper.insert(segment);
        }
    }

    // --------------------------------------------------------------------------------------------------------------
    // CREATE_NEW_TRIP-----------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void createTrip_validInfo_createSuccess() throws Exception {
        CreateTripRequest req = new CreateTripRequest(entryId, serviceDate, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(entryId, tripMapper.getTripByServiceDate(serviceDate).get(0).getTimetableEntryId());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
    }

    @Test
    void createTrip_validInfoWithDriverId_createSuccess() throws Exception {
        Long driverId = addDriver("Tim");
        CreateTripRequest req = new CreateTripRequest(entryId, serviceDate, driverId);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(entryId, tripMapper.getTripByServiceDate(serviceDate).get(0).getTimetableEntryId());
        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
    }

    @Test
    void createTrip_driverNotFound_throwException() throws Exception {
        CreateTripRequest req = new CreateTripRequest(entryId, serviceDate, -999L);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    @Test
    void createTrip_notNullFieldIsNull1_throwException() throws Exception {
        CreateTripRequest req = new CreateTripRequest(entryId, null, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    @Test
    void createTrip_notNullFieldIsNull2_throwException() throws Exception {
        CreateTripRequest req = new CreateTripRequest(null, serviceDate, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    @Test
    void createTrip_notNullFieldIsNull3_throwException() throws Exception {
        CreateTripRequest req = new CreateTripRequest(null, null, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    @Test
    void createTrip_superAdminToken_createSuccess() throws Exception {
        CreateTripRequest req = new CreateTripRequest(entryId, serviceDate, null);
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(post("/api/admin/trips").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(entryId, tripMapper.getTripByServiceDate(serviceDate).get(0).getTimetableEntryId());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
    }

    @Test
    void createTrip_driverToken_throwException() throws Exception {
        CreateTripRequest req = new CreateTripRequest(entryId, serviceDate, null);
        String token = getTokenFor(9L, Role.DRIVER);
        mockMvc.perform(post("/api/admin/trips").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    @Test
    void createTrip_passengerToken_throwException() throws Exception {
        CreateTripRequest req = new CreateTripRequest(entryId, serviceDate, null);
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(post("/api/admin/trips").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    // --------------------------------------------------------------------------------------------------------------
    // CREATE_EXTRA_TRIP---------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void createExtraTrip_validInfo_createSuccess() throws Exception {
        CreateExtraTripRequest req = new CreateExtraTripRequest(routeId, 20, serviceDate, departureTime, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips/extra").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getTimetableEntryId());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
    }

    @Test
    void createExtraTrip_validInfoWithDriverId_createSuccess() throws Exception {
        Long driverId = addDriver("Bob");
        CreateExtraTripRequest req = new CreateExtraTripRequest(routeId, 20, serviceDate, departureTime, driverId);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips/extra").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getTimetableEntryId());
        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
    }

    @Test
    void createExtraTrip_driverNotFound_throwException() throws Exception {
        CreateExtraTripRequest req = new CreateExtraTripRequest(routeId, 20, serviceDate, departureTime, -999L);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips/extra").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    @Test
    void createExtraTrip_notNullFieldIsNull1_throwException() throws Exception {
        CreateExtraTripRequest req = new CreateExtraTripRequest(null, 20, serviceDate, departureTime, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips/extra").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    @Test
    void createExtraTrip_notNullFieldIsNull2_throwException() throws Exception {
        CreateExtraTripRequest req = new CreateExtraTripRequest(routeId, null, serviceDate, departureTime, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips/extra").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    @Test
    void createExtraTrip_notNullFieldIsNull3_throwException() throws Exception {
        CreateExtraTripRequest req = new CreateExtraTripRequest(routeId, 20, null, departureTime, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips/extra").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    @Test
    void createExtraTrip_notNullFieldIsNull4_throwException() throws Exception {
        CreateExtraTripRequest req = new CreateExtraTripRequest(routeId, 20, serviceDate, null, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips/extra").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    @Test
    void createExtraTrip_capacityIsNegative_throwException() throws Exception {
        CreateExtraTripRequest req = new CreateExtraTripRequest(routeId, -5, serviceDate, departureTime, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(post("/api/admin/trips/extra").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(0, tripMapper.getTripByServiceDate(serviceDate).size());
    }

    @Test
    void createExtraTrip_superAdminToken_createSuccess() throws Exception {
        CreateExtraTripRequest req = new CreateExtraTripRequest(routeId, 20, serviceDate, departureTime, null);
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(post("/api/admin/trips/extra").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getTimetableEntryId());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
    }

    @Test
    void createExtraTrip_driverToken_throwException() throws Exception {
        CreateExtraTripRequest req = new CreateExtraTripRequest(routeId, 20, serviceDate, departureTime, null);
        String token = getTokenFor(9L, Role.DRIVER);
        mockMvc.perform(post("/api/admin/trips/extra").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createExtraTrip_passengerToken_throwException() throws Exception {
        CreateExtraTripRequest req = new CreateExtraTripRequest(routeId, 20, serviceDate, departureTime, null);
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(post("/api/admin/trips/extra").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    // --------------------------------------------------------------------------------------------------------------
    // UPDATE_TRIP---------------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void updateTrip_validCapacity_updateSuccess() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(null, 30, null, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(30, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_toInTransitWithoutDriver_throwException() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(null, null, TripStatus.IN_TRANSIT, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_scheduledWithCancelReason_throwException() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(null, null, null, "xxxx");
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_assignDriver_updateSuccess() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(driverId, null, null, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_assignDriverAndToInTransit_updateSuccess() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(driverId, null, TripStatus.IN_TRANSIT, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.IN_TRANSIT, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_cancelWithNoReason_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(driverId, null, TripStatus.CANCELED, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_cancelWithReason_updateSuccess() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(driverId, null, TripStatus.CANCELED, "xxx");
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.CANCELED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals("xxx", tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_negativeCapacity_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(driverId, -5, null, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_scheduledToCompleted_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(driverId, null, TripStatus.COMPLETED, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_inTransitToCompleted_updateSuccess() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.IN_TRANSIT, driverId);
        UpdateTripRequest req = new UpdateTripRequest(null, null, TripStatus.COMPLETED, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.COMPLETED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_inTransitModifyDriver_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long newdriverId = addDriver("Ethan");
        Long tripId = addTrip(TripStatus.IN_TRANSIT, driverId);
        UpdateTripRequest req = new UpdateTripRequest(newdriverId, null, null, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.IN_TRANSIT, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_inTransitModifyCapacity_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.IN_TRANSIT, driverId);
        UpdateTripRequest req = new UpdateTripRequest(null, 50, null, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.IN_TRANSIT, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_inTransitAddCancelReason_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.IN_TRANSIT, driverId);
        UpdateTripRequest req = new UpdateTripRequest(null, null, null, "xxx");
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.IN_TRANSIT, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_inTransitToScheduled_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.IN_TRANSIT, driverId);
        UpdateTripRequest req = new UpdateTripRequest(null, null, TripStatus.SCHEDULED, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.IN_TRANSIT, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_inTransitCancelWithoutReason_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.IN_TRANSIT, driverId);
        UpdateTripRequest req = new UpdateTripRequest(null, null, TripStatus.CANCELED, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.IN_TRANSIT, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_inTransitCancelWithReason_updateSuccess() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.IN_TRANSIT, driverId);
        UpdateTripRequest req = new UpdateTripRequest(null, null, TripStatus.CANCELED, "xxx");
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.CANCELED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals("xxx", tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_completedCancelWithReason_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.COMPLETED, driverId);
        UpdateTripRequest req = new UpdateTripRequest(null, null, TripStatus.CANCELED, "xxx");
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.COMPLETED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_completedToScheduled_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.COMPLETED, driverId);
        UpdateTripRequest req = new UpdateTripRequest(null, null, TripStatus.SCHEDULED, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.COMPLETED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_completedToInTransit_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.COMPLETED, driverId);
        UpdateTripRequest req = new UpdateTripRequest(null, null, TripStatus.IN_TRANSIT, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.COMPLETED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_completedModifyDriver_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long newDriverId = addDriver("Ethan");
        Long tripId = addTrip(TripStatus.COMPLETED, driverId);
        UpdateTripRequest req = new UpdateTripRequest(newDriverId, null, null, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.COMPLETED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_completedModifyCapacity_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.COMPLETED, driverId);
        UpdateTripRequest req = new UpdateTripRequest(null, 50, null, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.COMPLETED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_completedAddCancelReason_throwException() throws Exception {
        Long driverId = addDriver("Jackson");
        Long tripId = addTrip(TripStatus.COMPLETED, driverId);
        UpdateTripRequest req = new UpdateTripRequest(null, null, null, "xxx");
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        assertEquals(driverId, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.COMPLETED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_superAdminToken_updateSuccess() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(null, 30, null, null);
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(30, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_driverToken_throwException() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(null, 30, null, null);
        String token = getTokenFor(9L, Role.DRIVER);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    @Test
    void updateTrip_passengerToken_throwException() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        UpdateTripRequest req = new UpdateTripRequest(null, 30, null, null);
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(patch("/api/admin/trips/{tripId}", tripId).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());

        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getDriverId());
        assertEquals(routeId, tripMapper.getTripByServiceDate(serviceDate).get(0).getRouteId());
        assertEquals("08:00", tripMapper.getTripByServiceDate(serviceDate).get(0).getDepartureTime().toString());
        assertEquals(TripStatus.SCHEDULED, tripMapper.getTripByServiceDate(serviceDate).get(0).getStatus());
        assertEquals(15, tripMapper.getTripByServiceDate(serviceDate).get(0).getCapacity());
        assertEquals(null, tripMapper.getTripByServiceDate(serviceDate).get(0).getCancelReason());
    }

    // --------------------------------------------------------------------------------------------------------------
    // GET_TRIP_BY_SERVICE_DATE-----------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void getTripsByServiceDate_validInfo1_getSuccess() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(get("/api/admin/trips").header("Authorization", "Bearer " + token).param("serviceDate",
                serviceDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trips[0].id").value(tripId))
                .andExpect(jsonPath("$.trips[0].driverId").isEmpty())
                .andExpect(jsonPath("$.trips[0].capacity").value(15))
                .andExpect(jsonPath("$.trips[0].status").value(TripStatus.SCHEDULED.toString()))
                .andExpect(jsonPath("$.trips[0].cancelReason").isEmpty())
                .andExpect(jsonPath("$.trips[0].routeId").value(routeId))
                .andExpect(jsonPath("$.trips[0].departureTime").value("08:00:00"));
    }

    @Test
    void getTripsByServiceDate_validInfo2_getSuccess() throws Exception {
        Long driverId = addDriver("Oliver");
        Long tripId = addTrip(TripStatus.SCHEDULED, driverId);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(get("/api/admin/trips").header("Authorization", "Bearer " + token).param("serviceDate",
                serviceDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trips[0].id").value(tripId))
                .andExpect(jsonPath("$.trips[0].driverId").value(driverId))
                .andExpect(jsonPath("$.trips[0].capacity").value(15))
                .andExpect(jsonPath("$.trips[0].status").value(TripStatus.SCHEDULED.toString()))
                .andExpect(jsonPath("$.trips[0].cancelReason").isEmpty())
                .andExpect(jsonPath("$.trips[0].routeId").value(routeId))
                .andExpect(jsonPath("$.trips[0].departureTime").value("08:00:00"));
    }

    @Test
    void getTripsByServiceDate_validInfo3_getSuccess() throws Exception {
        Long driverId = addDriver("Oliver");
        Long tripId = addTrip(TripStatus.IN_TRANSIT, driverId);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(get("/api/admin/trips").header("Authorization", "Bearer " + token).param("serviceDate",
                serviceDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trips[0].id").value(tripId))
                .andExpect(jsonPath("$.trips[0].driverId").value(driverId))
                .andExpect(jsonPath("$.trips[0].capacity").value(15))
                .andExpect(jsonPath("$.trips[0].status").value(TripStatus.IN_TRANSIT.toString()))
                .andExpect(jsonPath("$.trips[0].cancelReason").isEmpty())
                .andExpect(jsonPath("$.trips[0].routeId").value(routeId))
                .andExpect(jsonPath("$.trips[0].departureTime").value("08:00:00"));
    }

    @Test
    void getTripsByServiceDate_superAdminToken_getSuccess() throws Exception {
        Long driverId = addDriver("Oliver");
        Long tripId = addTrip(TripStatus.IN_TRANSIT, driverId);
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(get("/api/admin/trips").header("Authorization", "Bearer " + token).param("serviceDate",
                serviceDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trips[0].id").value(tripId))
                .andExpect(jsonPath("$.trips[0].driverId").value(driverId))
                .andExpect(jsonPath("$.trips[0].capacity").value(15))
                .andExpect(jsonPath("$.trips[0].status").value(TripStatus.IN_TRANSIT.toString()))
                .andExpect(jsonPath("$.trips[0].cancelReason").isEmpty())
                .andExpect(jsonPath("$.trips[0].routeId").value(routeId))
                .andExpect(jsonPath("$.trips[0].departureTime").value("08:00:00"));
    }

    @Test
    void getTripsByServiceDate_driverToken_throwException() throws Exception {
        Long driverId = addDriver("Oliver");
        addTrip(TripStatus.IN_TRANSIT, driverId);
        String token = getTokenFor(9L, Role.DRIVER);
        mockMvc.perform(get("/api/admin/trips").header("Authorization", "Bearer " + token).param("serviceDate",
                serviceDate.toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    void getTripsByServiceDate_passengerToken_throwException() throws Exception {
        Long driverId = addDriver("Oliver");
        addTrip(TripStatus.IN_TRANSIT, driverId);
        String token = getTokenFor(9L, Role.DRIVER);
        mockMvc.perform(get("/api/admin/trips").header("Authorization", "Bearer " + token).param("serviceDate",
                serviceDate.toString()))
                .andExpect(status().isForbidden());
    }

    // --------------------------------------------------------------------------------------------------------------
    // GET_SCHEDULED_TRIP_BY_SERVICE_DATE-------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void getScheduledTripsByServiceDate_validInfo_getSuccess() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(get("/api/trips").header("Authorization", "Bearer " + token).param("serviceDate",
                serviceDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trips[0].id").value(tripId))
                .andExpect(jsonPath("$.trips[0].driverId").isEmpty())
                .andExpect(jsonPath("$.trips[0].capacity").value(15))
                .andExpect(jsonPath("$.trips[0].status").value(TripStatus.SCHEDULED.toString()))
                .andExpect(jsonPath("$.trips[0].cancelReason").isEmpty())
                .andExpect(jsonPath("$.trips[0].routeId").value(routeId))
                .andExpect(jsonPath("$.trips[0].departureTime").value("08:00:00"));
    }

    @Test
    void getScheduledTripsByServiceDate_noScheduledTrip_getSuccessWithEmptyList() throws Exception {
        Long driverId = addDriver("Joy");
        addTrip(TripStatus.IN_TRANSIT, driverId);
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(get("/api/trips").header("Authorization", "Bearer " + token).param("serviceDate",
                serviceDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trips.size()").value(0));
    }

    @Test
    void getScheduledTripsByServiceDate_adminToken_getSuccess() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(get("/api/trips").header("Authorization", "Bearer " + token).param("serviceDate",
                serviceDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trips[0].id").value(tripId))
                .andExpect(jsonPath("$.trips[0].driverId").isEmpty())
                .andExpect(jsonPath("$.trips[0].capacity").value(15))
                .andExpect(jsonPath("$.trips[0].status").value(TripStatus.SCHEDULED.toString()))
                .andExpect(jsonPath("$.trips[0].cancelReason").isEmpty())
                .andExpect(jsonPath("$.trips[0].routeId").value(routeId))
                .andExpect(jsonPath("$.trips[0].departureTime").value("08:00:00"));
    }

    // --------------------------------------------------------------------------------------------------------------
    // GET_TRIP_DETAILS----------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void getTripDetails_validInfo_getSuccess() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        addSegments(tripId);
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(get("/api/trips/{tripId}", tripId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trip.id").value(tripId))
                .andExpect(jsonPath("$.trip.driverId").isEmpty())
                .andExpect(jsonPath("$.trip.capacity").value(15))
                .andExpect(jsonPath("$.trip.status").value(TripStatus.SCHEDULED.toString()))
                .andExpect(jsonPath("$.trip.cancelReason").isEmpty())
                .andExpect(jsonPath("$.trip.routeId").value(routeId))
                .andExpect(jsonPath("$.trip.departureTime").value("08:00:00"))
                .andExpect(jsonPath("$.segments.length()").value(2))
                .andExpect(jsonPath("$.segments[0].sequence").value(1))
                .andExpect(jsonPath("$.segments[0].remainingSeats").value(15))
                .andExpect(jsonPath("$.segments[1].sequence").value(2));
    }

    @Test
    void getTripDetails_tripNotFound_throwException() throws Exception {
        String token = getTokenFor(9L, Role.PASSENGER);
        mockMvc.perform(get("/api/trips/{tripId}", -999L).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void getTripDetails_adminToken_getSuccess() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        addSegments(tripId);
        String token = getTokenFor(9L, Role.ADMIN);
        mockMvc.perform(get("/api/trips/{tripId}", tripId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trip.id").value(tripId))
                .andExpect(jsonPath("$.trip.driverId").isEmpty())
                .andExpect(jsonPath("$.trip.capacity").value(15))
                .andExpect(jsonPath("$.trip.status").value(TripStatus.SCHEDULED.toString()))
                .andExpect(jsonPath("$.trip.cancelReason").isEmpty())
                .andExpect(jsonPath("$.trip.routeId").value(routeId))
                .andExpect(jsonPath("$.trip.departureTime").value("08:00:00"))
                .andExpect(jsonPath("$.segments.length()").value(2))
                .andExpect(jsonPath("$.segments[0].sequence").value(1))
                .andExpect(jsonPath("$.segments[0].remainingSeats").value(15))
                .andExpect(jsonPath("$.segments[1].sequence").value(2));
    }

    @Test
    void getTripDetails_superAdminToken_getSuccess() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        addSegments(tripId);
        String token = getTokenFor(9L, Role.SUPER_ADMIN);
        mockMvc.perform(get("/api/trips/{tripId}", tripId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trip.id").value(tripId))
                .andExpect(jsonPath("$.trip.driverId").isEmpty())
                .andExpect(jsonPath("$.trip.capacity").value(15))
                .andExpect(jsonPath("$.trip.status").value(TripStatus.SCHEDULED.toString()))
                .andExpect(jsonPath("$.trip.cancelReason").isEmpty())
                .andExpect(jsonPath("$.trip.routeId").value(routeId))
                .andExpect(jsonPath("$.trip.departureTime").value("08:00:00"))
                .andExpect(jsonPath("$.segments.length()").value(2))
                .andExpect(jsonPath("$.segments[0].sequence").value(1))
                .andExpect(jsonPath("$.segments[0].remainingSeats").value(15))
                .andExpect(jsonPath("$.segments[1].sequence").value(2));
    }

    @Test
    void getTripDetails_driverToken_getSuccess() throws Exception {
        Long tripId = addTrip(TripStatus.SCHEDULED, null);
        addSegments(tripId);
        String token = getTokenFor(9L, Role.DRIVER);
        mockMvc.perform(get("/api/trips/{tripId}", tripId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trip.id").value(tripId))
                .andExpect(jsonPath("$.trip.driverId").isEmpty())
                .andExpect(jsonPath("$.trip.capacity").value(15))
                .andExpect(jsonPath("$.trip.status").value(TripStatus.SCHEDULED.toString()))
                .andExpect(jsonPath("$.trip.cancelReason").isEmpty())
                .andExpect(jsonPath("$.trip.routeId").value(routeId))
                .andExpect(jsonPath("$.trip.departureTime").value("08:00:00"))
                .andExpect(jsonPath("$.segments.length()").value(2))
                .andExpect(jsonPath("$.segments[0].sequence").value(1))
                .andExpect(jsonPath("$.segments[0].remainingSeats").value(15))
                .andExpect(jsonPath("$.segments[1].sequence").value(2));
    }
}