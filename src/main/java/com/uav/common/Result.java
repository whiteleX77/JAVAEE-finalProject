package com.uav.common;

public class Result {
    private int code;
    private String msg;
    private Object data;

    public static Result ok(Object data) {
        Result r = new Result();
        r.code = 0;
        r.msg = "ok";
        r.data = data;
        return r;
    }

    public static Result fail(int code, String msg) {
        Result r = new Result();
        r.code = code;
        r.msg = msg;
        return r;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public Object getData() {
        return data;
    }
}
