package com.seathop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;

import com.seathop.dto.CreateExtraTripRequest;
import com.seathop.dto.CreateTripRequest;
import com.seathop.dto.UpdateTripRequest;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.*;
import com.seathop.model.*;

@ExtendWith(MockitoExtension.class)
public class TripServiceTests {
    @Mock
    TripMapper tripMapper;
    @Mock
    TripSegmentMapper tripSegmentMapper;
    @Mock
    TimetableEntryMapper timetableEntryMapper;
    @Mock
    UserMapper userMapper;
    @Mock
    RouteMapper routeMapper;
    @Mock
    RouteStopMapper routeStopMapper;
    @InjectMocks
    TripService tripService;

    private final LocalDate serviceDate = LocalDate.now().plusDays(7);

    private TimetableEntry setUpTimetableEntry(Long id, Long routeId, Integer capacity) {
        TimetableEntry entry = new TimetableEntry();
        entry.setId(id);
        entry.setRouteId(routeId);
        entry.setWeekday(Weekday.valueOf(serviceDate.getDayOfWeek().name()));
        entry.setDepartureTime(LocalTime.of(8, 0));
        entry.setCapacity(capacity);
        entry.setIsActive(true);
        return entry;
    }

    private Trip setUpTrip(Long id, Long routeId, Integer capacity, TripStatus status) {
        Trip trip = new Trip();
        trip.setId(id);
        trip.setRouteId(routeId);
        trip.setServiceDate(serviceDate);
        trip.setDepartureTime(LocalTime.of(8, 0));
        trip.setCapacity(capacity);
        trip.setStatus(status);
        return trip;
    }

    @Test
    void createTrip_duplicateKey_throwException() {
        var req = new CreateTripRequest(5L, serviceDate, null);

        when(timetableEntryMapper.selectById(5L)).thenReturn(setUpTimetableEntry(5L, 9L, 15));
        when(tripMapper.isTripAtSameTime(9L, serviceDate, LocalTime.of(8, 0))).thenReturn(false);
        when(tripMapper.insert(any(Trip.class))).thenThrow(new DuplicateKeyException("duplicate"));

        var ex = assertThrows(BusinessException.class, () -> tripService.createTrip(req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Trip already exists for this date", ex.getMessage());

        verify(tripSegmentMapper, never()).insert(any(TripSegment.class));
    }

    @Test
    void createExtraTrip_duplicateKey_throwException() {
        var req = new CreateExtraTripRequest(9L, 15, serviceDate, LocalTime.of(8, 0), null);

        when(routeMapper.getRouteById(9L)).thenReturn(new Route(9L, "testRoute", null, null));
        when(tripMapper.isTripAtSameTime(9L, serviceDate, LocalTime.of(8, 0))).thenReturn(false);
        when(tripMapper.insert(any(Trip.class))).thenThrow(new DuplicateKeyException("duplicate"));

        var ex = assertThrows(BusinessException.class, () -> tripService.createExtraTrip(req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("A trip on this route already departs at this time", ex.getMessage());

        verify(tripSegmentMapper, never()).insert(any(TripSegment.class));
    }

    @Test
    void updateTrip_inTransitWithoutDriver_throwException() {
        var req = new UpdateTripRequest(null, null, TripStatus.IN_TRANSIT, null);

        when(tripMapper.isTripExist(1L)).thenReturn(true);
        when(tripMapper.getTripById(1L)).thenReturn(setUpTrip(1L, 9L, 15, TripStatus.SCHEDULED));

        var ex = assertThrows(BusinessException.class, () -> tripService.updateTrip(1L, req));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("Must assign a driver before switch status", ex.getMessage());

        verify(tripMapper, never()).updateById(any(Trip.class));
    }

    @Test
    void updateTrip_completedTrip_throwException() {
        var req = new UpdateTripRequest(null, 20, null, null);

        when(tripMapper.isTripExist(1L)).thenReturn(true);
        when(tripMapper.getTripById(1L)).thenReturn(setUpTrip(1L, 9L, 15, TripStatus.COMPLETED));

        var ex = assertThrows(BusinessException.class, () -> tripService.updateTrip(1L, req));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("Completed trip cannot be modified", ex.getMessage());

        verify(tripMapper, never()).updateById(any(Trip.class));
    }
}
