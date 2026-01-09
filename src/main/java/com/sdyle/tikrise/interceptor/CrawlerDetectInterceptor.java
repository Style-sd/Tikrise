package com.sdyle.tikrise.interceptor;

import cn.dev33.satoken.stp.StpUtil;
import com.sdyle.tikrise.common.ErrorCode;
import com.sdyle.tikrise.exception.BusinessException;
import com.sdyle.tikrise.manager.CounterManager;
import com.sdyle.tikrise.model.entity.User;
import com.sdyle.tikrise.service.UserService;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.TimeUnit;

/**
 * 爬虫检测拦截器
 * 在请求到达 Controller 之前执行，确保即使缓存命中也能检测到爬虫行为
 */
@Component
public class CrawlerDetectInterceptor implements HandlerInterceptor {

    @Resource
    private CounterManager counterManager;

    @Resource
    private UserService userService;

    /**
     * 在 Controller 执行之前运行（也在 AOP 切面之前）
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 1. 检查用户是否登录
        if (!StpUtil.isLogin()) {
            // 未登录，放行（让 Controller 自己处理未登录的情况）
            return true;
        }

        // 2. 获取当前登录用户 ID
        long loginUserId = StpUtil.getLoginIdAsLong();

        // 3. 检查是否是管理员
        // 注意：这里不能直接调用 userService.isAdmin(request)，因为可能会触发数据库查询
        // 建议从 Sa-Token 的 Session 中获取角色信息
        Object userRole = StpUtil.getSession().get("userRole");
        if ("admin".equals(userRole)) {
            // 管理员不进行检测
            return true;
        }

        // 4. 执行爬虫检测
        crawlerDetect(loginUserId);

        // 5. 检测通过，放行
        return true;
    }

    /**
     * 检测爬虫（从原 Controller 代码中提取出来）
     */
    private void crawlerDetect(long loginUserId) {
        // 调用多少次时告警
        final int WARN_COUNT = 10;
        // 超过多少次封号
        final int BAN_COUNT = 20;
        // 拼接访问 key
        String key = String.format("user:access:%s", loginUserId);
        // 一分钟内访问次数，180 秒过期
        long count = counterManager.incrAndGetCounter(key, 1, TimeUnit.MINUTES, 180);
        
        // 是否封号
        if (count > BAN_COUNT) {
            // 踢下线
            StpUtil.kickout(loginUserId);
            // 封号
            User updateUser = new User();
            updateUser.setId(loginUserId);
            updateUser.setUserRole("ban");
            userService.updateById(updateUser);
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "访问太频繁，已被封号");
        }
        
        // 是否告警
        if (count == WARN_COUNT) {
            // 可以改为向管理员发送邮件通知
            throw new BusinessException(110, "警告：访问太频繁");
        }
    }
}
