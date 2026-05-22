package com.leave.vo;

import lombok.Data;

/**
 * 用户信息 VO
 */
@Data
public class UserInfoVO {

    /** 用户ID */
    private Long id;

    /** 账号（学号/工号） */
    private String username;

    /** 姓名 */
    private String name;

    /** 性别 */
    private String gender;

    /** 班级（学生特有） */
    private String className;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像 */
    private String avatar;

    /** 用户类型 */
    private String userType;
}
