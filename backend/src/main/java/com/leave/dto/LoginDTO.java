package com.leave.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 登录请求 DTO
 */
@Data
public class LoginDTO {

    /** 账号（学号/工号） */
    @NotBlank(message = "账号不能为空")
    private String username;

    /** 密码 */
    @NotBlank(message = "密码不能为空")
    private String password;

    /** 用户类型（student/teacher） */
    @NotBlank(message = "用户类型不能为空")
    private String userType;
}
