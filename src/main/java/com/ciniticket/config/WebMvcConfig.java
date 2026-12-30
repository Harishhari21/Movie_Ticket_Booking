package com.ciniticket.config;

import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.interceptor.RoleInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Autowired
    private RoleInterceptor roleInterceptor;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1. Auth Interceptor applies to protected sections
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/admin/**", "/vendor/**", "/user/**", "/booking/checkout/**", "/payment/**")
                .excludePathPatterns("/vendor/register", "/css/**", "/js/**", "/images/**", "/uploads/**", "/favicon.ico");

        // 2. Role Interceptor enforces specific roles
        registry.addInterceptor(roleInterceptor)
                .addPathPatterns("/admin/**", "/vendor/**", "/user/**")
                .excludePathPatterns("/vendor/register", "/css/**", "/js/**", "/images/**", "/uploads/**", "/favicon.ico");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**", "/css/**", "/js/**", "/images/**", "/uploads/**")
                .addResourceLocations("classpath:/static/", "classpath:/static/css/", "classpath:/static/js/", "classpath:/static/images/", "file:" + uploadDir + "/");
    }
}
