package com.leave.security;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录用户信息
 */
@Data
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;

    /** 用户名（学号/工号） */
    private String username;

    /** 用户类型（student/teacher） */
    private String userType;

    /** Token */
    private String token;
}
