package com.osd.safety.service;

import com.osd.safety.dto.analytics.DashboardStatsDto;
import com.osd.safety.entity.enums.RequestStatus;
import com.osd.safety.entity.enums.SosStatus;
import com.osd.safety.entity.enums.TimerStatus;
import com.osd.safety.entity.enums.ViolationStatus;
import com.osd.safety.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Сервис аналитики и статистики
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final UserRepository userRepository;
    private final ViolationRepository violationRepository;
    private final ServiceRequestRepository requestRepository;
    private final SosAlertRepository sosRepository;
    private final TaskTimerRepository timerRepository;
    private final ReviewRepository reviewRepository;

    public DashboardStatsDto getDashboardStats() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthAgo = now.minusMonths(1);

        // Пользователи
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.findByIsActiveTrue(null).getTotalElements();

        // Нарушения
        long totalViolations = violationRepository.count();
        long activeViolations = violationRepository.countByStatus(ViolationStatus.REPORTED) +
                violationRepository.countByStatus(ViolationStatus.UNDER_REVIEW) +
                violationRepository.countByStatus(ViolationStatus.IN_PROGRESS);

        // Заявки
        long totalRequests = requestRepository.count();
        long pendingRequests = requestRepository.countByStatus(RequestStatus.PENDING);

        // SHEQSY
        long activeSosAlerts = sosRepository.countByStatus(SosStatus.ACTIVE) +
                sosRepository.countByStatus(SosStatus.IN_PROGRESS);
        long totalSosAlerts = sosRepository.count();
        long overdueTimers = timerRepository.countByStatus(TimerStatus.OVERDUE);
        long activeTrackedUsers = userRepository.findUsersWithTrackingEnabled().size();

        // Среднее время реагирования на SOS
        Double avgResponseTime = sosRepository.getAverageResponseTimeInSeconds(monthAgo, now);

        // Группировки
        Map<String, Long> violationsByStatus = new HashMap<>();
        for (Object[] row : violationRepository.countByStatusGrouped()) {
            violationsByStatus.put(row[0].toString(), (Long) row[1]);
        }

        Map<String, Long> violationsBySeverity = new HashMap<>();
        for (Object[] row : violationRepository.countBySeverityGrouped()) {
            violationsBySeverity.put(row[0].toString(), (Long) row[1]);
        }

        Map<String, Long> violationsByCategory = new HashMap<>();
        for (Object[] row : violationRepository.countByCategoryGrouped()) {
            violationsByCategory.put((String) row[0], (Long) row[1]);
        }

        Map<String, Long> requestsByStatus = new HashMap<>();
        for (Object[] row : requestRepository.countByStatusGrouped()) {
            requestsByStatus.put(row[0].toString(), (Long) row[1]);
        }

        return DashboardStatsDto.builder()
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .totalViolations(totalViolations)
                .activeViolations(activeViolations)
                .totalRequests(totalRequests)
                .pendingRequests(pendingRequests)
                .activeSosAlerts(activeSosAlerts)
                .totalSosAlerts(totalSosAlerts)
                .overdueTimers(overdueTimers)
                .activeTrackedUsers(activeTrackedUsers)
                .averageResponseTimeSeconds(avgResponseTime)
                .violationsByStatus(violationsByStatus)
                .violationsBySeverity(violationsBySeverity)
                .violationsByCategory(violationsByCategory)
                .requestsByStatus(requestsByStatus)
                .build();
    }

    public Map<String, Object> getViolationsStats(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("total", violationRepository.countByDateRange(startDate, endDate));
        stats.put("byStatus", mapGroupedResults(violationRepository.countByStatusGrouped()));
        stats.put("bySeverity", mapGroupedResults(violationRepository.countBySeverityGrouped()));
        stats.put("byCategory", violationRepository.countByCategoryGrouped());
        
        return stats;
    }

    public Map<String, Object> getRequestsStats(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("total", requestRepository.countByDateRange(startDate, endDate));
        stats.put("byStatus", mapGroupedResults(requestRepository.countByStatusGrouped()));
        
        return stats;
    }

    public Map<String, Object> getSafetyStats(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalSosAlerts", sosRepository.countByDateRange(startDate, endDate));
        stats.put("avgResponseTimeSeconds", sosRepository.getAverageResponseTimeInSeconds(startDate, endDate));
        stats.put("overdueTimers", timerRepository.countOverdueByDateRange(startDate, endDate));
        
        return stats;
    }

    private Map<String, Long> mapGroupedResults(List<Object[]> results) {
        Map<String, Long> map = new HashMap<>();
        for (Object[] row : results) {
            map.put(row[0].toString(), (Long) row[1]);
        }
        return map;
    }
}
