package com.leave.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.leave.entity.Student;

/**
 * 学生 Service 接口
 */
public interface StudentService extends IService<Student> {

    /**
     * 根据学号查询学生
     */
    Student getByStudentNo(String studentNo);

    /**
     * 更新学生信息
     */
    boolean updateInfo(Long id, String name, String phone, String email);

    /**
     * 修改密码
     */
    boolean updatePassword(Long id, String oldPassword, String newPassword);
}
