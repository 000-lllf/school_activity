package com.example.activity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "\\d{7}", message = "学号必须是7位数字")
    private String studentId;

    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = ".{6,20}", message = "密码长度必须在6-20位之间")
    private String password;

    private String confirmPassword;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String college;
    private String major;

    @Pattern(regexp = "\\d{11}", message = "电话必须是11位数字")
    private String phone;

    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "验证码不能为空")
    private String captcha;
}
