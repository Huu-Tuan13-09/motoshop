package com.motoshop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Cau hinh Spring Security: ma hoa BCrypt, CSRF va phan quyen 4 vai tro
 * (Guest, Customer, Staff, Admin).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Tai nguyen tinh va cac trang cong khai cho Guest
                .requestMatchers(
                        "/", "/vehicles/**", "/compare/**", "/quote",
                        "/login", "/register", "/403", "/error",
                        "/css/**", "/js/**", "/img/**", "/image/**", "/webjars/**",
                        "/h2-console/**"
                ).permitAll()
                // Khu vuc khach hang da dang nhap
                .requestMatchers("/cart/**", "/checkout/**", "/orders/**", "/test-drive/**")
                    .hasAnyRole("CUSTOMER", "STAFF", "ADMIN")
                // Khu vuc Staff va Admin cung truy cap duoc
                .requestMatchers("/admin", "/admin/orders/**", "/admin/test-drives/**")
                    .hasAnyRole("STAFF", "ADMIN")
                // Khu vuc chi danh cho Admin
                .requestMatchers("/admin/**")
                    .hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/403")
            )
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/h2-console/**")
            )
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            );

        return http.build();
    }
}
