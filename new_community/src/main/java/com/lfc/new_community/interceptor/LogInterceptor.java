package com.lfc.new_community.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.entity.OperationLog;
import com.lfc.new_community.entity.User;
import com.lfc.new_community.mapper.UserMapper;
import com.lfc.new_community.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Component
public class LogInterceptor implements HandlerInterceptor {

    private static final String START_TIME_ATTR = "__log_start_time__";

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        if (!(handler instanceof HandlerMethod)) return;
        HandlerMethod hm = (HandlerMethod) handler;
        LogAnnotation ann = hm.getMethodAnnotation(LogAnnotation.class);
        if (ann == null) return;
        try {
            Long startTime = (Long) request.getAttribute(START_TIME_ATTR);
            long cost = startTime == null ? 0L : (System.currentTimeMillis() - startTime);

            OperationLog logEntity = new OperationLog();
            Long userId = (Long) request.getAttribute("userId");
            if (userId != null) {
                try {
                    User user = userMapper.selectById(userId);
                    if (user != null && StringUtils.hasText(user.getUsername())) {
                        logEntity.setUsername(user.getUsername());
                    }
                } catch (Exception ignored) {}
            }
            if (!StringUtils.hasText(logEntity.getUsername())) logEntity.setUsername("匿名");

            logEntity.setOperation(ann.value());
            logEntity.setType(ann.type());
            logEntity.setIp(getClientIp(request));
            logEntity.setMethod(request.getMethod());
            logEntity.setUri(request.getRequestURI());

            try {
                Map<String, String[]> pm = request.getParameterMap();
                if (pm != null && !pm.isEmpty()) {
                    logEntity.setParams(objectMapper.writeValueAsString(pm));
                } else {
                    String qs = request.getQueryString();
                    if (StringUtils.hasText(qs)) logEntity.setParams("QUERY:" + qs);
                }
            } catch (Exception ignored) {}

            logEntity.setStatus(ex == null ? 1 : 0);
            logEntity.setCost(cost);
            logEntity.setCreateTime(LocalDateTime.now());

            operationLogService.asyncSave(logEntity);
        } catch (Exception e) {
            log.warn("记录操作日志失败: {}", e.getMessage());
        }
    }

    private String getClientIp(HttpServletRequest request) {
        try {
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("Proxy-Client-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("WL-Proxy-Client-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("X-Real-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            if (ip != null && ip.contains(",")) {
                ip = ip.split(",")[0].trim();
            }
            return ip;
        } catch (Exception e) {
            return "";
        }
    }
}
