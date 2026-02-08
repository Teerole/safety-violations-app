package com.osd.safety.controller;

import com.osd.safety.dto.analytics.DashboardStatsDto;
import com.osd.safety.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Контроллер аналитики
 */
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Аналитика", description = "API для получения аналитики и статистики")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @Operation(summary = "Получить статистику для дашборда")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {
        DashboardStatsDto stats = analyticsService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/violations")
    @Operation(summary = "Получить статистику по нарушениям")
    public ResponseEntity<Map<String, Object>> getViolationsStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        Map<String, Object> stats = analyticsService.getViolationsStats(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/requests")
    @Operation(summary = "Получить статистику по заявкам")
    public ResponseEntity<Map<String, Object>> getRequestsStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        Map<String, Object> stats = analyticsService.getRequestsStats(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/safety")
    @Operation(summary = "Получить статистику по безопасности (SHEQSY)")
    public ResponseEntity<Map<String, Object>> getSafetyStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        Map<String, Object> stats = analyticsService.getSafetyStats(startDate, endDate);
        return ResponseEntity.ok(stats);
    }
}
