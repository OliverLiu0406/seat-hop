package com.seathop.service;

import java.math.BigDecimal;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.seathop.mapper.StopMapper;
import com.seathop.dto.*;
import com.seathop.model.Stop;
import com.seathop.exception.BusinessException;

@Service
public class StopService {
    private final StopMapper stopMapper;

    public StopService(StopMapper stopMapper) {
        this.stopMapper = stopMapper;
    }

    /**
     * Create a new stop and insert in database
     * 
     * @apiNote latitude and longitude are Composite Unique Index, name can be
     *          repaeated
     * @param req CreateStopRequest(name, latitude, longitude)
     */
    public void createNewStop(CreateStopRequest req) {
        if (stopMapper.isLatLonExist(req.latitude(), req.longitude()))
            throw new BusinessException(HttpStatus.CONFLICT, "Latitude and longtitude exist");
        Stop stop = new Stop();
        stop.setName(req.name());
        stop.setLatitude(req.latitude());
        stop.setLongitude(req.longitude());
        stopMapper.insert(stop);
    }

    public void modifyStop(Long stopId, ModifyStopRequest req) {
        String newName = req.name();
        BigDecimal newLat = req.latitude();
        BigDecimal newLon = req.longitude();
        Stop targetStop = stopMapper.getStopById(stopId);

        if (targetStop == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Stop Not Found");
        if (newName == null && newLat == null && newLon == null)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "No fields to update");

        Stop stop = new Stop();
        stop.setId(stopId);
        stop.setLatitude(newLat);
        stop.setLongitude(newLon);
        stop.setName(newName);

        try {
            stopMapper.updateById(stop);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "Latitude and longitude already exist");
        }
    }

    public void deleteStop(Long stopId) {
        Stop stop = stopMapper.getStopById(stopId);
        if (stop == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Stop not found");
        try {
            stopMapper.deleteById(stopId);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "Stop is in some routes");
        }
    }

    public GetStopsResponse getAllStops() {
        return new GetStopsResponse(stopMapper.getAllStops());
    }

    public GetStopsResponse getStopsByName(String name) {
        return new GetStopsResponse(stopMapper.getAllStopsByName(name));
    }
}
