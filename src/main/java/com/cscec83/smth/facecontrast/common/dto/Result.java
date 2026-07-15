package com.cscec83.smth.facecontrast.common.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 接口返回数据格式
 */
@Data
public class Result<T> implements Serializable {

    public static final String SYSTEM_MSG_CONTENT = "服务器忙，稍候请重试！";
    private static final long serialVersionUID = 1L;
    /**
     * 成功标志
     */
    private boolean success = true;
    /**
     * 返回处理消息
     */
    private String message = "操作成功！";
    /**
     * 返回代码
     */
    private Integer code = 0;
    /**
     * 返回数据对象 data
     */
    private T result;

    /**
     * 时间戳
     */
    private long timestamp = System.currentTimeMillis();

    public Result() {

    }

    public static <T> Result<T> ok() {
        Result<T> r = new Result<>();
        r.setCode(200);
        return r;
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = ok();
        r.result = data;
        return r;
    }

    public static <T> Result<T> fail(int code, String msg) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(msg);
        r.setSuccess(false);
        return r;
    }

    public static <T> Result<T> fail(String msg) {
        return fail(-1, msg);
    }
}
