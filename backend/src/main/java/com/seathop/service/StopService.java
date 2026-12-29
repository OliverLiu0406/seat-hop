package com.seathop.service;

import java.math.BigDecimal;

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

    public void modifyStop(ModifyStopRequest req) {
        String newName = req.name();
        BigDecimal newLat = req.latitude();
        BigDecimal newLon = req.longitude();
        Stop stop = stopMapper.findStopById(req.id());

        if (stop == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Stop Not Found");
        if (newLat != null && newLon != null && stopMapper.isLatLonExist(newLat, newLon) == true)
            throw new BusinessException(HttpStatus.CONFLICT, "Latitude and longtitude exist");
        if (newLat != null && newLon == null && stopMapper.isLatLonExist(newLat, stop.getLongitude()) == true)
            throw new BusinessException(HttpStatus.CONFLICT, "Latitude and longtitude exist");
        if (newLat == null && newLon != null && stopMapper.isLatLonExist(stop.getLatitude(), newLon) == true)
            throw new BusinessException(HttpStatus.CONFLICT, "Latitude and longtitude exist");

        if (newName != null)
            stopMapper.updateName(req.id(), newName);
        if (newLat != null)
            stopMapper.updateLatitude(req.id(), newLat);
        if (newLon != null)
            stopMapper.updateLongitude(req.id(), newLon);
    }

    public void deleteStop(DeleteStopRequest req) {
        Stop stop = stopMapper.findStopById(req.id());
        if (stop == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Stop Not Found");

        stopMapper.deleteById(req.id());
    }
}
