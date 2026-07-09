package com.lfc.new_community.handler;

import com.lfc.new_community.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;
import org.mybatis.spring.MyBatisSystemException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.sql.SQLException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static String safeMsg(String msg, String fallback) {
        return (msg != null && !msg.isBlank()) ? msg : fallback;
    }

    private static String extractRootMessage(Throwable e) {
        if (e == null) return null;
        String best = null;
        Throwable cur = e;
        int depth = 0;
        while (cur != null && depth < 15) {
            String m = cur.getMessage();
            if (m != null && !m.isBlank() && best == null) {
                best = m;
            }
            if (cur instanceof SQLException || cur instanceof MyBatisSystemException
                    || cur instanceof DataAccessException || cur instanceof PersistenceException) {
                if (m != null && !m.isBlank()) best = m;
            }
            cur = cur.getCause();
            depth++;
        }
        return best;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数校验失败";
        log.warn("参数校验失败: {}", message);
        return Result.fail(400, safeMsg(message, "参数校验失败"));
    }

    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数绑定失败";
        log.warn("参数绑定失败: {}", message);
        return Result.fail(400, safeMsg(message, "参数绑定失败"));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleMissingParam(MissingServletRequestParameterException e) {
        return Result.fail(400, "缺少必要参数: " + e.getParameterName());
    }

    @ExceptionHandler({SecurityException.class, IllegalAccessException.class})
    public Result<Void> handleAccessDeniedException(Exception e) {
        return Result.fail(403, "无权限");
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public Result<Void> handleIllegalArgumentException(RuntimeException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.fail(400, safeMsg(e.getMessage(), "请求参数错误"));
    }

    @ExceptionHandler(NullPointerException.class)
    public Result<Void> handleNullPointerException(NullPointerException e) {
        log.error("空指针异常: {}", e.getMessage(), e);
        return Result.fail(500, "服务器数据异常：空指针错误，请检查数据库初始化数据");
    }

    @ExceptionHandler({MyBatisSystemException.class, DataAccessException.class, PersistenceException.class, SQLException.class})
    public Result<Void> handlePersistenceException(Exception e) {
        String rootMsg = extractRootMessage(e);
        log.error("数据库/MyBatis异常: {} | 根因: {}", e.getClass().getSimpleName(), rootMsg, e);
        String displayed = safeMsg(rootMsg, "数据库操作失败，请检查表结构是否正确创建");
        return Result.fail(500, "数据库异常: " + displayed);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Void> handleNotFound(NoHandlerFoundException e) {
        return Result.fail(404, "请求地址不存在");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        String rootMsg = extractRootMessage(e);
        log.error("服务器异常: {} | 根因: {}", e.getClass().getSimpleName(), rootMsg, e);
        return Result.fail(500, "服务器异常: " + safeMsg(rootMsg, "发生未知错误"));
    }
}
