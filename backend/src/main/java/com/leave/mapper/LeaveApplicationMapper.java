package com.leave.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.leave.entity.LeaveApplication;
import org.apache.ibatis.annotations.Mapper;

/**
 * 请假申请 Mapper 接口
 */
@Mapper
public interface LeaveApplicationMapper extends BaseMapper<LeaveApplication> {
}
