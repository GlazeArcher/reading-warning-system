package com.seth.reading.mapper;

import com.seth.reading.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    @Select("SELECT id, student_id AS studentId, username, password, real_name AS realName, role, status " +
            "FROM sys_user WHERE username = #{name}")
    User findByUsername(String username);
}
