package com.example.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("signup")
public class SignUp {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)

    private Integer id;

    @TableField("student_id")

    private String studentId;

    @TableField("activity_id")

    private Integer activityId;

    //  `record_status` ENUM('available', 'disabled') DEFAULT 'available' COMMENT '记录状态',
   //默认为available，可以看见
    //取消则不可见改状态为disable
    @TableField("record_status")
    private String recordStatus;
    //  `signup_status` ENUM('registered', 'cancel') DEFAULT 'registered' COMMENT '报名状态',
    //报名状态，创建signup时默认为已报名，如果取消报名则改为未报名
    @TableField("signup_status")
    private String signupStatus;

    @TableField("signup_canceltime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime signupCanceltime;



    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    //最大取消次数默认为0，不能大于等于三次
    private Integer cancelCount;

}
