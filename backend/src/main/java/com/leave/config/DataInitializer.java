package com.leave.config;

import com.leave.entity.Student;
import com.leave.entity.Teacher;
import com.leave.mapper.StudentMapper;
import com.leave.mapper.TeacherMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器 - 确保密码使用正确的加密
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        log.info("检查并初始化用户密码...");
        
        String defaultPassword = "123456";
        String encodedPassword = passwordEncoder.encode(defaultPassword);
        
        // 更新学生密码
        studentMapper.selectList(null).forEach(student -> {
            if (student.getPassword() == null || !student.getPassword().startsWith("$2a$") ||
                !passwordEncoder.matches(defaultPassword, student.getPassword())) {
                student.setPassword(encodedPassword);
                studentMapper.updateById(student);
                log.info("已更新学生 {} 的密码", student.getStudentNo());
            }
        });
        
        // 更新教师密码
        teacherMapper.selectList(null).forEach(teacher -> {
            if (teacher.getPassword() == null || !teacher.getPassword().startsWith("$2a$") ||
                !passwordEncoder.matches(defaultPassword, teacher.getPassword())) {
                teacher.setPassword(encodedPassword);
                teacherMapper.updateById(teacher);
                log.info("已更新教师 {} 的密码", teacher.getTeacherNo());
            }
        });
        
        log.info("用户密码初始化完成，默认密码：{}", defaultPassword);
    }
}
