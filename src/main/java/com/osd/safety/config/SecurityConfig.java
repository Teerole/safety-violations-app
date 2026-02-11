package com.osd.safety.config;

import com.osd.safety.security.CustomUserDetailsService;
import com.osd.safety.security.JwtAuthenticationEntryPoint;
import com.osd.safety.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Конфигурация Spring Security
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtAuthenticationEntryPoint unauthorizedHandler;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CorsConfigurationSource corsConfigurationSource;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Отключаем CSRF для REST API
                .csrf(AbstractHttpConfigurer::disable)
                
                // Настраиваем CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                
                // Настраиваем обработку ошибок аутентификации
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(unauthorizedHandler))
                
                // Используем stateless сессии (для JWT)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
                // Настраиваем правила авторизации
                .authorizeHttpRequests(auth -> auth
                        // Публичные эндпоинты
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/news").permitAll()
                        .requestMatchers("/api/faq").permitAll()
                        .requestMatchers("/api/reference").permitAll()
                        .requestMatchers("/api/services").permitAll()
                        
                        // Swagger UI
                        .requestMatchers("/swagger-ui/**", "/api-docs/**", "/swagger-ui.html").permitAll()
                        
                        // WebSocket
                        .requestMatchers("/ws/**").permitAll()
                        
                        // Статические ресурсы
                        .requestMatchers("/", "/index.html", "/css/**", "/js/**", "/images/**").permitAll()
                        
                        // Thymeleaf страницы (HTML страницы публичны, данные защищены через API)
                        .requestMatchers("/login", "/register", "/register/**", "/error").permitAll()
                        .requestMatchers("/dashboard", "/services", "/violations", "/violations/**",
                                         "/requests", "/messages", "/safety", "/safety/**",
                                         "/profile", "/news/**", "/checklists", "/reference").permitAll()
                        .requestMatchers("/uploads/**").permitAll()
                        .requestMatchers("/admin/**").permitAll()
                        .requestMatchers("/specialist/**").permitAll()
                        
                        // Админские эндпоинты
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/news/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/news/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/news/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/services/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/services/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/services/**").hasRole("ADMIN")
                        
                        // Эндпоинты для специалистов
                        .requestMatchers("/api/requests/incoming/**").hasAnyRole("SPECIALIST", "ADMIN")
                        .requestMatchers("/api/location/users").hasAnyRole("SPECIALIST", "ADMIN")
                        .requestMatchers("/api/sos/active").hasAnyRole("SPECIALIST", "ADMIN")
                        .requestMatchers("/api/timers/monitored").hasAnyRole("SPECIALIST", "ADMIN")
                        
                        // Все остальные требуют аутентификации
                        .anyRequest().authenticated()
                );

        // Добавляем JWT фильтр
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
