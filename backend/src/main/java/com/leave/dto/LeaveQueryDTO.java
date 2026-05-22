package com.leave.dto;

import lombok.Data;

/**
 * 请假查询 DTO
 */
@Data
public class LeaveQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 学生姓名 */
    private String studentName;

    /** 请假状态 */
    private String status;

    /** 开始日期 */
    private String startDate;

    /** 结束日期 */
    private String endDate;
}
