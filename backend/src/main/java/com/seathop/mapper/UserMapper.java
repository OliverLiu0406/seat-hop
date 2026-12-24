package com.seathop.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seathop.model.User;

public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM users WHERE email = #{email}")
    User getUserByEmail(String email);

    @Select("SELECT id FROM users WHERE email = #{email}")
    Long getUserIdByEmail(String email);

    @Select("SELECT suspended_until From users WHERE id = #{id}")
    LocalDateTime getUserSuspendedDateTime(Long id);

    @Update("UPDATE users SET username = #{username} WHERE id = #{id}")
    int updateUsername(@Param("id") Long id, @Param("username") String username);
}