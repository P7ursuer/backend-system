package com.backend.backend_system.common.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 移动端接口异常处理：只作用于 AppMobileController，
 * 返回 {error, code} 并带上真实 HTTP 状态码（与 App 的 ApiClient 约定一致）。
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = com.backend.backend_system.controller.AppMobileController.class)
public class AppApiExceptionHandler {

    @ExceptionHandler(AppApiException.class)
    public ResponseEntity<Map<String, Object>> handleAppApi(AppApiException e) {
        return body(e.getStatus(), e.getMessage(), e.getCode(), e.getBizCode());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<Map<String, Object>> handleValidation(BindException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "请求参数不正确";
        return body(HttpStatus.BAD_REQUEST.value(), message, "BAD_REQUEST", 10001);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOther(Exception e) {
        log.error("移动端接口异常", e);
        return body(HttpStatus.INTERNAL_SERVER_ERROR.value(), "服务器内部错误", "INTERNAL_ERROR", 10002);
    }

    private ResponseEntity<Map<String, Object>> body(int status, String error, String code, int bizCode) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", error);
        body.put("code", bizCode > 0 ? bizCode : status);
        body.put("errorCode", code);
        return ResponseEntity.status(status).body(body);
    }
}
