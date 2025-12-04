package com.work.collect.server.http.controller;

import com.work.collect.server.http.resp.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({Exception.class})
    @ResponseBody
    public BaseResponse<?> handle(Exception e) {
        log.error("系统异常", e);
        return BaseResponse.failed();
    }
}
