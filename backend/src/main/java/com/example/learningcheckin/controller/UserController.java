package com.example.learningcheckin.controller;

import com.example.learningcheckin.annotation.RateLimit;
import com.example.learningcheckin.common.Result;
import com.example.learningcheckin.entity.Product;
import com.example.learningcheckin.entity.SysLog;
import com.example.learningcheckin.entity.User;
import com.example.learningcheckin.mapper.SysLogMapper;
import com.example.learningcheckin.mapper.UserMapper;
import com.example.learningcheckin.service.IProductService;
import com.example.learningcheckin.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 用户控制器 - 处理用户个人信息管理、装饰品佩戴、密码修改等
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SysLogMapper sysLogMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private IProductService productService;

    /**
     * 装备装饰品（头像框、皮肤、背景）
     */
    @PostMapping("/equip")
    @RateLimit(key = "user:equip", time = 10, count = 20, limitType = RateLimit.LimitType.USER)
    public Result<String> equipDecoration(@RequestBody Map<String, Object> body) {
        Long userId = SecurityUtils.getCurrentUserId();
        Long productId = Long.valueOf(body.get("productId").toString());
        String type = (String) body.get("type"); // "avatar", "skin", "background"
        
        // 验证类型
        if (!"avatar".equals(type) && !"skin".equals(type) && !"background".equals(type)) {
            return Result.error(400, "无效的装饰品类型");
        }
        
        // 验证所有权和有效期
        List<Product> owned = productService.getOwnedProducts(userId);
        Product target = owned.stream()
                .filter(p -> p.getId().equals(productId))
                .findFirst()
                .orElse(null);
        
        if (target == null) {
            logger.warn("用户尝试装备未拥有的装饰品 - 用户ID: {}, 商品ID: {}", userId, productId);
            return Result.error(400, "您未拥有该装饰品");
        }
        
        if (target.getExpireTime() != null && target.getExpireTime().isBefore(LocalDateTime.now())) {
            logger.warn("用户尝试装备已过期的装饰品 - 用户ID: {}, 商品ID: {}", userId, productId);
            return Result.error(400, "该装饰品已过期");
        }

        User user = userMapper.selectById(userId);
        if ("avatar".equals(type)) {
            user.setCurrentAvatarFrame(target.getImageUrl());
        } else if ("skin".equals(type)) {
            user.setCurrentSkin(target.getImageUrl());
        } else if ("background".equals(type)) {
            String bgUrl = target.getVideoUrl() != null && !target.getVideoUrl().isEmpty() 
                    ? target.getVideoUrl() 
                    : target.getImageUrl();
            user.setProfileBackground(bgUrl);
        }
        
        userMapper.updateById(user);
        logger.info("用户装备装饰品成功 - 用户ID: {}, 类型: {}, 商品ID: {}", userId, type, productId);
        return Result.success("装备成功");
    }

    /**
     * 佩戴/卸下头像框
     */
    @PostMapping("/wearDecoration")
    @RateLimit(key = "user:wear", time = 10, count = 20, limitType = RateLimit.LimitType.USER)
    public Result<String> wearDecoration(@RequestBody Map<String, Object> body) {
        Long userId = SecurityUtils.getCurrentUserId();
        String imageUrl = (String) body.get("imageUrl");

        User user = userMapper.selectById(userId);
        
        if (imageUrl == null || imageUrl.isEmpty()) {
            // 卸下装饰品
            user.setCurrentAvatarFrame(null);
            userMapper.updateById(user);
            logger.info("用户卸下头像框 - 用户ID: {}", userId);
            return Result.success("已卸下装饰品");
        }

        // 验证所有权
        List<Product> owned = productService.getOwnedProducts(userId);
        Product target = owned.stream()
                .filter(p -> imageUrl.equals(p.getImageUrl()))
                .findFirst()
                .orElse(null);

        if (target == null) {
            logger.warn("用户尝试佩戴未拥有的头像框 - 用户ID: {}", userId);
            return Result.error(400, "您未购买该头像框或已过期");
        }

        if (target.getExpireTime() != null && target.getExpireTime().isBefore(LocalDateTime.now())) {
            logger.warn("用户尝试佩戴已过期的头像框 - 用户ID: {}", userId);
            return Result.error(400, "该头像框已过期");
        }

        user.setCurrentAvatarFrame(imageUrl);
        userMapper.updateById(user);
        logger.info("用户佩戴头像框成功 - 用户ID: {}", userId);
        
        return Result.success("佩戴成功");
    }

    /**
     * 更新用户资料
     */
    @PutMapping("/profile")
    @RateLimit(key = "user:profile", time = 60, count = 10, limitType = RateLimit.LimitType.USER)
    public Result<User> updateProfile(@RequestBody Map<String, Object> body) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userMapper.selectById(userId);
        
        if (user == null) {
            return Result.error(404, "用户不存在");
        }

        // 更新邮箱
        if (body.containsKey("email")) {
            String email = (String) body.get("email");
            if (email != null && !email.isEmpty()) {
                // 验证邮箱格式
                if (!Pattern.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$", email)) {
                    return Result.error(400, "邮箱格式不正确");
                }
                // 检查邮箱是否已被其他用户使用
                Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                        .eq(User::getEmail, email)
                        .ne(User::getId, userId));
                if (count > 0) {
                    return Result.error(400, "该邮箱已被使用");
                }
                user.setEmail(email);
            }
        }
        
        // 更新头像
        if (body.containsKey("avatar")) {
            user.setAvatar((String) body.get("avatar"));
        }
        
        // 更新姓名
        if (body.containsKey("fullName")) {
            String fullName = (String) body.get("fullName");
            if (fullName != null && fullName.length() > 20) {
                return Result.error(400, "姓名长度不能超过20个字符");
            }
            user.setFullName(fullName);
        }
        
        // 更新学院
        if (body.containsKey("college")) {
            user.setCollege((String) body.get("college"));
        }
        
        // 更新手机号
        if (body.containsKey("phone")) {
            String phone = (String) body.get("phone");
            if (phone != null && !phone.isEmpty()) {
                if (!Pattern.matches("^1[3-9]\\d{9}$", phone)) {
                    return Result.error(400, "手机号格式不正确");
                }
                user.setPhone(phone);
            }
        }
        
        // 更新好友添加权限
        if (body.containsKey("allowFriendAdd")) {
            user.setAllowFriendAdd(Boolean.valueOf(body.get("allowFriendAdd").toString()));
        }
        
        userMapper.updateById(user);
        user.setPassword(null); // 不返回密码
        logger.info("用户更新资料成功 - 用户ID: {}", userId);
        return Result.success(user);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    @RateLimit(key = "user:password", time = 60, count = 5, limitType = RateLimit.LimitType.USER)
    public Result<String> updatePassword(@RequestBody Map<String, String> body) {
        Long userId = SecurityUtils.getCurrentUserId();
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");

        // 参数验证
        if (oldPassword == null || oldPassword.isEmpty()) {
            return Result.error(400, "请输入旧密码");
        }
        if (newPassword == null || newPassword.isEmpty()) {
            return Result.error(400, "请输入新密码");
        }
        if (newPassword.length() < 6) {
            return Result.error(400, "新密码长度不能少于6位");
        }
        if (oldPassword.equals(newPassword)) {
            return Result.error(400, "新密码不能与旧密码相同");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            logger.warn("用户修改密码失败：旧密码错误 - 用户ID: {}", userId);
            return Result.error(400, "旧密码不正确");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        logger.info("用户修改密码成功 - 用户ID: {}", userId);

        return Result.success("密码修改成功");
    }

    /**
     * 获取登录日志
     */
    @GetMapping("/login-logs")
    public Result<List<SysLog>> getLoginLogs() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(sysLogMapper.selectList(new LambdaQueryWrapper<SysLog>()
                .eq(SysLog::getUserId, userId)
                .eq(SysLog::getLogType, "LOGIN")
                .orderByDesc(SysLog::getCreateTime)
                .last("LIMIT 50"))); // 限制返回最近50条
    }

    /**
     * 获取操作日志
     */
    @GetMapping("/operation-logs")
    public Result<List<SysLog>> getOperationLogs(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String module) {
        
        Long userId = SecurityUtils.getCurrentUserId();
        
        LambdaQueryWrapper<SysLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysLog::getUserId, userId)
                .eq(SysLog::getLogType, "OPERATION");
        
        if (startDate != null && !startDate.isEmpty()) {
            queryWrapper.ge(SysLog::getCreateTime, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            queryWrapper.le(SysLog::getCreateTime, endDate + " 23:59:59");
        }
        if (module != null && !module.isEmpty()) {
            queryWrapper.eq(SysLog::getModule, module);
        }
        
        queryWrapper.orderByDesc(SysLog::getCreateTime)
                .last("LIMIT 100"); // 限制返回最近100条
        
        return Result.success(sysLogMapper.selectList(queryWrapper));
    }
}
