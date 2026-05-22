package com.leave.vo;

import lombok.Data;

/**
 * 登录成功响应 VO
 */
@Data
public class LoginVO {

    /** Token */
    private String token;

    /** 用户ID */
    private Long userId;

    /** 用户名（学号/工号） */
    private String username;

    /** 姓名 */
    private String name;

    /** 用户类型 */
    private String userType;

    /** 头像 */
    private String avatar;
}
