package com.work.restaurant.config;
import com.work.restaurant.common.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@RestControllerAdvice
public class GlobalExceptionHandler implements WebMvcConfigurer {
    @ExceptionHandler(Exception.class)
    public Result<String> handle(Exception e) {
        return Result.error(e.getMessage());
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowCredentials(true)
                .allowedMethods("*");
    }
}
