package com.lfc.new_community.aop;

import com.alibaba.fastjson2.JSON;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.entity.OperationLog;
import com.lfc.new_community.service.OperationLogService;
import com.lfc.new_community.util.IPUtil;
import com.lfc.new_community.util.SpringContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Slf4j
// @Aspect
// @Component
// @Order(Ordered.HIGHEST_PRECEDENCE)
public class LogAspect {

    @Around("@annotation(logAnnotation)")
    public Object around(ProceedingJoinPoint joinPoint, LogAnnotation logAnnotation) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = null;
        Exception ex = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            ex = e;
            log.error("鎿嶄綔寮傚父: {}", e.getMessage(), e);
            throw e;
        } finally {
            saveLog(joinPoint, logAnnotation, start, ex);
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, LogAnnotation logAnnotation, long start, Exception ex) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }
            HttpServletRequest request = attributes.getRequest();

            OperationLog operationLog = new OperationLog();
            operationLog.setIp(IPUtil.getIp(request));
            operationLog.setMethod(request.getMethod());
            operationLog.setUri(request.getRequestURI());

            Object[] args = joinPoint.getArgs();
            try {
                operationLog.setParams(JSON.toJSONString(args));
            } catch (Exception e) {
                operationLog.setParams("params serialize error");
            }

            operationLog.setStatus(ex == null ? 1 : 0);
            operationLog.setCost(System.currentTimeMillis() - start);

            Object usernameObj = request.getAttribute("username");
            operationLog.setUsername(usernameObj != null ? usernameObj.toString() : "鍖垮悕");

            operationLog.setOperation(logAnnotation.value());
            operationLog.setType(logAnnotation.type());
            operationLog.setCreateTime(LocalDateTime.now());

            OperationLogService logService = SpringContextHolder.getBean(OperationLogService.class);
            if (logService != null) {
                logService.save(operationLog);
            }
        } catch (Exception e) {
            log.error("淇濆瓨鎿嶄綔鏃ュ織澶辫触: {}", e.getMessage(), e);
        }
    }
}
