package com.seathop.mapper;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seathop.model.Trip;

public interface TripMapper extends BaseMapper<Trip> {

    @Select("SELECT EXISTS(SELECT * FROM trips WHERE id = #{id})")
    boolean isTripExist(Long id);

    @Select("SELECT * FROM trips WHERE id = #{id}")
    Trip getTripById(Long id);

    @Select("SELECT EXISTS(SELECT * FROM trips WHERE id = #{id} AND status = 'CANCELED')")
    boolean isTripCanceled(Long id);

    @Select("""
            SELECT EXISTS(
                SELECT 1 FROM trips
                WHERE route_id = #{routeId}
                AND service_date = #{serviceDate}
                AND departure_time = #{departureTime}
                AND status != 'CANCELED')
            """)
    boolean isTripAtSameTime(@Param("routeId") Long routeId,
            @Param("serviceDate") LocalDate serviceDate,
            @Param("departureTime") LocalTime departureTime);

    @Select("SELECT * FROM trips WHERE service_date = #{serviceDate}")
    List<Trip> getTripByServiceDate(LocalDate serviceDate);

    @Select("SELECT * FROM trips WHERE service_date = #{serviceDate} AND status = 'SCHEDULED'")
    List<Trip> getScheduledTripByServiceDate(LocalDate serviceDate);
}
