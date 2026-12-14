package com.campus.lostfound.controller;

import com.campus.lostfound.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 全局异常处理：把可预期的业务异常转换成统一的错误页面，避免出现 Whitelabel 报错页。
 *
 * <p>其余未预期异常交给 Spring Boot 默认错误处理（templates/error.html）。</p>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBizException(BizException ex, Model model, HttpServletRequest request) {
        model.addAttribute("errorTitle", "操作未完成");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorPath", request.getRequestURI());
        return "error/error";
    }
}
