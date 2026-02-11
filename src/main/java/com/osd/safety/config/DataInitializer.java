package com.osd.safety.config;

import com.osd.safety.entity.Role;
import com.osd.safety.entity.User;
import com.osd.safety.repository.RoleRepository;
import com.osd.safety.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Инициализация начальных данных при запуске приложения
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        createAdminUserIfNotExists();
    }

    private void createAdminUserIfNotExists() {
        String adminEmail = "admin@safety.local";
        
        if (userRepository.existsByEmail(adminEmail)) {
            log.info("Администратор уже существует: {}", adminEmail);
            return;
        }

        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("Роль ROLE_ADMIN не найдена"));

        User admin = User.builder()
                .email(adminEmail)
                .passwordHash(passwordEncoder.encode("Admin123!"))
                .fullName("Администратор системы")
                .isActive(true)
                .build();
        
        admin.getRoles().add(adminRole);
        userRepository.save(admin);

        log.info("===========================================");
        log.info("Создан администратор:");
        log.info("  Email: {}", adminEmail);
        log.info("  Пароль: Admin123!");
        log.info("===========================================");
    }
}
