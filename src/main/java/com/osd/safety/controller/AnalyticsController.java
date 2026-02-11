package com.osd.safety.controller;

import com.osd.safety.dto.analytics.DashboardStatsDto;
import com.osd.safety.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Контроллер аналитики
 */
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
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

    @GetMapping("/sos-by-hour")
    @Operation(summary = "Получить распределение SOS по часам")
    public ResponseEntity<Map<String, Object>> getSosByHour() {
        Map<String, Object> stats = analyticsService.getSosByHour();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/export")
    @Operation(summary = "Экспорт отчета в Excel или CSV")
    public ResponseEntity<byte[]> exportReport(
            @RequestParam(defaultValue = "excel") String format) {
        byte[] data = analyticsService.exportReport(format);
        
        String filename = "analytics_report_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String contentType;
        String extension;
        
        if ("csv".equalsIgnoreCase(format)) {
            contentType = "text/csv";
            extension = ".csv";
        } else {
            contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            extension = ".xlsx";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentDispositionFormData("attachment", filename + extension);
        headers.setContentLength(data.length);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }
}
