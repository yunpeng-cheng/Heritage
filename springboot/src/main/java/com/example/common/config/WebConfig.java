package com.example.common.config;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

        @Resource
        private JWTInterceptor jwtInterceptor;

        @Override
        public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(jwtInterceptor).addPathPatterns("/**")
                                .excludePathPatterns("/")
                                .excludePathPatterns("/login", "/register", "/sendCode", "/files/**", "/forgotPassword")
                                .excludePathPatterns("/api/alipay/notify", "/api/alipay/return")
                                .excludePathPatterns("/api/logistics/selectByOrderId", "/api/logistics/trackByOrderId")
                                // 轮播图相关接口
                                .excludePathPatterns("/carousel/selectAll", "/carousel/selectById/**")
                                // 非遗信息相关接口
                                .excludePathPatterns("/heritage/selectAll", "/heritage/selectById/**",
                                                "/heritage/selectByName/**",
                                                "/heritage/selectPage")
                                // 活动相关接口
                                .excludePathPatterns("/activity/selectAll", "/activity/selectById/**",
                                                "/activity/selectByName/**",
                                                "/activity/selectPage")
                                // 视频相关接口
                                .excludePathPatterns("/video/selectAll", "/video/selectById/**", "/video/selectPage")
                                // 公告相关接口
                                .excludePathPatterns("/notice/selectAll", "/notice/selectById/**", "/notice/selectPage")
                                // 商品相关接口
                                .excludePathPatterns("/goods/selectAll", "/goods/selectById/**", "/goods/selectPage",
                                                "/goods/selectPageForUser")
                                // 分类相关接口
                                .excludePathPatterns("/category/selectAll", "/category/selectById/**",
                                                "/category/selectPage")
                                // 评论相关接口
                                .excludePathPatterns("/comment/selectAll", "/comment/selectById/**",
                                                "/comment/selectPage")
                                // 活动评价相关接口
                                .excludePathPatterns("/api/comment/selectByActivityId", "/api/comment/selectByUserId",
                                                "/api/comment/selectByActivityIdAndUserId");
        }

}
