package com.seathop.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.seathop.dto.CreateTimetableEntryRequest;
import com.seathop.dto.GetTimetableEntriesResponse;
import com.seathop.dto.UpdateTimetableEntryRequest;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.RouteMapper;
import com.seathop.mapper.TimetableEntryMapper;
import com.seathop.model.TimetableEntry;

@Service
public class TimetableEntryService {
    private final TimetableEntryMapper timetableEntryMapper;
    private final RouteMapper routeMapper;

    public TimetableEntryService(TimetableEntryMapper timetableEntryMapper, RouteMapper routeMapper) {
        this.timetableEntryMapper = timetableEntryMapper;
        this.routeMapper = routeMapper;
    }

    @Transactional
    public void createTimetableEntry(CreateTimetableEntryRequest req) {
        if (routeMapper.getRouteById(req.routeId()) == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route not found");
        int numOfWeekdays = req.weekdays().size();

        for (int i = 0; i < numOfWeekdays; i++) {
            try {
                TimetableEntry entry = new TimetableEntry();
                entry.setRouteId(req.routeId());
                entry.setWeekday(req.weekdays().get(i));
                entry.setCapacity(req.capacity());
                entry.setDepartureTime(req.departureTime());
                entry.setIsActive(req.isActive());
                timetableEntryMapper.insert(entry);
            } catch (DuplicateKeyException e) {
                throw new BusinessException(HttpStatus.CONFLICT, "Duplicate timetable entry");
            }
        }
    }

    @Transactional
    public void updateTimetableEntry(Long timetableEntryId, UpdateTimetableEntryRequest req) {
        if (!timetableEntryMapper.isTimetableEntryExist(timetableEntryId))
            throw new BusinessException(HttpStatus.NOT_FOUND, "Timetable enrty not found");
        if (req.newRouteId() != null && routeMapper.getRouteById(req.newRouteId()) == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route not found");
        if (req.newRouteId() == null && req.newWeekday() == null && req.newDepartureTime() == null
                && req.newCapacity() == null && req.isActive() == null)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "No fields to update");
        try {
            TimetableEntry entry = new TimetableEntry();
            entry.setId(timetableEntryId);
            entry.setRouteId(req.newRouteId());
            entry.setWeekday(req.newWeekday());
            entry.setDepartureTime(req.newDepartureTime());
            entry.setCapacity(req.newCapacity());
            entry.setIsActive(req.isActive());
            timetableEntryMapper.updateById(entry);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "Duplicate timetable entry");
        }
    }

    @Transactional
    public void deleteTimetableEntry(Long id) {
        if (!timetableEntryMapper.isTimetableEntryExist(id))
            throw new BusinessException(HttpStatus.NOT_FOUND, "Timetable enrty not found");
        try {
            timetableEntryMapper.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "Timetable entry has trips, deactivate it instead");
        }
    }

    @Transactional
    public GetTimetableEntriesResponse getAllTimetableEntries() {
        List<TimetableEntry> entries = timetableEntryMapper.getAllTimetableEntries();
        return new GetTimetableEntriesResponse(entries);
    }

    @Transactional
    public GetTimetableEntriesResponse getTimetableEntriesByRouteId(Long routeId) {
        if (routeMapper.getRouteById(routeId) == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route not found");
        List<TimetableEntry> entries = timetableEntryMapper.getTimetableEntriesByRouteId(routeId);
        return new GetTimetableEntriesResponse(entries);
    }

    @Transactional
    public GetTimetableEntriesResponse getAllActiveTimetableEntries() {
        List<TimetableEntry> entries = timetableEntryMapper.getAllActiveTimetableEntries();
        return new GetTimetableEntriesResponse(entries);
    }

    @Transactional
    public GetTimetableEntriesResponse getActiveTimetableEntriesByRouteId(Long routeId) {
        if (routeMapper.getRouteById(routeId) == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route not found");
        List<TimetableEntry> entries = timetableEntryMapper.getActiveTimetableEntriesByRouteId(routeId);
        return new GetTimetableEntriesResponse(entries);
    }
}
