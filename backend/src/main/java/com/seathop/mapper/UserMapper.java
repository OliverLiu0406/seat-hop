package com.seathop.mapper;

import org.apache.ibatis.annotations.Select;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seathop.model.User;

public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM users WHERE email = #{email}")
    User getUserByEmail(String email);

    @Select("SELECT suspended_until From users WHERE id = #{id}")
    LocalDateTime getUserSuspendedDateTime(Long id);
}