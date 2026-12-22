package com.intelliedu.controller;

import com.intelliedu.common.ApiResult;
import com.intelliedu.common.BusinessException;
import com.intelliedu.common.LoginUser;
import com.intelliedu.interceptor.AuthInterceptor;
import com.intelliedu.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 登录与退出：登录成功写入会话，退出销毁会话，受保护接口由 AuthInterceptor 校验。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResult<Map<String, Object>> login(@RequestBody Map<String, String> body, HttpServletRequest request) {
        String username = body.get("username");
        String password = body.get("password");

        LoginUser user = authService.login(username, password);

        // 登录成功后更换会话 ID，避免会话固定攻击
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(AuthInterceptor.SESSION_KEY, user);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("role", user.getRole());
        data.put("displayName", user.getDisplayName());
        data.put("studentId", user.getStudentId());
        return ApiResult.ok("登录成功", data);
    }

    @PostMapping("/logout")
    public ApiResult<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ApiResult.ok("已退出登录", null);
    }

    /** 前端页面加载时确认登录状态，未登录返回 401 由拦截器或本方法处理 */
    @GetMapping("/me")
    public ApiResult<Map<String, Object>> me(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        LoginUser user = session == null ? null : (LoginUser) session.getAttribute(AuthInterceptor.SESSION_KEY);
        if (user == null) {
            throw new BusinessException(401, "未登录或会话已过期");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("role", user.getRole());
        data.put("displayName", user.getDisplayName());
        data.put("studentId", user.getStudentId());
        return ApiResult.ok(data);
    }
}
