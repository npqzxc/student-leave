package com.leave.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学生实体类
 */
@Data
@TableName("tb_student")
public class Student {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 学号 */
    private String studentNo;

    /** 姓名 */
    private String name;

    /** 性别（0男 1女） */
    private String gender;

    /** 班级 */
    private String className;

    /** 手机号 */
    private String phone;

    /** 密码 */
    @JsonIgnore
    private String password;

    /** 头像 */
    private String avatar;

    /** 邮箱 */
    private String email;

    /** 状态（0正常 1停用） */
    private String status;

    /** 删除标志（0正常 1删除） */
    @TableLogic
    private String delFlag;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
