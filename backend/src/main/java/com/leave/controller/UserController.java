package com.leave.controller;

import com.leave.common.Constants;
import com.leave.common.Result;
import com.leave.dto.UserUpdateDTO;
import com.leave.entity.Student;
import com.leave.entity.Teacher;
import com.leave.security.SecurityUtils;
import com.leave.service.StudentService;
import com.leave.service.TeacherService;
import com.leave.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final StudentService studentService;
    private final TeacherService teacherService;

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<UserInfoVO> getUserInfo() {
        Long userId = SecurityUtils.getUserId();
        String userType = SecurityUtils.getUserType();

        if (userId == null || userType == null) {
            return Result.unauthorized();
        }

        UserInfoVO vo = new UserInfoVO();
        vo.setUserType(userType);

        if (Constants.USER_TYPE_STUDENT.equals(userType)) {
            Student student = studentService.getById(userId);
            if (student == null) {
                return Result.error("用户不存在");
            }
            vo.setId(student.getId());
            vo.setUsername(student.getStudentNo());
            vo.setName(student.getName());
            vo.setGender(student.getGender());
            vo.setClassName(student.getClassName());
            vo.setPhone(student.getPhone());
            vo.setEmail(student.getEmail());
            vo.setAvatar(student.getAvatar());
        } else {
            Teacher teacher = teacherService.getById(userId);
            if (teacher == null) {
                return Result.error("用户不存在");
            }
            vo.setId(teacher.getId());
            vo.setUsername(teacher.getTeacherNo());
            vo.setName(teacher.getName());
            vo.setPhone(teacher.getPhone());
            vo.setEmail(teacher.getEmail());
            vo.setAvatar(teacher.getAvatar());
        }

        return Result.success(vo);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/info")
    public Result<Void> updateUserInfo(@RequestBody UserUpdateDTO dto) {
        Long userId = SecurityUtils.getUserId();
        String userType = SecurityUtils.getUserType();

        if (userId == null || userType == null) {
            return Result.unauthorized();
        }

        boolean success;
        if (Constants.USER_TYPE_STUDENT.equals(userType)) {
            success = studentService.updateInfo(userId, dto.getName(), dto.getPhone(), dto.getEmail());
        } else {
            success = teacherService.updateInfo(userId, dto.getName(), dto.getPhone(), dto.getEmail());
        }

        return success ? Result.success() : Result.error("更新失败");
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody UserUpdateDTO dto) {
        Long userId = SecurityUtils.getUserId();
        String userType = SecurityUtils.getUserType();

        if (userId == null || userType == null) {
            return Result.unauthorized();
        }

        if (StringUtils.isBlank(dto.getOldPassword()) || StringUtils.isBlank(dto.getNewPassword())) {
            return Result.error("原密码和新密码不能为空");
        }

        boolean success;
        if (Constants.USER_TYPE_STUDENT.equals(userType)) {
            success = studentService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        } else {
            success = teacherService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        }

        if (!success) {
            return Result.error("原密码错误");
        }

        return Result.success("密码修改成功", null);
    }
}
