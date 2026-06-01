package com.hoserve;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * HoServe Application - Sistem Manajemen Klinik
 * Spring Boot REST API Backend dengan Spring Security dan H2 Database
 * Integrated dengan JavaFX Desktop Client
 */
@SpringBootApplication
public class HoServeApplication {

    public static void main(String[] args) {
        // Jika argument mengandung "api-only", jalankan mode backend only
        if (args.length > 0 && args[0].equals("api-only")) {
            SpringApplication.run(HoServeApplication.class, args);
            System.out.println("🏥 HoServe API Server started successfully!");
            System.out.println("📍 Server running at http://localhost:8080");
            System.out.println("🔐 Default credentials: user/user123 or admin/admin123");
        } else {
            // Normal mode: jalankan JavaFX desktop client
            SpringApplication.run(HoServeApplication.class, args);
            System.out.println("🏥 HoServe Application started successfully!");
        }
    }

    /**
     * Configure CORS untuk allow JavaFX Desktop Client
     * dan request dari frontend lainnya
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:8080", "http://localhost:3000", "*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}