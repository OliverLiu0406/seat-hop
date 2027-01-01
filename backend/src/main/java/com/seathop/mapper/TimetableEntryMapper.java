package com.seathop.mapper;

import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seathop.model.TimetableEntry;

public interface TimetableEntryMapper extends BaseMapper<TimetableEntry> {

    @Select("SELECT EXISTS(SELECT * FROM timetable_entries WHERE id = #{id})")
    boolean isTimetableEntryExist(Long id);
}
