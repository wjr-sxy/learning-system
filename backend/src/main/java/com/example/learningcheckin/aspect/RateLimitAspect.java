package com.example.learningcheckin.aspect;

import com.example.learningcheckin.annotation.RateLimit;
import com.example.learningcheckin.utils.SecurityUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 接口限流切面
 */
@Aspect
@Component
public class RateLimitAspect {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitAspect.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Around("@annotation(com.example.learningcheckin.annotation.RateLimit)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);

        if (rateLimit != null) {
            String key = getCombinedKey(rateLimit);
            
            // 获取当前请求次数
            Integer count = (Integer) redisTemplate.opsForValue().get(key);
            
            if (count == null) {
                // 第一次请求，设置计数为1
                redisTemplate.opsForValue().set(key, 1, rateLimit.time(), TimeUnit.SECONDS);
            } else if (count < rateLimit.count()) {
                // 未超过限制，计数加1
                redisTemplate.opsForValue().increment(key);
            } else {
                // 超过限制
                logger.warn("接口限流触发: key={}, limit={}", key, rateLimit.count());
                throw new RuntimeException("请求过于频繁，请稍后再试");
            }
        }

        return joinPoint.proceed();
    }

    /**
     * 生成限流key
     */
    private String getCombinedKey(RateLimit rateLimit) {
        StringBuilder key = new StringBuilder(rateLimit.key());
        
        if (rateLimit.limitType() == RateLimit.LimitType.IP) {
            key.append(":").append(getIpAddress());
        } else if (rateLimit.limitType() == RateLimit.LimitType.USER) {
            try {
                Long userId = SecurityUtils.getCurrentUserId();
                key.append(":").append(userId);
            } catch (Exception e) {
                // 未登录用户使用IP限流
                key.append(":").append(getIpAddress());
            }
        }
        
        return key.toString();
    }

    /**
     * 获取客户端IP地址
     */
    private String getIpAddress() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return "unknown";
        }
        
        HttpServletRequest request = attributes.getRequest();
        String ip = request.getHeader("X-Forwarded-For");
        
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // 多个代理的情况，第一个IP为真实IP
        if (ip != null && ip.indexOf(",") > 0) {
            ip = ip.split(",")[0];
        }
        
        return ip;
    }
}
