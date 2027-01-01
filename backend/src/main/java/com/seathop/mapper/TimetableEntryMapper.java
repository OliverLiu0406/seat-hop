package com.seathop.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seathop.model.TimetableEntry;

public interface TimetableEntryMapper extends BaseMapper<TimetableEntry> {

    @Select("SELECT EXISTS(SELECT * FROM timetable_entries WHERE id = #{id})")
    boolean isTimetableEntryExist(Long id);

    @Select("SELECT * FROM timetable_entries ORDER BY weekday, departure_time")
    List<TimetableEntry> getAllTimetableEntries();

    @Select("SELECT * FROM timetable_entries WHERE route_id = #{routeId} ORDER BY weekday, departure_time")
    List<TimetableEntry> getTimetableEntriesByRouteId(Long routeId);

    @Select("SELECT * FROM timetable_entries WHERE is_active = true ORDER BY weekday, departure_time")
    List<TimetableEntry> getAllActiveTimetableEntries();

    @Select("SELECT * FROM timetable_entries WHERE route_id = #{routeId} AND is_active = true ORDER BY weekday, departure_time")
    List<TimetableEntry> getActiveTimetableEntriesByRouteId(Long routeId);
}
