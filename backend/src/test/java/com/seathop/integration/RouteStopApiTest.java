package com.seathop.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.seathop.ApiTestBase;
import com.seathop.dto.CreateNewRouteStopRequest;
import com.seathop.dto.RemoveStopFromRouteRequest;
import com.seathop.dto.RouteStopItem;
import com.seathop.model.Role;
import com.seathop.model.Route;
import com.seathop.model.RouteStop;
import com.seathop.model.Stop;

public class RouteStopApiTest extends ApiTestBase {
    private Long stopAId;
    private Long stopBId;
    private Long stopCId;
    private Long stopDId;
    private Long stopEId;
    private Long stopFId;
    private Long stopGId;

    private Long routeAId;
    private Long routeBId;

    private Long addStop(String name, String lat, String lon) {
        Stop stop = new Stop();
        stop.setName(name);
        stop.setLatitude(new BigDecimal(lat));
        stop.setLongitude(new BigDecimal(lon));
        stopMapper.insert(stop);
        return stop.getId();
    }

    private Long addRoute(String name) {
        Route route = new Route();
        route.setName(name);
        routeMapper.insert(route);
        return route.getId();
    }

    private void addRouteStops(Long routeId, Long... stopIds) {
        for (int i = 0; i < stopIds.length; i++) {
            routeStopMapper.insert(new RouteStop(routeId, stopIds[i], i + 1, i * 10));
        }
    }

    @BeforeEach
    void setUp() {
        stopAId = addStop("stopA", "1", "1");
        stopBId = addStop("stopB", "2", "2");
        stopCId = addStop("stopC", "3", "3");
        stopDId = addStop("stopD", "4", "4");
        stopEId = addStop("stopE", "5", "5");
        stopFId = addStop("stopF", "6", "6");
        stopGId = addStop("stopG", "7", "7");

        routeAId = addRoute("routeA");
        routeBId = addRoute("routeB");
    }

