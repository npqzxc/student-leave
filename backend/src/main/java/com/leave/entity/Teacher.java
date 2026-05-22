package com.leave.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教师实体类
 */
@Data
@TableName("tb_teacher")
public class Teacher {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 工号 */
    private String teacherNo;

    /** 姓名 */
    private String name;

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
