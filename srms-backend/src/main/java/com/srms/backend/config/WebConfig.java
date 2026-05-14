package com.srms.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // السماح لجميع المسارات في الـ API
        registry.addMapping("/**")
                // السماح للبورت بتاع الويب (IntelliJ Live Server)
                .allowedOrigins("http://localhost:63342")
                // السماح بجميع أنواع الطلبات
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // السماح بجميع الـ Headers
                .allowedHeaders("*")
                .allowCredentials(false);
    }
}