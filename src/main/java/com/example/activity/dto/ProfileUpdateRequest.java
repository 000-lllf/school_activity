package com.example.activity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileUpdateRequest {

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6,max = 20,message = "密码长度必须在6-20个字符之间")
    private String currentPassword;

    @NotBlank(message = "确认密码不能为空")
    @Size(min = 6, max = 20, message = "新密码长度必须在6-20个字符之间")
    private String newPassword;

    private String confirmPassword;

    /**
     * 邮箱验证码 - 修改密码时必须提供
     */
    @NotBlank(message = "邮箱验证码不能为空")
    @Size(min = 6, max = 6, message = "邮箱验证码必须为6位")
    private String emailCode;

    private String email;
}
