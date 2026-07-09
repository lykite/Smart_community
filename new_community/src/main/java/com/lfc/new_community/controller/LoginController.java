package com.lfc.new_community.controller;

import com.lfc.new_community.util.CaptchaLocalCache;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.User;
import com.lfc.new_community.form.CaptchaVO;
import com.lfc.new_community.form.LoginForm;
import com.lfc.new_community.service.UserService;
import com.lfc.new_community.util.JwtUtil;
import com.lfc.new_community.util.RandomUtil;
import com.wf.captcha.SpecCaptcha;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Tag(name = "认证授权")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class LoginController {

    private final UserService userService;
    private final StringRedisTemplate redisTemplate;
    private final JwtUtil jwtUtil;
    private final CaptchaLocalCache captchaLocalCache;

    private static final long CAPTCHA_EXPIRE_MS = 2 * 60 * 1000L;

    @Operation(summary = "获取验证码")
    @GetMapping("/captcha")
    public Result<CaptchaVO> captcha(String uuid) {
        if (!StringUtils.hasText(uuid)) {
            uuid = RandomUtil.generateUuid();
        }
        SpecCaptcha captcha = new SpecCaptcha(111, 36, 4);
        String text = captcha.text().toLowerCase();
        String key = "captcha:" + uuid;
        try {
            redisTemplate.opsForValue().set(key, text, 2, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis 不可用，验证码存入本地缓存: {}", e.getMessage());
            captchaLocalCache.put(key, text, CAPTCHA_EXPIRE_MS);
        }
        CaptchaVO vo = new CaptchaVO();
        vo.setUuid(uuid);
        String base64Img = captcha.toBase64();
        if (!base64Img.startsWith("data:image")) {
            base64Img = "data:image/png;base64," + base64Img;
        }
        vo.setImg(base64Img);
        return Result.success(vo);
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody @Valid LoginForm form) {
        String key = "captcha:" + form.getUuid();
        String real = null;
        try {
            real = redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("Redis 不可用，验证码从本地缓存读取: {}", e.getMessage());
            real = captchaLocalCache.get(key);
        }
        if (real == null) {
            return Result.fail("验证码不存在或已过期");
        }
        if (!real.equals(form.getCaptcha().toLowerCase())) {
            return Result.fail("验证码错误");
        }
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            captchaLocalCache.delete(key);
        }
        User user = userService.login(form.getUsername(), form.getPassword());
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), "[]");
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        return Result.success(data);
    }

    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    public Result<String> logout(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String token = (String) request.getAttribute("token");
        userService.logout(userId, token);
        return Result.success("登出成功");
    }
}
