package com.lqw.demo_2.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**") // Intercept all requests
                .excludePathPatterns(
                        "/user/login",
                        "/user/register",
                        "/product/**", // Exclude product-related endpoints
                        "/springboot2/image/**", // Exclude image requests
                        "/error"
                ); // Exclude login and register endpoints
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/springboot2/image/**")
                .addResourceLocations("file:./springboot2/image/");
    }
}
