package com.seathop.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seathop.model.User;

public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM users WHERE id = #{id}")
    User getUserById(Long id);

    @Select("SELECT id FROM users WHERE email = #{email}")
    Long getIdByEmail(String email);

    @Select("SELECT * FROM users WHERE email = #{email}")
    User getUserByEmail(String email);

    @Select("SELECT id FROM users WHERE email = #{email}")
    Long getUserIdByEmail(String email);

    @Select("SELECT suspended_until From users WHERE id = #{id}")
    LocalDateTime getUserSuspendedDateTime(Long id);

    @Update("UPDATE users SET username = #{username} WHERE id = #{id}")
    int updateUsername(@Param("id") Long id, @Param("username") String username);

    @Update("UPDATE users SET email = #{email} WHERE id = #{id}")
    int updateUserEmail(@Param("id") Long id, @Param("email") String emial);

    @Select("SELECT EXISTS(SELECT username FROM users WHERE username = #{username})")
    boolean isUsernameExist(String username);

    @Select("SELECT EXISTS(SELECT email FROM users WHERE email = #{email})")
    boolean isEmailExist(String email);

    @Select("SELECT EXISTS(SELECT * FROM users WHERE role = 'SUPER_ADMIN')")
    boolean isSuperAdminExist();

    @Select("SELECT password_hash FROM users WHERE id = #{id}")
    String getPasswordHash(Long id);

    @Update("UPDATE users SET password_hash = #{passwordHash}, token_version = token_version + 1 WHERE id = #{id}")
    Boolean updatePassword(@Param("id") Long id, @Param("passwordHash") String passwordHash);

    @Update("UPDATE users SET no_show_count = #{afterModify} WHERE id = #{id} AND role = 'PASSENGER'")
    Boolean updateNoShow(@Param("id") Long id, @Param("afterModify") Integer afterModify);

    @Select("SELECT EXISTS(SELECT id FROM users WHERE id = #{id})")
    Boolean isIdExist(Long id);

    @Select("SELECT token_version FROM users WHERE id = #{id}")
    Integer getTokenVersion(Long id);

    @Select("SELECT EXISTS(SELECT * FROM users WHERE id = #{id} AND role = 'DRIVER')")
    boolean isDriver(Long id);
}