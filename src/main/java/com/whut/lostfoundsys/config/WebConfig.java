package com.whut.lostfoundsys.config;

import com.whut.lostfoundsys.security.JwtAuthInterceptor;
import com.whut.lostfoundsys.security.RoleGuardInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Web MVC 配置
 * - 注册认证拦截器和角色拦截器
 * - 配置CORS跨域
 * - 配置静态资源映射
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final JwtAuthInterceptor jwtAuthInterceptor;
    private final RoleGuardInterceptor roleGuardInterceptor;

    public WebConfig(JwtAuthInterceptor jwtAuthInterceptor,
                     RoleGuardInterceptor roleGuardInterceptor) {
        this.jwtAuthInterceptor = jwtAuthInterceptor;
        this.roleGuardInterceptor = roleGuardInterceptor;
    }

    /**
     * 注册拦截器链
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // JWT认证拦截器 —— 拦截所有请求，排除登录/注册
        // GET 公开接口在拦截器内部按方法放行
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/categories",
                        "/api/error/**"
                );

        // 管理员角色拦截器 —— 仅拦截管理端接口
        registry.addInterceptor(roleGuardInterceptor)
                .addPathPatterns("/api/admin/**");
    }

    /**
     * 静态资源映射（上传文件访问）
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:/Users/ahminos/IdeaProjects/Lost-Found-sys/uploads/");
    }

    /**
     * CORS 跨域配置（仅开发环境使用，生产环境由Nginx处理）
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return new CorsFilter(source);
    }
}
