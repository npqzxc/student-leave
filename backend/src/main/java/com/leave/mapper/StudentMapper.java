package com.leave.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.leave.entity.Student;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学生 Mapper 接口
 */
@Mapper
public interface StudentMapper extends BaseMapper<Student> {
}
