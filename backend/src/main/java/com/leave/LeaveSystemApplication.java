package com.leave;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 学生请假管理系统启动类
 *
 * @author Leave System
 */
@SpringBootApplication
@MapperScan("com.leave.mapper")
public class LeaveSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(LeaveSystemApplication.class, args);
        System.out.println("====================================");
        System.out.println("  学生请假管理系统启动成功！");
        System.out.println("  后端地址: http://localhost:8080/api");
        System.out.println("====================================");
    }
}
