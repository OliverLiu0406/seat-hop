package com.seathop.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.seathop.model.Route;

public interface RouteMapper extends BaseMapper<Route> {

    // is route name exist
    @Select("SELECT EXISTS(SELECT * FROM routes WHERE name = #{name})")
    boolean isRouteNameExist(String name);

    // is route name exist (except for this id)
    @Select("SELECT EXISTS(SELECT * FROM routes WHERE name = #{name} AND id != #{id})")
    boolean isRouteNameExistExcepThis(@Param("id") Long id, @Param("name") String name);

    @Select("SELECT * FROM routes WHERE id = #{id}")
    Route getRouteById(Long id);

    @Update("UPDATE routes SET name = #{name} WHERE id = #{id}")
    int updateRouteName(@Param("id") Long id, @Param("name") String name);

    @Select("SELECT * FROM routes")
    List<Route> getAllRoutes();

    @Select("SELECT * FROM routes WHERE name = #{name}")
    List<Route> getAllRoutesByName(String name);
}
