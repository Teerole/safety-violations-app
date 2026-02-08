package com.osd.safety;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Главный класс приложения "Охрана труда"
 * Веб-приложение для фиксации и анализа нарушений производственной безопасности
 */
@SpringBootApplication
@EnableScheduling
public class SafetyApplication {

    public static void main(String[] args) {
        SpringApplication.run(SafetyApplication.class, args);
    }
}
