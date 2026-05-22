package com.leave.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.leave.entity.Student;
import com.leave.mapper.StudentMapper;
import com.leave.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 学生 Service 实现类
 */
@Service
@RequiredArgsConstructor
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    private final PasswordEncoder passwordEncoder;

    @Override
    public Student getByStudentNo(String studentNo) {
        return getOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, studentNo)
                .eq(Student::getStatus, "0"));
    }

    @Override
    public boolean updateInfo(Long id, String name, String phone, String email) {
        Student student = new Student();
        student.setId(id);
        student.setName(name);
        student.setPhone(phone);
        student.setEmail(email);
        return updateById(student);
    }

    @Override
    public boolean updatePassword(Long id, String oldPassword, String newPassword) {
        Student student = getById(id);
        if (student == null) {
            return false;
        }
        if (!passwordEncoder.matches(oldPassword, student.getPassword())) {
            return false;
        }
        Student update = new Student();
        update.setId(id);
        update.setPassword(passwordEncoder.encode(newPassword));
        return updateById(update);
    }
}
