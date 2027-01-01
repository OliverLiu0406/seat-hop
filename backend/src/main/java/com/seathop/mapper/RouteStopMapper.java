package com.seathop.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.seathop.model.RouteStop;

public interface RouteStopMapper extends BaseMapper<RouteStop> {

    // Get the last sequence of a given route. If route is empty, return 0
    // Sequence shall start at 1
    @Select("SELECT COALESCE(MAX(sequence), 0) FROM route_stops WHERE route_id = #{routeId}")
    Integer getLastSequence(Long routeId);

    // Shift stops at `fromSequence` and after it back by `k`,
    // so that `k` new stops can be inserted starting at `fromSequence`
    @Update("UPDATE route_stops SET sequence = sequence + #{k} WHERE sequence >= #{fromSequence} AND route_id = #{route_id} ORDER BY sequence DESC")
    int shiftBackward(@Param("route_id") Long routeId, @Param("fromSequence") int fromSequence,
            @Param("k") int numOfStopsInsert);

    @Update("UPDATE route_stops SET sequence = sequence - 1 WHERE sequence > #{fromSequence} AND route_id = #{route_id} ORDER BY sequence ASC")
    int shiftForward(@Param("route_id") Long routeId, @Param("fromSequence") int fromSequence);

    @Select("SELECT sequence FROM route_stops WHERE route_id = #{route_id} AND stop_id = #{stop_id}")
    int getSequence(@Param("route_id") Long routeId, @Param("stop_id") Long stopId);

    @Select("SELECT EXISTS(SELECT * FROM route_stops WHERE route_id = #{route_id} AND stop_id = #{stop_id})")
    boolean isStopInRoute(@Param("route_id") Long routeId, @Param("stop_id") Long stopId);

    @Delete("DELETE FROM route_stops WHERE route_id = #{route_id} AND stop_id = #{stop_id}")
    int removeStopFromRoute(@Param("route_id") Long routeId, @Param("stop_id") Long stopId);

    @Select("SELECT * FROM route_stops WHERE route_id = #{routeId} ORDER BY sequence ASC")
    List<RouteStop> getAllRouteStops(Long routeId);

    @Delete("DELETE FROM route_stops WHERE route_id = #{routeId}")
    int deleteRouteStopsByRouteId(Long routeId);
}
