package com.myhouse.server.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    @Value("${app.cors.allowed-origins:http://localhost:3000,http://localhost:5173}")
    private String[] allowedOrigins;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Register Sa-Token Route Interceptors
        registry.addInterceptor(new SaInterceptor(handle -> {
            // Intercept all management panel operations
            SaRouter.match("/api/admin/**").check(r -> StpUtil.checkLogin());
            
            // Intercept Blog writing operations, letting GET requests pass freely
            SaRouter.match("/api/blogs/**")
                    .notMatch("/api/blogs/list", "/api/blogs/detail/*", "/api/blogs/detail/by-slug/*")
                    .check(r -> StpUtil.checkLogin());

            // Intercept Category editing operations, letting list pass freely
            SaRouter.match("/api/categories/**")
                    .notMatch("/api/categories/list")
                    .check(r -> StpUtil.checkLogin());

            // Intercept Love editing operations, letting list/detail pass freely
            SaRouter.match("/api/love/**")
                    .notMatch("/api/love/list", "/api/love/detail/*", "/api/love/bucket/list", "/api/love/capsule/list")
                    .check(r -> StpUtil.checkLogin());

            // Intercept Gallery editing operations, letting list/detail pass freely
            SaRouter.match("/api/gallery/**")
                    .notMatch("/api/gallery/list", "/api/gallery/detail/*")
                    .check(r -> StpUtil.checkLogin());

            // Intercept SysConfig operations
            SaRouter.match("/api/config/**")
                    .notMatch("/api/config/public")
                    .check(r -> StpUtil.checkLogin());
 
            // Intercept Footprint Category editing operations, letting list pass freely
            SaRouter.match("/api/footprint-category/**")
                    .notMatch("/api/footprint-category/list")
                    .check(r -> StpUtil.checkLogin());
        })).addPathPatterns("/**");
    }

    // Configure global Cross-Origin Resource Sharing (CORS)
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    // Expose local uploads and assets folder as static resource
    @Override
    public void addResourceHandlers(org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("file:assets/");
    }
}
