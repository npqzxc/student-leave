package com.leave.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 请假审核 DTO
 */
@Data
public class LeaveAuditDTO {

    /** 请假申请ID */
    @NotNull(message = "请假申请ID不能为空")
    private Long id;

    /** 审核状态（1通过 2驳回） */
    @NotBlank(message = "审核状态不能为空")
    private String status;

    /** 审核意见 */
    private String auditReason;
}
