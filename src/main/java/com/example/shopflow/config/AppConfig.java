package com.example.shopflow.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public FilterRegistrationBean<RequestAuditFilter> requestAuditFilter() {
        FilterRegistrationBean<RequestAuditFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RequestAuditFilter());
        registration.addUrlPatterns("/api/*");
        registration.setOrder(1);
        return registration;
    }
}
