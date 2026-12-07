package com.example.demo.config;

import com.example.demo.auth.LoginMemberArgumentResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LoginMemberArgumentResolver loginMemberArgumentResolver;
    // 10주차: 허용할 프론트 주소를 설정(cors.allowed-origins)에서 읽는다 (배포 프론트는 FRONTEND_ORIGIN 환경변수)
    private final String[] allowedOrigins;

    public WebConfig(
            LoginMemberArgumentResolver loginMemberArgumentResolver,
            @Value("${cors.allowed-origins:http://localhost:3000}") String[] allowedOrigins
    ) {
        this.loginMemberArgumentResolver = loginMemberArgumentResolver;
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(loginMemberArgumentResolver);
    }
}
