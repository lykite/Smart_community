package com.lfc.new_community.interceptor;

import com.alibaba.fastjson2.JSON;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.util.JwtUtil;
import com.lfc.new_community.util.TokenBlacklistLocalCache;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistLocalCache blacklistLocalCache;

    @Value("${jwt.header:Authorization}")
    private String header;

    @Value("${jwt.prefix:Bearer }")
    private String prefix;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String rawHeader = request.getHeader(header);
        String token = rawHeader;
        if (StringUtils.hasText(prefix) && StringUtils.hasText(token) && token.startsWith(prefix)) {
            token = token.substring(prefix.length());
        } else if (StringUtils.hasText(prefix) && StringUtils.hasText(token)) {
            String trimmed = prefix.trim();
            if (token.startsWith(trimmed + " ")) {
                token = token.substring((trimmed + " ").length());
            } else if (token.startsWith(trimmed)) {
                token = token.substring(trimmed.length());
                if (token.startsWith(" ")) token = token.substring(1);
            }
        }

        if (!StringUtils.hasText(token)) {
            log.warn("鉴权失败: 未携带token, uri={}, remote={}", request.getRequestURI(), request.getRemoteAddr());
            writeJsonResponse(response, Result.fail(401, "未登录，请先登录"));
            return false;
        }

        if (!jwtUtil.validateToken(token)) {
            log.warn("鉴权失败: token无效或已过期, uri={}, tokenHead={}", request.getRequestURI(),
                    token.length() > 8 ? token.substring(0, 8) : token);
            writeJsonResponse(response, Result.fail(401, "登录已过期，请重新登录"));
            return false;
        }

        Long userId;
        try {
            userId = jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            log.warn("鉴权失败: 解析userId异常: {}", e.getMessage());
            writeJsonResponse(response, Result.fail(401, "登录已过期，请重新登录"));
            return false;
        }

        String blacklistKey = "token-blacklist:" + sha256(token);
        boolean isBlacklisted = false;
        try {
            Boolean redisResult = redisTemplate.hasKey(blacklistKey);
            isBlacklisted = Boolean.TRUE.equals(redisResult);
        } catch (Exception e) {
            log.warn("Redis 不可用，黑名单从本地缓存读取: {}", e.getMessage());
            isBlacklisted = blacklistLocalCache.contains(blacklistKey);
        }
        if (isBlacklisted) {
            log.warn("鉴权失败: token已在黑名单, userId={}, uri={}", userId, request.getRequestURI());
            writeJsonResponse(response, Result.fail(401, "登录已失效，请重新登录"));
            return false;
        }

        request.setAttribute("userId", userId);
        try {
            request.setAttribute("username", jwtUtil.getUsernameFromToken(token));
        } catch (Exception ignored) {}
        request.setAttribute("token", token);

        return true;
    }

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(input.hashCode());
        }
    }

    private void writeJsonResponse(HttpServletResponse response, Result<?> result) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSON.toJSONString(result));
        response.getWriter().flush();
    }
}
