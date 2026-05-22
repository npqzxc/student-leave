package com.leave.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 请假申请 DTO
 */
@Data
public class LeaveApplyDTO {

    /** 请假类型（sick病假 personal事假 other其他） */
    @NotBlank(message = "请假类型不能为空")
    private String leaveType;

    /** 开始时间 */
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    /** 结束时间 */
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    /** 请假原因 */
    @NotBlank(message = "请假原因不能为空")
    private String reason;
}
