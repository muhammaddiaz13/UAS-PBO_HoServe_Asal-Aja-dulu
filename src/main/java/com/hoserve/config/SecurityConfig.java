package com.hoserve.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * SecurityConfig - Konfigurasi Spring Security
 * Mengimplementasikan Basic Authentication untuk keamanan API endpoint
 * Menerapkan prinsip Encapsulation dengan pemisahan konfigurasi keamanan
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Configure HTTP Security
     * - Require authentication untuk semua endpoint /api/**
     * - Disable CSRF karena API stateless
     * - Enable Basic Auth dan CORS
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CORS configuration
                .cors()
                .and()
                // CSRF disable (stateless API)
                .csrf().disable()
                // Authorization rules
                .authorizeRequests()
                    // Public endpoints (tidak perlu auth)
                    .antMatchers("/h2-console/**").permitAll()
                    .antMatchers("/api/auth/**").permitAll()
                    // Protected endpoints (require ROLE_USER atau ROLE_ADMIN)
                    .antMatchers("/api/patients/**").authenticated()
                    .anyRequest().authenticated()
                .and()
                // Basic Authentication
                .httpBasic()
                .and()
                // Headers configuration untuk H2 Console
                .headers().frameOptions().disable();

        return http.build();
    }

    /**
     * In-Memory User Details Service
     * Untuk demo purpose, user disimpan di memory
     * Di production, gunakan database untuk user management
     */
    @Bean
    public UserDetailsService userDetailsService() {
        // Admin user
        UserDetails adminUser = User.builder()
                .username("admin")
                .password(passwordEncoder().encode("admin123"))
                .roles("ADMIN", "USER")
                .build();

        // Regular user
        UserDetails regularUser = User.builder()
                .username("user")
                .password(passwordEncoder().encode("user123"))
                .roles("USER")
                .build();

        // Receptionist user
        UserDetails receptionistUser = User.builder()
                .username("receptionist")
                .password(passwordEncoder().encode("receptionist123"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(adminUser, regularUser, receptionistUser);
    }

    /**
     * Password Encoder Bean
     * Menggunakan BCrypt untuk hashing password secara aman
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
