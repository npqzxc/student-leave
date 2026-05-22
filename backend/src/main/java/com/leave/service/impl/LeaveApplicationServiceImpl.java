package com.leave.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.leave.common.Constants;
import com.leave.dto.LeaveApplyDTO;
import com.leave.dto.LeaveAuditDTO;
import com.leave.dto.LeaveQueryDTO;
import com.leave.entity.LeaveApplication;
import com.leave.entity.Student;
import com.leave.entity.Teacher;
import com.leave.mapper.LeaveApplicationMapper;
import com.leave.service.LeaveApplicationService;
import com.leave.service.StudentService;
import com.leave.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 请假申请 Service 实现类
 */
@Service
@RequiredArgsConstructor
public class LeaveApplicationServiceImpl extends ServiceImpl<LeaveApplicationMapper, LeaveApplication> implements LeaveApplicationService {

    private final StudentService studentService;
    private final TeacherService teacherService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean apply(Long studentId, LeaveApplyDTO dto) {
        Student student = studentService.getById(studentId);
        if (student == null) {
            return false;
        }

        LeaveApplication leave = new LeaveApplication();
        leave.setStudentId(studentId);
        leave.setStudentName(student.getName());
        leave.setStudentNo(student.getStudentNo());
        leave.setClassName(student.getClassName());
        leave.setLeaveType(dto.getLeaveType());
        leave.setStartTime(dto.getStartTime());
        leave.setEndTime(dto.getEndTime());
        leave.setReason(dto.getReason());
        leave.setStatus(Constants.LEAVE_STATUS_PENDING);
        leave.setCreateTime(LocalDateTime.now());

        return save(leave);
    }

    @Override
    public IPage<LeaveApplication> getStudentLeaveList(Long studentId, LeaveQueryDTO query) {
        Page<LeaveApplication> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<LeaveApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaveApplication::getStudentId, studentId);

        // 状态筛选
        if (StringUtils.isNotBlank(query.getStatus())) {
            wrapper.eq(LeaveApplication::getStatus, query.getStatus());
        }

        // 日期范围筛选
        if (StringUtils.isNotBlank(query.getStartDate())) {
            LocalDateTime startDateTime = LocalDateTime.parse(query.getStartDate() + " 00:00:00",
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.ge(LeaveApplication::getCreateTime, startDateTime);
        }
        if (StringUtils.isNotBlank(query.getEndDate())) {
            LocalDateTime endDateTime = LocalDateTime.parse(query.getEndDate() + " 23:59:59",
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.le(LeaveApplication::getCreateTime, endDateTime);
        }

        wrapper.orderByDesc(LeaveApplication::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public IPage<LeaveApplication> getAllLeaveList(LeaveQueryDTO query) {
        Page<LeaveApplication> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<LeaveApplication> wrapper = new LambdaQueryWrapper<>();

        // 学生姓名筛选
        if (StringUtils.isNotBlank(query.getStudentName())) {
            wrapper.like(LeaveApplication::getStudentName, query.getStudentName());
        }

        // 状态筛选
        if (StringUtils.isNotBlank(query.getStatus())) {
            wrapper.eq(LeaveApplication::getStatus, query.getStatus());
        }

        // 日期范围筛选
        if (StringUtils.isNotBlank(query.getStartDate())) {
            LocalDateTime startDateTime = LocalDateTime.parse(query.getStartDate() + " 00:00:00",
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.ge(LeaveApplication::getCreateTime, startDateTime);
        }
        if (StringUtils.isNotBlank(query.getEndDate())) {
            LocalDateTime endDateTime = LocalDateTime.parse(query.getEndDate() + " 23:59:59",
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.le(LeaveApplication::getCreateTime, endDateTime);
        }

        wrapper.orderByDesc(LeaveApplication::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean audit(Long teacherId, LeaveAuditDTO dto) {
        LeaveApplication leave = getById(dto.getId());
        if (leave == null) {
            return false;
        }

        // 只能审核待审核的申请
        if (!Constants.LEAVE_STATUS_PENDING.equals(leave.getStatus())) {
            return false;
        }

        Teacher teacher = teacherService.getById(teacherId);
        if (teacher == null) {
            return false;
        }

        LeaveApplication update = new LeaveApplication();
        update.setId(dto.getId());
        update.setStatus(dto.getStatus());
        update.setAuditReason(dto.getAuditReason());
        update.setAuditTeacherId(teacherId);
        update.setAuditTeacherName(teacher.getName());
        update.setAuditTime(LocalDateTime.now());

        return updateById(update);
    }

    @Override
    public LeaveApplication getDetail(Long id) {
        return getById(id);
    }

    @Override
    public long countPending() {
        return count(new LambdaQueryWrapper<LeaveApplication>()
                .eq(LeaveApplication::getStatus, Constants.LEAVE_STATUS_PENDING));
    }
}
