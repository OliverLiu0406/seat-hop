package com.seathop.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.seathop.dto.CreateRouteRequest;
import com.seathop.dto.DeleteRouteRequest;
import com.seathop.dto.ModifyRouteRequest;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.RouteMapper;
import com.seathop.model.Route;

@Service
public class RouteService {
    private final RouteMapper routeMapper;

    public RouteService(RouteMapper routeMapper) {
        this.routeMapper = routeMapper;
    }

    public void createNewRoute(CreateRouteRequest req) {
        if (routeMapper.isRouteNameExist(req.name()))
            throw new BusinessException(HttpStatus.CONFLICT, "Route name already existed");
        Route route = new Route();
        route.setName(req.name());
        routeMapper.insert(route);
    }

    public void modifyRoute(ModifyRouteRequest req) {
        Route route = routeMapper.getRouteById(req.id());
        if (route == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route not found");
        if (routeMapper.isRouteNameExistExcepThis(req.id(), req.name()))
            throw new BusinessException(HttpStatus.CONFLICT, "Route name already existed");
        routeMapper.updateRouteName(req.id(), req.name());
    }

    public void deleteRoute(DeleteRouteRequest req) {
        Route route = routeMapper.getRouteById(req.id());
        if (route == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route not found");

        routeMapper.deleteById(req.id());
    }
}