    // --------------------------------------------------------------------------------------------------------------
    // CREATE_NEW_ROUTE_STOP-----------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void createNewRouteStop_validInfoDefault_createSuccess() throws Exception {
        RouteStopItem item1 = new RouteStopItem(stopAId, 0);
        RouteStopItem item2 = new RouteStopItem(stopBId, 10);
        RouteStopItem item3 = new RouteStopItem(stopEId, 25);
        List<RouteStopItem> items = List.of(item1, item2, item3);
        CreateNewRouteStopRequest req = new CreateNewRouteStopRequest(routeAId, items, null, null);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(post("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        List<RouteStop> routeStops = routeStopMapper.getAllRouteStops(routeAId);
        assertEquals(stopAId, routeStops.get(0).getStopId());
        assertEquals(1, routeStops.get(0).getSequence());
        assertEquals(stopBId, routeStops.get(1).getStopId());
        assertEquals(2, routeStops.get(1).getSequence());
        assertEquals(stopEId, routeStops.get(2).getStopId());
        assertEquals(3, routeStops.get(2).getSequence());
    }

    @Test
    void createNewRouteStop_someStopsNotExist_throwException() throws Exception {
        RouteStopItem item1 = new RouteStopItem(stopAId, 0);
        RouteStopItem item2 = new RouteStopItem(stopCId, 10);
        RouteStopItem item3 = new RouteStopItem(-999L, 25);
        List<RouteStopItem> items = List.of(item1, item2, item3);
        CreateNewRouteStopRequest req = new CreateNewRouteStopRequest(routeAId, items, null, null);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(post("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createNewRouteStop_routeNotExist_throwException() throws Exception {
        RouteStopItem item1 = new RouteStopItem(stopAId, 0);
        RouteStopItem item2 = new RouteStopItem(stopCId, 10);
        RouteStopItem item3 = new RouteStopItem(stopGId, 25);
        List<RouteStopItem> items = List.of(item1, item2, item3);
        CreateNewRouteStopRequest req = new CreateNewRouteStopRequest(-999L, items, null, null);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(post("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createNewRouteStop_insertBeforeStopD_insertSuccess() throws Exception {
        addRouteStops(routeBId, stopAId, stopBId, stopDId, stopEId);
        RouteStopItem item1 = new RouteStopItem(stopCId, 80);
        RouteStopItem item2 = new RouteStopItem(stopGId, 90);
        List<RouteStopItem> items = List.of(item1, item2);
        CreateNewRouteStopRequest req = new CreateNewRouteStopRequest(routeBId, items, stopDId, null);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(post("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        List<RouteStop> routeStops = routeStopMapper.getAllRouteStops(routeBId);
        assertEquals(stopAId, routeStops.get(0).getStopId());
        assertEquals(1, routeStops.get(0).getSequence());
        assertEquals(stopBId, routeStops.get(1).getStopId());
        assertEquals(2, routeStops.get(1).getSequence());
        assertEquals(stopCId, routeStops.get(2).getStopId());
        assertEquals(3, routeStops.get(2).getSequence());
        assertEquals(stopGId, routeStops.get(3).getStopId());
        assertEquals(4, routeStops.get(3).getSequence());
        assertEquals(stopDId, routeStops.get(4).getStopId());
        assertEquals(5, routeStops.get(4).getSequence());
        assertEquals(stopEId, routeStops.get(5).getStopId());
        assertEquals(6, routeStops.get(5).getSequence());
    }

    @Test
    void createNewRouteStop_insertAfterStopD_insertSuccess() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopDId, stopEId);
        RouteStopItem item1 = new RouteStopItem(stopCId, 80);
        RouteStopItem item2 = new RouteStopItem(stopGId, 90);
        List<RouteStopItem> items = List.of(item1, item2);
        CreateNewRouteStopRequest req = new CreateNewRouteStopRequest(routeAId, items, null, stopDId);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(post("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        List<RouteStop> routeStops = routeStopMapper.getAllRouteStops(routeAId);
        assertEquals(stopAId, routeStops.get(0).getStopId());
        assertEquals(1, routeStops.get(0).getSequence());
        assertEquals(stopBId, routeStops.get(1).getStopId());
        assertEquals(2, routeStops.get(1).getSequence());
        assertEquals(stopDId, routeStops.get(2).getStopId());
        assertEquals(3, routeStops.get(2).getSequence());
        assertEquals(stopCId, routeStops.get(3).getStopId());
        assertEquals(4, routeStops.get(3).getSequence());
        assertEquals(stopGId, routeStops.get(4).getStopId());
        assertEquals(5, routeStops.get(4).getSequence());
        assertEquals(stopEId, routeStops.get(5).getStopId());
        assertEquals(6, routeStops.get(5).getSequence());
    }

    @Test
    void createNewRouteStop_hasBothInsertBeforeAndAfter_throwException() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopDId, stopEId);
        RouteStopItem item1 = new RouteStopItem(stopCId, 80);
        RouteStopItem item2 = new RouteStopItem(stopGId, 90);
        List<RouteStopItem> items = List.of(item1, item2);
        CreateNewRouteStopRequest req = new CreateNewRouteStopRequest(routeAId, items, stopBId, stopDId);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(post("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createNewRouteStop_superAdminToken_insertSuccess() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopDId, stopEId);
        RouteStopItem item1 = new RouteStopItem(stopCId, 80);
        RouteStopItem item2 = new RouteStopItem(stopGId, 90);
        List<RouteStopItem> items = List.of(item1, item2);
        CreateNewRouteStopRequest req = new CreateNewRouteStopRequest(routeAId, items, null, null);
        String token = getTokenFor(9L, Role.SUPER_ADMIN);

        mockMvc.perform(post("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());
    }

    @Test
    void createNewRouteStop_driverToken_throwException() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopDId, stopEId);
        RouteStopItem item1 = new RouteStopItem(stopCId, 80);
        RouteStopItem item2 = new RouteStopItem(stopGId, 90);
        List<RouteStopItem> items = List.of(item1, item2);
        CreateNewRouteStopRequest req = new CreateNewRouteStopRequest(routeAId, items, null, null);
        String token = getTokenFor(9L, Role.DRIVER);

        mockMvc.perform(post("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createNewRouteStop_passengerToken_throwException() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopDId, stopEId);
        RouteStopItem item1 = new RouteStopItem(stopCId, 80);
        RouteStopItem item2 = new RouteStopItem(stopGId, 90);
        List<RouteStopItem> items = List.of(item1, item2);
        CreateNewRouteStopRequest req = new CreateNewRouteStopRequest(routeAId, items, null, null);
        String token = getTokenFor(9L, Role.PASSENGER);

        mockMvc.perform(post("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    // --------------------------------------------------------------------------------------------------------------
    // REMOVE_ROUTE_STOP---------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void removeStopFromRoute_validInfo_removeSuccess() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopCId, stopDId, stopEId, stopFId, stopGId);
        RemoveStopFromRouteRequest req = new RemoveStopFromRouteRequest(routeAId, stopCId);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(delete("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        List<RouteStop> routeStops = routeStopMapper.getAllRouteStops(routeAId);
        assertEquals(6, routeStops.size());
        assertEquals(stopAId, routeStops.get(0).getStopId());
        assertEquals(1, routeStops.get(0).getSequence());
        assertEquals(stopBId, routeStops.get(1).getStopId());
        assertEquals(2, routeStops.get(1).getSequence());
        assertEquals(stopDId, routeStops.get(2).getStopId());
        assertEquals(3, routeStops.get(2).getSequence());
        assertEquals(stopEId, routeStops.get(3).getStopId());
        assertEquals(4, routeStops.get(3).getSequence());
        assertEquals(stopFId, routeStops.get(4).getStopId());
        assertEquals(5, routeStops.get(4).getSequence());
        assertEquals(stopGId, routeStops.get(5).getStopId());
        assertEquals(6, routeStops.get(5).getSequence());
    }

    @Test
    void removeStopFromRoute_routeNotFound_throwException() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopCId, stopDId, stopEId, stopFId, stopGId);
        RemoveStopFromRouteRequest req = new RemoveStopFromRouteRequest(routeBId, stopCId);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(delete("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());

        List<RouteStop> routeStops = routeStopMapper.getAllRouteStops(routeAId);
        assertEquals(7, routeStops.size());
    }

    @Test
    void removeStopFromRoute_stopNotFound_throwException() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopCId, stopEId, stopFId, stopGId);
        RemoveStopFromRouteRequest req = new RemoveStopFromRouteRequest(routeAId, stopDId);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(delete("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());

        List<RouteStop> routeStops = routeStopMapper.getAllRouteStops(routeAId);
        assertEquals(6, routeStops.size());
    }

    @Test
    void removeStopFromRoute_superAdminToken_deleteSuccess() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopCId, stopDId, stopEId, stopFId, stopGId);
        RemoveStopFromRouteRequest req = new RemoveStopFromRouteRequest(routeAId, stopDId);
        String token = getTokenFor(9L, Role.SUPER_ADMIN);

        mockMvc.perform(delete("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        List<RouteStop> routeStops = routeStopMapper.getAllRouteStops(routeAId);
        assertEquals(6, routeStops.size());
    }

    @Test
    void removeStopFromRoute_driverToken_throwException() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopCId, stopDId, stopEId, stopFId, stopGId);
        RemoveStopFromRouteRequest req = new RemoveStopFromRouteRequest(routeAId, stopDId);
        String token = getTokenFor(9L, Role.DRIVER);

        mockMvc.perform(delete("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());

        List<RouteStop> routeStops = routeStopMapper.getAllRouteStops(routeAId);
        assertEquals(7, routeStops.size());
    }

    @Test
    void removeStopFromRoute_passengerToken_throwException() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopCId, stopDId, stopEId, stopFId, stopGId);
        RemoveStopFromRouteRequest req = new RemoveStopFromRouteRequest(routeAId, stopDId);
        String token = getTokenFor(9L, Role.PASSENGER);

        mockMvc.perform(delete("/api/admin/route-stops/route-stop").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());

        List<RouteStop> routeStops = routeStopMapper.getAllRouteStops(routeAId);
        assertEquals(7, routeStops.size());
    }

    // --------------------------------------------------------------------------------------------------------------
    // GET_ALL_ROUTE_STOPS_FROM_GIVEN_ROUTE--------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------------------------

    @Test
    void getAllRouteStopsFromGivenRoute_validInfo_getSuccess() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopCId, stopDId, stopEId, stopFId, stopGId);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(get("/api/users/route-stops/{routeId}", routeAId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stops.length()").value(7))
                .andExpect(jsonPath("$.stops[0].stopId").value(stopAId))
                .andExpect(jsonPath("$.stops[0].sequence").value(1))
                .andExpect(jsonPath("$.stops[6].stopId").value(stopGId))
                .andExpect(jsonPath("$.stops[6].sequence").value(7));
    }

    @Test
    void getAllRouteStopsFromGivenRoute_routeNotFound_throwException() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopCId, stopDId, stopEId, stopFId, stopGId);
        String token = getTokenFor(9L, Role.ADMIN);

        mockMvc.perform(get("/api/users/route-stops/{routeId}", -999L).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllRouteStopsFromGivenRoute_passengerToken_getSuccess() throws Exception {
        addRouteStops(routeAId, stopAId, stopBId, stopCId, stopDId, stopEId, stopFId, stopGId);
        String token = getTokenFor(9L, Role.PASSENGER);

        mockMvc.perform(get("/api/users/route-stops/{routeId}", routeAId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stops.length()").value(7))
                .andExpect(jsonPath("$.stops[0].stopId").value(stopAId))
                .andExpect(jsonPath("$.stops[0].sequence").value(1))
                .andExpect(jsonPath("$.stops[6].stopId").value(stopGId))
                .andExpect(jsonPath("$.stops[6].sequence").value(7));
    }
}