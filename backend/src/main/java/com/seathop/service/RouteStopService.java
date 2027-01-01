package com.seathop.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.seathop.dto.CreateNewRouteStopRequest;
import com.seathop.dto.GetRouteStopsResponse;
import com.seathop.dto.RouteStopItem;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.RouteMapper;
import com.seathop.mapper.RouteStopMapper;
import com.seathop.mapper.StopMapper;
import com.seathop.model.RouteStop;

@Service
public class RouteStopService {
    private final RouteStopMapper routeStopMapper;
    private final RouteMapper routeMapper;
    private final StopMapper stopMapper;

    public RouteStopService(RouteStopMapper routeStopMapper, RouteMapper routeMapper, StopMapper stopMapper) {
        this.routeStopMapper = routeStopMapper;
        this.routeMapper = routeMapper;
        this.stopMapper = stopMapper;
    }

    @Transactional
    public void createNewRouteStop(Long routeId, CreateNewRouteStopRequest req) {
        if (routeMapper.getRouteById(routeId) == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route not found");
        if (req.insertBeforeStopId() != null && req.insertAfterStopId() != null)
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "insertBeforeStopId and insertAfterStopId cannot both hold values");

        int sequenceCounter = routeStopMapper.getLastSequence(routeId) + 1;

        if (req.insertBeforeStopId() == null && req.insertAfterStopId() == null) {
            for (RouteStopItem stop : req.stops()) {
                if (stopMapper.getStopById(stop.stopId()) == null)
                    throw new BusinessException(HttpStatus.NOT_FOUND, "Stop (" + stop.stopId() + ") not found");
                RouteStop routeStop = new RouteStop(routeId, stop.stopId(), sequenceCounter,
                        stop.minutesFromStart());
                if (routeStopMapper.isStopInRoute(routeId, stop.stopId()))
                    throw new BusinessException(HttpStatus.CONFLICT,
                            "Stop (" + stop.stopId() + ") is already on this route");
                routeStopMapper.insert(routeStop);
                sequenceCounter++;
            }
            return;
        }

        int len = req.stops().size();
        int shiftBackwardFrom = -1;
        if (req.insertBeforeStopId() != null) {
            if (!routeStopMapper.isStopInRoute(routeId, req.insertBeforeStopId()))
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Reference stop is not in route");
            shiftBackwardFrom = routeStopMapper.getSequence(routeId, req.insertBeforeStopId());
            routeStopMapper.shiftBackward(routeId, shiftBackwardFrom, len);
        } else {
            if (!routeStopMapper.isStopInRoute(routeId, req.insertAfterStopId()))
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Reference stop is not in route");
            shiftBackwardFrom = routeStopMapper.getSequence(routeId, req.insertAfterStopId()) + 1;
            routeStopMapper.shiftBackward(routeId, shiftBackwardFrom, len);
        }
        sequenceCounter = shiftBackwardFrom;
        for (RouteStopItem stop : req.stops()) {
            if (stopMapper.getStopById(stop.stopId()) == null)
                throw new BusinessException(HttpStatus.NOT_FOUND, "Stop (" + stop.stopId() + ") not found");

            RouteStop routeStop = new RouteStop(routeId, stop.stopId(), sequenceCounter,
                    stop.minutesFromStart());
            if (routeStopMapper.isStopInRoute(routeId, stop.stopId()))
                throw new BusinessException(HttpStatus.CONFLICT,
                        "Stop (" + stop.stopId() + ") is already on this route");
            routeStopMapper.insert(routeStop);
            sequenceCounter++;
        }
    }

    @Transactional
    public void removeStopFromRoute(Long routeId, Long stopId) {
        if (!routeStopMapper.isStopInRoute(routeId, stopId))
            throw new BusinessException(HttpStatus.NOT_FOUND, "Stop not found in route");
        int targetSequence = routeStopMapper.getSequence(routeId, stopId);
        routeStopMapper.removeStopFromRoute(routeId, stopId);
        routeStopMapper.shiftForward(routeId, targetSequence);
    }

    public GetRouteStopsResponse getAllRouteStopsFromGivenRoute(Long routeId) {
        if (routeMapper.getRouteById(routeId) == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route not found");
        return new GetRouteStopsResponse(routeStopMapper.getAllRouteStops(routeId));
    }
}
