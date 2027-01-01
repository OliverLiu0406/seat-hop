package com.seathop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.seathop.dto.CreateRouteRequest;
import com.seathop.dto.ModifyRouteRequest;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.RouteMapper;
import com.seathop.mapper.RouteStopMapper;
import com.seathop.model.Route;

@ExtendWith(MockitoExtension.class)
public class RouteServiceTests {
    @Mock
    RouteMapper routeMapper;
    @Mock
    RouteStopMapper routeStopMapper;
    @InjectMocks
    RouteService routeService;

    private Route addRoute(Long id, String name) {
        Route route = new Route(id, name, null, null);
        routeMapper.insert(route);
        return route;
    }

    @Test
    void createNewRoute_validInfo_createSuccess() {
        CreateRouteRequest req = new CreateRouteRequest("testRoute");

        when(routeMapper.isRouteNameExist("testRoute")).thenReturn(false);

        ArgumentCaptor<Route> captor = ArgumentCaptor.forClass(Route.class);
        routeService.createNewRoute(req);

        verify(routeMapper).insert(captor.capture());
        Route route = captor.getValue();

        assertEquals("testRoute", route.getName());
    }

    @Test
    void createNewRoute_duplicateName_throwException() {
        CreateRouteRequest req = new CreateRouteRequest("testRoute");

        when(routeMapper.isRouteNameExist("testRoute")).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> routeService.createNewRoute(req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());

        verify(routeMapper, never()).insert(any(Route.class));
    }

    @Test
    void modifyRoute_validName_updateName() {
        Route route = addRoute(9L, "oldRoute");
        ModifyRouteRequest req = new ModifyRouteRequest("newRoute");

        when(routeMapper.getRouteById(9L)).thenReturn(route);
        when(routeMapper.isRouteNameExistExcepThis(9L, "newRoute")).thenReturn(false);
        when(routeMapper.updateRouteName(9L, "newRoute")).thenReturn(1);

        routeService.modifyRoute(9L, req);

        verify(routeMapper).updateRouteName(9L, "newRoute");
    }

    @Test
    void modifyRoute_newNameExist_throwException() {
        Route route = addRoute(9L, "oldRoute");
        ModifyRouteRequest req = new ModifyRouteRequest("anotherRoute");

        when(routeMapper.getRouteById(9L)).thenReturn(route);
        when(routeMapper.isRouteNameExistExcepThis(9L, "anotherRoute")).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> routeService.modifyRoute(9L, req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());

        verify(routeMapper, never()).updateRouteName(any(), any());
    }

    @Test
    void modifyRoute_routeNotExist_throwException() {
        ModifyRouteRequest req = new ModifyRouteRequest("newRoute");

        when(routeMapper.getRouteById(9L)).thenReturn(null);

        var ex = assertThrows(BusinessException.class, () -> routeService.modifyRoute(9L, req));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());

        verify(routeMapper, never()).updateRouteName(any(), any());
    }

    @Test
    void getAllRoutes_routesExist_returnAllRoutes() {
        Route route1 = new Route(1L, "defaultRoute", null, null);
        Route route2 = new Route(2L, "someWhere", null, null);

        when(routeMapper.getAllRoutes()).thenReturn(List.of(route1, route2));

        var result = routeService.getAllRoutes();

        assertEquals(List.of(route1, route2), result.routes());
    }

    @Test
    void getRoutesByName_nameExist_returnRoutes() {
        Route route = new Route(1L, "someWhere", null, null);

        when(routeMapper.getAllRoutesByName("someWhere")).thenReturn(List.of(route));

        var result = routeService.getRoutesByName("someWhere");

        assertEquals(List.of(route), result.routes());
    }

    @Test
    void getRoutesByName_nameNotExist_returnEmptyList() {
        when(routeMapper.getAllRoutesByName("someWhereDoesntExist")).thenReturn(List.of());

        var result = routeService.getRoutesByName("someWhereDoesntExist");

        assertEquals(0, result.routes().size());
    }
}
