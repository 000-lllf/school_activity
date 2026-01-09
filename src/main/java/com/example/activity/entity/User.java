package com.example.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("student_id")
    private String studentId;

    private String password;
    private String name;
    private String college;
    private String major;
    private String phone;
    private String email;
    private String role; // STUDENT, ADMIN

    private Integer status; // 1-正常, 0-禁用

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    // 构造函数
    public User() {}
}
