package com.seathop.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.seathop.dto.CreateExtraTripRequest;
import com.seathop.dto.CreateTripRequest;
import com.seathop.dto.GetTripDetailsResponse;
import com.seathop.dto.GetTripsResponse;
import com.seathop.dto.UpdateTripRequest;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.RouteMapper;
import com.seathop.mapper.RouteStopMapper;
import com.seathop.mapper.TimetableEntryMapper;
import com.seathop.mapper.TripMapper;
import com.seathop.mapper.TripSegmentMapper;
import com.seathop.mapper.UserMapper;
import com.seathop.model.RouteStop;
import com.seathop.model.TimetableEntry;
import com.seathop.model.Trip;
import com.seathop.model.TripSegment;
import com.seathop.model.TripStatus;

@Service
public class TripService {
    private final TripMapper tripMapper;
    private final TripSegmentMapper tripSegmentMapper;
    private final TimetableEntryMapper timetableEntryMapper;
    private final UserMapper userMapper;
    private final RouteMapper routeMapper;
    private final RouteStopMapper routeStopMapper;

    public TripService(TripMapper tripMapper, TripSegmentMapper tripSegmentMapper,
            TimetableEntryMapper timetableEntryMapper, UserMapper userMapper,
            RouteMapper routeMapper, RouteStopMapper routeStopMapper) {
        this.tripMapper = tripMapper;
        this.tripSegmentMapper = tripSegmentMapper;
        this.timetableEntryMapper = timetableEntryMapper;
        this.userMapper = userMapper;
        this.routeMapper = routeMapper;
        this.routeStopMapper = routeStopMapper;
    }

    private void createTripSegment(Long tripId) {
        Trip trip = tripMapper.getTripById(tripId);
        List<RouteStop> stops = routeStopMapper.getAllRouteStops(trip.getRouteId());
        int numOfStops = stops.size();
        if (numOfStops < 2)
            throw new BusinessException(HttpStatus.CONFLICT, "A route must have at least 2 stops");
        LocalDateTime start = LocalDateTime.of(trip.getServiceDate(), trip.getDepartureTime());
        for (int i = 0; i < numOfStops - 1; i++) {
            RouteStop from = stops.get(i);
            RouteStop to = stops.get(i + 1);
            if (from.getMinutesFromStart() >= to.getMinutesFromStart())
                throw new BusinessException(HttpStatus.CONFLICT, "Arrival time cannot early than departure time");

            TripSegment tripSegment = new TripSegment();
            tripSegment.setTripId(tripId);
            tripSegment.setFromStopId(stops.get(i).getStopId());
            tripSegment.setToStopId(stops.get(i + 1).getStopId());
            tripSegment.setSequence(i + 1);
            tripSegment.setRemainingSeats(trip.getCapacity());
            tripSegment.setDepartsAt(start.plusMinutes(from.getMinutesFromStart()));
            tripSegment.setArrivesAt(start.plusMinutes(to.getMinutesFromStart()));

            tripSegmentMapper.insert(tripSegment);
        }
    }

    @Transactional
    public void createTrip(CreateTripRequest req) {
        TimetableEntry entry = timetableEntryMapper.selectById(req.timetableEntryId());

        if (entry == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Timetable entry not found");
        if (entry.getIsActive() == false)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Timetable entry is inactive");
        if (!entry.getWeekday().name().equals(req.serviceDate().getDayOfWeek().name()))
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Service date does not match the weekday");
        if (req.driverId() != null && !userMapper.isDriver(req.driverId()))
            throw new BusinessException(HttpStatus.NOT_FOUND, "Driver Not Found");
        if (LocalDate.now().plusMonths(3).isBefore(req.serviceDate()))
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Service date must be within 3 months");
        if (LocalDateTime.of(req.serviceDate(), entry.getDepartureTime()).isBefore(LocalDateTime.now()))
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Departure time must be in the future");
        if (tripMapper.isTripAtSameTime(entry.getRouteId(), req.serviceDate(), entry.getDepartureTime()))
            throw new BusinessException(HttpStatus.CONFLICT, "A trip on this route already departs at this time");

        Trip trip = new Trip();
        trip.setTimetableEntryId(req.timetableEntryId());
        trip.setDriverId(req.driverId());
        trip.setServiceDate(req.serviceDate());
        trip.setCapacity(entry.getCapacity());
        trip.setStatus(TripStatus.SCHEDULED);
        trip.setRouteId(entry.getRouteId());
        trip.setDepartureTime(entry.getDepartureTime());

        try {
            tripMapper.insert(trip);
            createTripSegment(trip.getId());
        } catch (DuplicateKeyException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "Trip already exists for this date");
        }
    }

