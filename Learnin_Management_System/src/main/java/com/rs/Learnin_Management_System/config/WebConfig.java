package com.rs.Learnin_Management_System.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:uploads/images/");

        registry.addResourceHandler("/videos/**")
                .addResourceLocations("file:uploads/videos/");

        // This is the key mapping for direct video access
        registry.addResourceHandler("/module/**")
                .addResourceLocations("file:uploads/modules/")
                .setCachePeriod(3600); 
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Allow CORS for static resources (no authentication needed)
        registry.addMapping("/images/**")
                .allowedOrigins("http://localhost:3000", "http://localhost:3001")
                .allowedMethods("GET")
                .allowCredentials(false)
                .maxAge(3600);

        registry.addMapping("/videos/**")
                .allowedOrigins("http://localhost:3000", "http://localhost:3001")
                .allowedMethods("GET")
                .allowCredentials(false)
                .maxAge(3600);

        // Allow CORS for module files (videos) with token-based authentication
        registry.addMapping("/module/**")
                .allowedOrigins("http://localhost:3000", "http://localhost:3001")
                .allowedMethods("GET", "HEAD", "OPTIONS")
                .allowCredentials(false) // Allow credentials for token-based auth
                .maxAge(3600);

       
        // General API endpoints
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000", "http://localhost:3001")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}