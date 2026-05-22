package com.leave.common;

/**
 * 常量定义
 */
public class Constants {

    /** 用户类型：学生 */
    public static final String USER_TYPE_STUDENT = "student";

    /** 用户类型：教师 */
    public static final String USER_TYPE_TEACHER = "teacher";

    /** 请假状态：待审核 */
    public static final String LEAVE_STATUS_PENDING = "0";

    /** 请假状态：已通过 */
    public static final String LEAVE_STATUS_APPROVED = "1";

    /** 请假状态：已驳回 */
    public static final String LEAVE_STATUS_REJECTED = "2";

    /** 请假类型：病假 */
    public static final String LEAVE_TYPE_SICK = "sick";

    /** 请假类型：事假 */
    public static final String LEAVE_TYPE_PERSONAL = "personal";

    /** 请假类型：其他 */
    public static final String LEAVE_TYPE_OTHER = "other";

    /** Token 前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** Token 请求头 */
    public static final String TOKEN_HEADER = "Authorization";

    /** Redis Token 前缀 */
    public static final String REDIS_TOKEN_PREFIX = "leave:token:";

    /** Token 过期时间（毫秒）24小时 */
    public static final long TOKEN_EXPIRE_TIME = 24 * 60 * 60 * 1000L;
}
