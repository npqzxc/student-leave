package com.leave.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 请假申请实体类
 */
@Data
@TableName("tb_leave")
public class LeaveApplication {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 学生ID */
    private Long studentId;

    /** 学生姓名 */
    private String studentName;

    /** 学号 */
    private String studentNo;

    /** 班级 */
    private String className;

    /** 请假类型（sick病假 personal事假 other其他） */
    private String leaveType;

    /** 开始时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 请假原因 */
    private String reason;

    /** 状态（0待审核 1已通过 2已驳回） */
    private String status;

    /** 审核教师ID */
    private Long auditTeacherId;

    /** 审核教师姓名 */
    private String auditTeacherName;

    /** 审核意见 */
    private String auditReason;

    /** 审核时间 */
    private LocalDateTime auditTime;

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
