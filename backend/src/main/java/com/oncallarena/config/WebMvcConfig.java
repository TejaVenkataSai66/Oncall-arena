package com.oncallarena.config;

import com.oncallarena.interceptor.AttemptTimeoutInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final AttemptTimeoutInterceptor attemptTimeoutInterceptor;

    public WebMvcConfig(AttemptTimeoutInterceptor attemptTimeoutInterceptor) {
        this.attemptTimeoutInterceptor = attemptTimeoutInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(attemptTimeoutInterceptor)
                .addPathPatterns("/api/attempts/**");
    }
}