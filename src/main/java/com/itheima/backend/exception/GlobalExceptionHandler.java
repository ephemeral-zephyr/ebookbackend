package com.itheima.backend.exception;

import com.itheima.backend.common.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 捕获所有 RuntimeException (包括我们在 Service 里抛出的 "用户名已存在" 等)
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e) {
        e.printStackTrace(); // 在控制台打印堆栈，方便后端排查
        // 将异常的 message (例如 "用户名已存在") 放入 Result 的 msg 字段返回
        return Result.error(e.getMessage() != null ? e.getMessage() : "操作失败");
    }

    /**
     * 捕获所有 Exception (兜底)
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        e.printStackTrace();
        return Result.error("服务器内部错误: " + e.getMessage());
    }
}