package com.example.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.activity.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    @Select("SELECT * FROM user WHERE student_id = #{studentId} AND status = 1")
    User findByStudentId(String studentId);

    @Select("SELECT COUNT(*) FROM user WHERE student_id = #{studentId}")
    int countByStudentId(String studentId);

    @Select("SELECT * FROM user ORDER BY created_time DESC")
    List<User> selectAll();
}
