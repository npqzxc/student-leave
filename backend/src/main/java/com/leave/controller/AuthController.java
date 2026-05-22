package com.leave.controller;

import com.leave.common.Constants;
import com.leave.common.Result;
import com.leave.dto.LoginDTO;
import com.leave.entity.Student;
import com.leave.entity.Teacher;
import com.leave.security.JwtUtils;
import com.leave.service.StudentService;
import com.leave.service.TeacherService;
import com.leave.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final StudentService studentService;
    private final TeacherService teacherService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO loginDTO) {
        log.info("用户登录: username={}, userType={}", loginDTO.getUsername(), loginDTO.getUserType());

        LoginVO loginVO = new LoginVO();

        if (Constants.USER_TYPE_STUDENT.equals(loginDTO.getUserType())) {
            // 学生登录
            Student student = studentService.getByStudentNo(loginDTO.getUsername());
            if (student == null) {
                return Result.error("账号不存在");
            }
            if (!passwordEncoder.matches(loginDTO.getPassword(), student.getPassword())) {
                return Result.error("密码错误");
            }

            String token = jwtUtils.generateToken(student.getId(), student.getStudentNo(), Constants.USER_TYPE_STUDENT);
            loginVO.setToken(token);
            loginVO.setUserId(student.getId());
            loginVO.setUsername(student.getStudentNo());
            loginVO.setName(student.getName());
            loginVO.setUserType(Constants.USER_TYPE_STUDENT);
            loginVO.setAvatar(student.getAvatar());

        } else if (Constants.USER_TYPE_TEACHER.equals(loginDTO.getUserType())) {
            // 教师登录
            Teacher teacher = teacherService.getByTeacherNo(loginDTO.getUsername());
            if (teacher == null) {
                return Result.error("账号不存在");
            }
            if (!passwordEncoder.matches(loginDTO.getPassword(), teacher.getPassword())) {
                return Result.error("密码错误");
            }

            String token = jwtUtils.generateToken(teacher.getId(), teacher.getTeacherNo(), Constants.USER_TYPE_TEACHER);
            loginVO.setToken(token);
            loginVO.setUserId(teacher.getId());
            loginVO.setUsername(teacher.getTeacherNo());
            loginVO.setName(teacher.getName());
            loginVO.setUserType(Constants.USER_TYPE_TEACHER);
            loginVO.setAvatar(teacher.getAvatar());

        } else {
            return Result.error("用户类型错误");
        }

        log.info("用户登录成功: userId={}, name={}", loginVO.getUserId(), loginVO.getName());
        return Result.success("登录成功", loginVO);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        log.info("用户退出登录");
        return Result.success("退出成功", null);
    }
}
