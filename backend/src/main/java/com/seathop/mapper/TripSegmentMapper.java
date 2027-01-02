package com.seathop.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seathop.model.TripSegment;

public interface TripSegmentMapper extends BaseMapper<TripSegment> {

    @Select("SELECT * FROM trip_segments WHERE trip_id = #{tripId} ORDER BY sequence ASC")
    List<TripSegment> getAllSegmentsByTripId(Long tripId);
}
