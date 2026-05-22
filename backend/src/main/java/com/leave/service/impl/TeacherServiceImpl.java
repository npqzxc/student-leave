package com.leave.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.leave.entity.Teacher;
import com.leave.mapper.TeacherMapper;
import com.leave.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 教师 Service 实现类
 */
@Service
@RequiredArgsConstructor
public class TeacherServiceImpl extends ServiceImpl<TeacherMapper, Teacher> implements TeacherService {

    private final PasswordEncoder passwordEncoder;

    @Override
    public Teacher getByTeacherNo(String teacherNo) {
        return getOne(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getTeacherNo, teacherNo)
                .eq(Teacher::getStatus, "0"));
    }

    @Override
    public boolean updateInfo(Long id, String name, String phone, String email) {
        Teacher teacher = new Teacher();
        teacher.setId(id);
        teacher.setName(name);
        teacher.setPhone(phone);
        teacher.setEmail(email);
        return updateById(teacher);
    }

    @Override
    public boolean updatePassword(Long id, String oldPassword, String newPassword) {
        Teacher teacher = getById(id);
        if (teacher == null) {
            return false;
        }
        if (!passwordEncoder.matches(oldPassword, teacher.getPassword())) {
            return false;
        }
        Teacher update = new Teacher();
        update.setId(id);
        update.setPassword(passwordEncoder.encode(newPassword));
        return updateById(update);
    }
}
