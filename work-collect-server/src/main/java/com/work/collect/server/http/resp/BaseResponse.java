package com.work.collect.server.http.resp;

import lombok.Data;

@Data
public class BaseResponse<T> {
    private boolean success;

    private T data;

    private String message;

    public static BaseResponse ok() {
        BaseResponse response = new BaseResponse();
        response.success = true;
        return response;
    }

    public static BaseResponse failed() {
        BaseResponse response = new BaseResponse();
        response.success = false;
        return response;
    }
}
