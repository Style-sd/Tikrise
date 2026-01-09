package com.sdyle.tikrise.config;

import com.sdyle.tikrise.interceptor.CrawlerDetectInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * Web MVC 配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Resource
    private CrawlerDetectInterceptor crawlerDetectInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(crawlerDetectInterceptor)
                // 拦截所有题目相关的查询接口
                .addPathPatterns(
                        "/api/question/get/vo"    // 题目详情
//                        "/api/question_bank/get/vo" // 题库详情
                );
    }
}
