/*
Controller 层参数绑定异常统一处理
 */
package com.xqy.snsdemo.im.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(basePackages = "com.mix_social.im.controller")
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<String> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        System.out.println("[GLOBAL EXCEPTION] 捕获 MethodArgumentTypeMismatchException: " + ex.getValue());
        String msg = "参数类型错误: " + ex.getName() + "，值=" + ex.getValue();
        return ResponseEntity.badRequest().body(msg);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAll(Exception ex) {
        System.out.println("[GLOBAL EXCEPTION] 捕获 handleAll: " + ex.getMessage());
        ex.printStackTrace();
        return ResponseEntity.status(500).body("服务器内部错误: " + ex.getMessage());
    }
}
