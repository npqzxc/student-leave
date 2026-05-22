package com.leave.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.leave.dto.LeaveApplyDTO;
import com.leave.dto.LeaveAuditDTO;
import com.leave.dto.LeaveQueryDTO;
import com.leave.entity.LeaveApplication;

/**
 * 请假申请 Service 接口
 */
public interface LeaveApplicationService extends IService<LeaveApplication> {

    /**
     * 学生提交请假申请
     */
    boolean apply(Long studentId, LeaveApplyDTO dto);

    /**
     * 查询学生自己的请假记录
     */
    IPage<LeaveApplication> getStudentLeaveList(Long studentId, LeaveQueryDTO query);

    /**
     * 查询所有请假记录（教师用）
     */
    IPage<LeaveApplication> getAllLeaveList(LeaveQueryDTO query);

    /**
     * 教师审核请假
     */
    boolean audit(Long teacherId, LeaveAuditDTO dto);

    /**
     * 获取请假详情
     */
    LeaveApplication getDetail(Long id);

    /**
     * 统计待审核数量
     */
    long countPending();
}