    @Transactional
    public void createExtraTrip(CreateExtraTripRequest req) {
        if (routeMapper.getRouteById(req.routeId()) == null)
            throw new BusinessException(HttpStatus.NOT_FOUND, "Route Not Found");
        if (req.driverId() != null && !userMapper.isDriver(req.driverId()))
            throw new BusinessException(HttpStatus.NOT_FOUND, "Driver Not Found");
        if (LocalDate.now().plusMonths(3).isBefore(req.serviceDate()))
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Service date must be within 3 months");
        if (LocalDateTime.of(req.serviceDate(), req.departureTime()).isBefore(LocalDateTime.now()))
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Departure time must be in the future");
        if (tripMapper.isTripAtSameTime(req.routeId(), req.serviceDate(), req.departureTime()))
            throw new BusinessException(HttpStatus.CONFLICT, "A trip on this route already departs at this time");

        Trip trip = new Trip();
        trip.setRouteId(req.routeId());
        trip.setServiceDate(req.serviceDate());
        trip.setDepartureTime(req.departureTime());
        trip.setCapacity(req.capacity());
        trip.setDriverId(req.driverId());
        trip.setStatus(TripStatus.SCHEDULED);

        try {
            tripMapper.insert(trip);
            createTripSegment(trip.getId());
        } catch (DuplicateKeyException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "A trip on this route already departs at this time");
        }
    }

    public void updateTrip(Long tripId, UpdateTripRequest req) {
        if (!tripMapper.isTripExist(tripId))
            throw new BusinessException(HttpStatus.NOT_FOUND, "Trip not found");

        Trip current = tripMapper.getTripById(tripId);
        if (req.status() == null && req.driverId() == null
                && req.capacity() == null && req.cancelReason() == null)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "No fields to update");
        if (current.getStatus() == TripStatus.SCHEDULED) {
            if (req.status() != null && (req.status() == TripStatus.SCHEDULED || req.status() == TripStatus.COMPLETED))
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "Cannot change trip status from " + current.getStatus() + " to " + req.status());
            if (req.driverId() != null && !userMapper.isDriver(req.driverId()))
                throw new BusinessException(HttpStatus.NOT_FOUND, "Driver Not Found");
            if (req.cancelReason() != null && req.status() != TripStatus.CANCELED)
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "Cancel reason is only allowed when canceling a trip");
            if (req.status() == TripStatus.IN_TRANSIT && current.getDriverId() == null && req.driverId() == null)
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Must assign a driver before switch status");
            // if status is in transit and capacity is about to update, new capacity cannot
            // lower than amount sold,
            // this constrain will be implemented after booking system done
        } else if (current.getStatus() == TripStatus.IN_TRANSIT) {
            if (req.status() != null && (req.status() == TripStatus.SCHEDULED || req.status() == TripStatus.IN_TRANSIT))
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "Cannot change trip status from " + current.getStatus() + " to " + req.status());
            if (req.driverId() != null || req.capacity() != null)
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "Driver and capacity cannot be changed while the trip is in transit");
            if (req.cancelReason() != null && req.status() != TripStatus.CANCELED) {
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "Cancel reason is only allowed when canceling a trip");
            }
        } else if (current.getStatus() == TripStatus.COMPLETED) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Completed trip cannot be modified");
        } else if (current.getStatus() == TripStatus.CANCELED) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Canceled trip cannot be modified");
        }

        if (req.status() == TripStatus.CANCELED && req.cancelReason() == null)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Cancel reason is required");

        Trip trip = new Trip();
        trip.setId(tripId);
        trip.setDriverId(req.driverId());
        trip.setCapacity(req.capacity());
        trip.setStatus(req.status());
        trip.setCancelReason(req.cancelReason());

        try {
            tripMapper.updateById(trip);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "Trip already exists for this date");
        }
    }

    public GetTripsResponse getTripsByServiceDate(LocalDate serviceDate) {
        return new GetTripsResponse(tripMapper.getTripByServiceDate(serviceDate));
    }

    public GetTripsResponse getScheduledTripByServiceDate(LocalDate serviceDate) {
        return new GetTripsResponse(tripMapper.getScheduledTripByServiceDate(serviceDate));
    }

    public GetTripDetailsResponse getTripDetails(Long tripId) {
        if (!tripMapper.isTripExist(tripId))
            throw new BusinessException(HttpStatus.NOT_FOUND, "Trip not found");
        return new GetTripDetailsResponse(tripMapper.getTripById(tripId),
                tripSegmentMapper.getAllSegmentsByTripId(tripId));
    }
}
