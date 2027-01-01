package com.seathop.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.seathop.dto.CreateRouteRequest;
import com.seathop.dto.GetRoutesResponse;
import com.seathop.dto.ModifyRouteRequest;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.RouteMapper;
import com.seathop.mapper.RouteStopMapper;
import com.seathop.model.Route;

@Service
public class RouteService {
    private final RouteMapper routeMapper;
    private final RouteStopMapper routeStopMapper;

    public RouteService(RouteMapper routeMapper, RouteStopMapper routeStopMapper) {
        this.routeMapper = routeMapper;
        this.routeStopMapper = routeStopMapper;
    }

    public void createNewRoute(CreateRouteRequest req) {
        if (routeMapper.isRouteNameExist(req.name()))
            throw new BusinessException(HttpStatus.CONFLICT, "Route name already existed");
        Route route = new Route();
        route.setName(req.name());
        routeMapper.insert(route);
    }

    public void modifyRoute(Long routeId, ModifyRouteRequest req) {
        Route route = routeMapper.getRouteById(routeId);
        if (route == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route not found");
        if (routeMapper.isRouteNameExistExcepThis(routeId, req.name()))
            throw new BusinessException(HttpStatus.CONFLICT, "Route name already existed");
        routeMapper.updateRouteName(routeId, req.name());
    }

    @Transactional
    public void deleteRoute(Long routeId) {
        Route route = routeMapper.getRouteById(routeId);
        if (route == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route not found");

        try {
            routeStopMapper.deleteRouteStopsByRouteId(routeId);
            routeMapper.deleteById(routeId);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "Route is in some timetable entries");
        }
    }

    public GetRoutesResponse getAllRoutes() {
        return new GetRoutesResponse(routeMapper.getAllRoutes());
    }

    public GetRoutesResponse getRoutesByName(String name) {
        return new GetRoutesResponse(routeMapper.getAllRoutesByName(name));
    }
}
