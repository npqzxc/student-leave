package com.leave.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.leave.common.Constants;
import com.leave.common.PageResult;
import com.leave.common.Result;
import com.leave.dto.LeaveApplyDTO;
import com.leave.dto.LeaveAuditDTO;
import com.leave.dto.LeaveQueryDTO;
import com.leave.entity.LeaveApplication;
import com.leave.security.SecurityUtils;
import com.leave.service.LeaveApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 请假控制器
 */
@Slf4j
@RestController
@RequestMapping("/leave")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveApplicationService leaveApplicationService;

    /**
     * 学生提交请假申请
     */
    @PostMapping("/apply")
    public Result<Void> apply(@Validated @RequestBody LeaveApplyDTO dto) {
        Long userId = SecurityUtils.getUserId();
        String userType = SecurityUtils.getUserType();

        if (!Constants.USER_TYPE_STUDENT.equals(userType)) {
            return Result.error("只有学生可以提交请假申请");
        }

        log.info("学生提交请假申请: studentId={}, leaveType={}", userId, dto.getLeaveType());

        // 校验时间
        if (dto.getStartTime().isAfter(dto.getEndTime())) {
            return Result.error("开始时间不能晚于结束时间");
        }

        boolean success = leaveApplicationService.apply(userId, dto);
        return success ? Result.success("提交成功", null) : Result.error("提交失败");
    }

    /**
     * 学生查看自己的请假记录
     */
    @GetMapping("/myList")
    public PageResult<LeaveApplication> getMyLeaveList(LeaveQueryDTO query) {
        Long userId = SecurityUtils.getUserId();
        String userType = SecurityUtils.getUserType();

        if (!Constants.USER_TYPE_STUDENT.equals(userType)) {
            return PageResult.success(null, 0);
        }

        IPage<LeaveApplication> page = leaveApplicationService.getStudentLeaveList(userId, query);
        return PageResult.success(page.getRecords(), page.getTotal());
    }

    /**
     * 教师查看全部请假记录
     */
    @GetMapping("/list")
    public PageResult<LeaveApplication> getAllLeaveList(LeaveQueryDTO query) {
        String userType = SecurityUtils.getUserType();

        if (!Constants.USER_TYPE_TEACHER.equals(userType)) {
            return PageResult.success(null, 0);
        }

        IPage<LeaveApplication> page = leaveApplicationService.getAllLeaveList(query);
        return PageResult.success(page.getRecords(), page.getTotal());
    }

    /**
     * 教师审核请假申请
     */
    @PutMapping("/audit")
    public Result<Void> audit(@Validated @RequestBody LeaveAuditDTO dto) {
        Long userId = SecurityUtils.getUserId();
        String userType = SecurityUtils.getUserType();

        if (!Constants.USER_TYPE_TEACHER.equals(userType)) {
            return Result.error("只有教师可以审核请假申请");
        }

        // 校验状态
        if (!Constants.LEAVE_STATUS_APPROVED.equals(dto.getStatus()) && 
            !Constants.LEAVE_STATUS_REJECTED.equals(dto.getStatus())) {
            return Result.error("审核状态无效");
        }

        log.info("教师审核请假申请: teacherId={}, leaveId={}, status={}", userId, dto.getId(), dto.getStatus());

        boolean success = leaveApplicationService.audit(userId, dto);
        return success ? Result.success("审核成功", null) : Result.error("审核失败");
    }

    /**
     * 获取请假详情
     */
    @GetMapping("/{id}")
    public Result<LeaveApplication> getDetail(@PathVariable Long id) {
        LeaveApplication leave = leaveApplicationService.getDetail(id);
        if (leave == null) {
            return Result.error("请假记录不存在");
        }

        // 学生只能查看自己的请假记录
        if (Constants.USER_TYPE_STUDENT.equals(SecurityUtils.getUserType())) {
            if (!leave.getStudentId().equals(SecurityUtils.getUserId())) {
                return Result.error("无权查看此记录");
            }
        }

        return Result.success(leave);
    }

    /**
     * 获取待审核数量（教师用）
     */
    @GetMapping("/pendingCount")
    public Result<Long> getPendingCount() {
        String userType = SecurityUtils.getUserType();

        if (!Constants.USER_TYPE_TEACHER.equals(userType)) {
            return Result.success(0L);
        }

        long count = leaveApplicationService.countPending();
        return Result.success(count);
    }
}
