package com.seathop.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seathop.model.Stop;

public interface StopMapper extends BaseMapper<Stop> {

    @Select("SELECT EXISTS(SELECT * FROM stops WHERE latitude = #{latitude} AND longitude = #{longitude})")
    boolean isLatLonExist(@Param("latitude") BigDecimal latitude, @Param("longitude") BigDecimal longitude);

    @Select("SELECT * FROM stops WHERE name = #{name}")
    List<Stop> findStopByName(String name);

    @Select("SELECT * FROM stops WHERE id = #{id}")
    Stop findStopById(Long id);

    @Select("SELECT id FROM stops WHERE name = #{name}")
    List<Long> findIdByName(String name);

    @Update("UPDATE stops SET name = #{name} WHERE id = #{id}")
    int updateName(@Param("id") Long id, @Param("name") String name);

    @Update("UPDATE stops SET latitude = #{latitude} WHERE id = #{id}")
    int updateLatitude(@Param("id") Long id, @Param("latitude") BigDecimal latitude);

    @Update("UPDATE stops SET longitude = #{longitude} WHERE id = #{id}")
    int updateLongitude(@Param("id") Long id, @Param("longitude") BigDecimal longitude);

    @Select("SELECT * FROM stops")
    List<Stop> getAllStops();

    @Select("SELECT * FROM stops WHERE name = #{name}")
    List<Stop> getAllStopsByName(String name);
}
