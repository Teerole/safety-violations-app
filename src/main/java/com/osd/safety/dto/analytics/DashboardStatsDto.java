package com.osd.safety.dto.analytics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO статистики дашборда
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    // Общая статистика
    private long totalUsers;
    private long activeUsers;
    private long totalViolations;
    private long activeViolations;
    private long resolvedViolations;
    private long totalRequests;
    private long pendingRequests;
    
    // SHEQSY статистика
    private long activeSosAlerts;
    private long totalSosAlerts;
    private long overdueTimers;
    private long activeTrackedUsers;
    
    // Средние значения
    private Double averageResponseTimeSeconds;
    private Double averageSpecialistRating;
    
    // Группировка
    private Map<String, Long> violationsByStatus;
    private Map<String, Long> violationsBySeverity;
    private Map<String, Long> violationsByCategory;
    private Map<String, Long> requestsByStatus;
}
