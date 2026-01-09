package com.sdyle.tikrise.aop;

import com.jd.platform.hotkey.client.callback.JdHotKeyStore;
import com.sdyle.tikrise.annotation.HotKeyCache;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
public class HotKeyCacheAspect {

    /**
     * SpEL 表达式解析器
     */
    private final ExpressionParser parser = new SpelExpressionParser();
    private final DefaultParameterNameDiscoverer nameDiscoverer = new DefaultParameterNameDiscoverer();

    @Around("@annotation(hotKeyCache)")
    public Object around(ProceedingJoinPoint joinPoint, HotKeyCache hotKeyCache) throws Throwable {
        // 1. 解析 SpEL 表达式，获取动态 Key
        String key = generateKeyBySpEL(hotKeyCache.key(), joinPoint);

        // 2. 判断是否是热 Key，并尝试从本地缓存获取
        if (JdHotKeyStore.isHotKey(key)) {
            Object cachedValue = JdHotKeyStore.get(key);
            if (cachedValue != null) {
                // 命中本地缓存，直接返回，不再执行目标方法
                return cachedValue;
            }
        }

        // 3. 本地缓存未命中，执行目标方法 (查询 Redis 或 DB)
        Object result = joinPoint.proceed();

        // 4. 获取结果后，进行智能回写 (smartSet)
        // smartSet 的作用：
        // 1. 如果是热 Key，将 result 写入本地缓存
        // 2. 如果不是热 Key，将 key 发送给 worker 进行热度计算
        if (result != null) {
            JdHotKeyStore.smartSet(key, result);
        }

        return result;
    }

    /**
     * 解析 SpEL 表达式
     *
     * @param spELString 注解中传入的 key 表达式
     * @param joinPoint  切入点
     * @return 解析后的真实 Key
     */
    private String generateKeyBySpEL(String spELString, ProceedingJoinPoint joinPoint) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        Object[] args = joinPoint.getArgs();
        
        // 获取方法参数名
        String[] paramNames = nameDiscoverer.getParameterNames(method);
        
        // 构建 SpEL 上下文
        EvaluationContext context = new StandardEvaluationContext();
        if (paramNames != null) {
            for (int i = 0; i < paramNames.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }
        }

        // 解析
        Expression expression = parser.parseExpression(spELString);
        return expression.getValue(context, String.class);
    }
}
