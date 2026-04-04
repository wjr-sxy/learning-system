package com.example.learningcheckin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.learningcheckin.annotation.RateLimit;
import com.example.learningcheckin.common.Constants;
import com.example.learningcheckin.common.Result;
import com.example.learningcheckin.entity.SysLog;
import com.example.learningcheckin.entity.User;
import com.example.learningcheckin.mapper.SysLogMapper;
import com.example.learningcheckin.mapper.UserMapper;
import com.example.learningcheckin.utils.JwtUtils;
import com.example.learningcheckin.utils.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.example.learningcheckin.dto.RegisterRequest;
import com.example.learningcheckin.service.EmailService;
import org.springframework.validation.BindingResult;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 认证控制器 - 处理用户登录、注册、获取当前用户信息
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SysLogMapper sysLogMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private EmailService emailService;

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/me")
    public Result<User> getCurrentUser() {
        try {
            User user = SecurityUtils.getCurrentUser();
            user.setPassword(null); // 不返回密码
            return Result.success(user);
        } catch (RuntimeException e) {
            return Result.error(401, e.getMessage());
        }
    }

    /**
     * 用户登录
     * 限流：同一IP 60秒内最多尝试5次
     */
    @PostMapping("/login")
    @RateLimit(key = "auth:login", time = 60, count = 5, limitType = RateLimit.LimitType.IP)
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginData, HttpServletRequest request) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        // 参数验证
        if (username == null || username.trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error(400, "密码不能为空");
        }

        SysLog log = new SysLog();
        log.setLogType("LOGIN");
        log.setModule("认证中心");
        log.setAction("用户登录: " + username);
        log.setIp(getClientIp(request));
        log.setCreateTime(LocalDateTime.now());

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            log.setStatus(1);
            log.setContent("用户不存在");
            sysLogMapper.insert(log);
            logger.warn("登录失败：用户不存在 - {}", username);
            return Result.error(401, "用户名或密码错误");
        }
        
        log.setUserId(user.getId());

        if (!passwordEncoder.matches(password, user.getPassword())) {
            log.setStatus(1);
            log.setContent("密码错误");
            sysLogMapper.insert(log);
            logger.warn("登录失败：密码错误 - 用户ID: {}", user.getId());
            return Result.error(401, "用户名或密码错误");
        }
        
        // 检查账号状态
        if (user.getStatus() != null && user.getStatus() == 1) {
            log.setStatus(1);
            log.setContent("账号已被封禁");
            sysLogMapper.insert(log);
            logger.warn("登录失败：账号已被封禁 - 用户ID: {}", user.getId());
            return Result.error(403, "账号已被封禁，请联系管理员");
        }

        // 生成JWT令牌
        String token = jwtUtils.generateToken(user.getUsername(), user.getRole());
        user.setPassword(null); // 不返回密码
        
        log.setStatus(0);
        log.setContent("登录成功");
        sysLogMapper.insert(log);
        logger.info("用户登录成功 - 用户ID: {}, 角色: {}", user.getId(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);

        return Result.success(data);
    }

    /**
     * 用户注册
     * 限流：同一IP 60秒内最多注册3次
     */
    @PostMapping("/register")
    @RateLimit(key = "auth:register", time = 60, count = 3, limitType = RateLimit.LimitType.IP)
    public Result<String> register(@Valid @RequestBody RegisterRequest registerRequest, 
                                   BindingResult bindingResult,
                                   HttpServletRequest request) {
        // 参数验证
        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.joining(", "));
            return Result.error(400, errorMessage);
        }

        // 检查用户名是否已存在
        if (userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, registerRequest.getUsername())) > 0) {
            logger.warn("注册失败：用户名已存在 - {}", registerRequest.getUsername());
            return Result.error(400, "用户名已存在");
        }

        // 检查邮箱是否已注册
        if (userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, registerRequest.getEmail())) > 0) {
            logger.warn("注册失败：邮箱已注册 - {}", registerRequest.getEmail());
            return Result.error(400, "邮箱已被注册");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setEmail(registerRequest.getEmail());
        user.setAvatar(registerRequest.getAvatar());
        user.setPoints(0);
        user.setRole(Constants.ROLE_USER);
        user.setStatus(0); // 正常状态
        user.setCreateTime(LocalDateTime.now());
        
        try {
            userMapper.insert(user);
            logger.info("用户注册成功 - 用户名: {}, 邮箱: {}", user.getUsername(), user.getEmail());
            
            // 记录注册日志
            SysLog log = new SysLog();
            log.setUserId(user.getId());
            log.setLogType("REGISTER");
            log.setModule("认证中心");
            log.setAction("用户注册");
            log.setIp(getClientIp(request));
            log.setStatus(0);
            log.setContent("注册成功");
            log.setCreateTime(LocalDateTime.now());
            sysLogMapper.insert(log);
            
            // 异步发送欢迎邮件
            try {
                emailService.sendWelcomeEmail(user.getEmail(), user.getUsername());
            } catch (Exception e) {
                logger.error("发送欢迎邮件失败", e);
                // 邮件发送失败不影响注册流程
            }
            
            return Result.success("注册成功");
        } catch (Exception e) {
            logger.error("用户注册失败", e);
            if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
                return Result.error(400, "用户已存在");
            }
            return Result.error(500, "注册失败，请稍后重试");
        }
    }

    /**
     * 获取客户端真实IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
            if (ip.indexOf(",") != -1) {
                ip = ip.split(",")[0];
            }
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
