package com.cmc.config.sa;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor()).addPathPatterns("/**");
    }
//    registry.addInterceptor(new SaInterceptor(handle -> {
//        // 检查当前请求是否已经登录
//        StpUtil.checkLogin();
//
//    })).addPathPatterns("/**")
//
//    // 设置白名单，不需要登录即可访问
//                .excludePathPatterns(
//                        "/users/loginByUsername",
//                                "/users/loginOrRegisterBySms",
//
//                                "/swagger-ui/**",
//                                "/v3/api-docs/**"
//    );
//}


}
