package com.leave.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.leave.entity.Teacher;

/**
 * 教师 Service 接口
 */
public interface TeacherService extends IService<Teacher> {

    /**
     * 根据工号查询教师
     */
    Teacher getByTeacherNo(String teacherNo);

    /**
     * 更新教师信息
     */
    boolean updateInfo(Long id, String name, String phone, String email);

    /**
     * 修改密码
     */
    boolean updatePassword(Long id, String oldPassword, String newPassword);
}
