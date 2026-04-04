package com.example.learningcheckin.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        // 记录详细错误信息到日志，但不返回给客户端
        logger.error("系统异常", e);
        // 生产环境返回通用错误信息
        return Result.error(500, "系统错误，请稍后重试");
    }
    
    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e) {
        logger.error("运行时异常", e);
        // RuntimeException通常是业务异常，可以返回具体消息
        return Result.error(400, e.getMessage());
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<String> handleIllegalArgumentException(IllegalArgumentException e) {
        logger.warn("参数异常: {}", e.getMessage());
        return Result.error(400, "参数错误：" + e.getMessage());
    }
}
