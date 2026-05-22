package com.leave.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果封装
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    private long total;

    /** 列表数据 */
    private List<T> rows;

    /** 状态码 */
    private int code;

    /** 消息 */
    private String msg;

    public PageResult() {
        this.code = 200;
        this.msg = "查询成功";
    }

    public PageResult(List<T> rows, long total) {
        this.rows = rows;
        this.total = total;
        this.code = 200;
        this.msg = "查询成功";
    }

    /**
     * 成功
     */
    public static <T> PageResult<T> success(List<T> rows, long total) {
        return new PageResult<>(rows, total);
    }
}
