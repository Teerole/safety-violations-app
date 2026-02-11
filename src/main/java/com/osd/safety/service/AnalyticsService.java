package com.osd.safety.service;

import com.osd.safety.dto.analytics.DashboardStatsDto;
import com.osd.safety.entity.enums.RequestStatus;
import com.osd.safety.entity.enums.SosStatus;
import com.osd.safety.entity.enums.TimerStatus;
import com.osd.safety.entity.enums.ViolationStatus;
import com.osd.safety.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
        long resolvedViolations = violationRepository.countByStatus(ViolationStatus.RESOLVED) +
                violationRepository.countByStatus(ViolationStatus.CLOSED);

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
                .resolvedViolations(resolvedViolations)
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
        stats.put("byCategory", mapGroupedResults(violationRepository.countByCategoryGrouped()));

        // Группировка нарушений по датам
        Map<String, Long> byDate = new java.util.LinkedHashMap<>();
        for (Object[] row : violationRepository.countByDateGrouped(startDate, endDate)) {
            String dateStr = row[0].toString();
            byDate.put(dateStr, (Long) row[1]);
        }
        stats.put("byDate", byDate);
        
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

    public Map<String, Object> getSosByHour() {
        Map<String, Object> result = new HashMap<>();
        
        // Initialize all 24 hours with 0
        long[] hourCounts = new long[24];
        List<Object[]> data = sosRepository.countByHourOfDay();
        for (Object[] row : data) {
            int hour = ((Number) row[0]).intValue();
            long count = ((Number) row[1]).longValue();
            hourCounts[hour] = count;
        }
        
        String[] labels = new String[24];
        Long[] counts = new Long[24];
        for (int i = 0; i < 24; i++) {
            labels[i] = String.format("%02d:00", i);
            counts[i] = hourCounts[i];
        }
        
        result.put("labels", labels);
        result.put("data", counts);
        return result;
    }

    /**
     * Экспорт отчета в Excel или CSV формате
     */
    public byte[] exportReport(String format) {
        DashboardStatsDto stats = getDashboardStats();
        
        if ("csv".equalsIgnoreCase(format)) {
            return exportToCsv(stats);
        } else {
            return exportToExcel(stats);
        }
    }

    private byte[] exportToExcel(DashboardStatsDto stats) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            // Стили
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            // Лист "Общая статистика"
            Sheet summarySheet = workbook.createSheet("Общая статистика");
            createSummarySheet(summarySheet, stats, headerStyle);
            
            // Лист "Нарушения по статусам"
            Sheet violationsSheet = workbook.createSheet("Нарушения");
            createViolationsSheet(violationsSheet, stats, headerStyle);
            
            // Лист "Заявки по статусам"
            Sheet requestsSheet = workbook.createSheet("Заявки");
            createRequestsSheet(requestsSheet, stats, headerStyle);
            
            // Автоподбор ширины колонок
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                for (int j = 0; j < 5; j++) {
                    sheet.autoSizeColumn(j);
                }
            }
            
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            log.error("Ошибка при создании Excel отчета", e);
            throw new RuntimeException("Ошибка при создании отчета", e);
        }
    }

    private void createSummarySheet(Sheet sheet, DashboardStatsDto stats, CellStyle headerStyle) {
        String[] headers = {"Показатель", "Значение"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        Object[][] data = {
            {"Всего пользователей", stats.getTotalUsers()},
            {"Активных пользователей", stats.getActiveUsers()},
            {"Всего нарушений", stats.getTotalViolations()},
            {"Активных нарушений", stats.getActiveViolations()},
            {"Всего заявок", stats.getTotalRequests()},
            {"Ожидающих заявок", stats.getPendingRequests()},
            {"Активных SOS сигналов", stats.getActiveSosAlerts()},
            {"Всего SOS сигналов", stats.getTotalSosAlerts()},
            {"Просроченных таймеров", stats.getOverdueTimers()},
            {"Пользователей с отслеживанием", stats.getActiveTrackedUsers()},
            {"Дата отчета", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))}
        };
        
        for (int i = 0; i < data.length; i++) {
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(data[i][0].toString());
            if (data[i][1] instanceof Number) {
                row.createCell(1).setCellValue(((Number) data[i][1]).doubleValue());
            } else {
                row.createCell(1).setCellValue(data[i][1].toString());
            }
        }
    }

    private void createViolationsSheet(Sheet sheet, DashboardStatsDto stats, CellStyle headerStyle) {
        // По статусам
        Row headerRow = sheet.createRow(0);
        Cell h1 = headerRow.createCell(0);
        h1.setCellValue("По статусам");
        h1.setCellStyle(headerStyle);
        
        Row statusHeader = sheet.createRow(1);
        statusHeader.createCell(0).setCellValue("Статус");
        statusHeader.createCell(1).setCellValue("Количество");
        
        int rowNum = 2;
        if (stats.getViolationsByStatus() != null) {
            for (Map.Entry<String, Long> entry : stats.getViolationsByStatus().entrySet()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(getViolationStatusLabel(entry.getKey()));
                row.createCell(1).setCellValue(entry.getValue());
            }
        }
        
        // По серьезности
        rowNum++;
        Row severityHeaderRow = sheet.createRow(rowNum++);
        Cell h2 = severityHeaderRow.createCell(0);
        h2.setCellValue("По серьезности");
        h2.setCellStyle(headerStyle);
        
        Row severityHeader = sheet.createRow(rowNum++);
        severityHeader.createCell(0).setCellValue("Серьезность");
        severityHeader.createCell(1).setCellValue("Количество");
        
        if (stats.getViolationsBySeverity() != null) {
            for (Map.Entry<String, Long> entry : stats.getViolationsBySeverity().entrySet()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(getSeverityLabel(entry.getKey()));
                row.createCell(1).setCellValue(entry.getValue());
            }
        }
    }

    private void createRequestsSheet(Sheet sheet, DashboardStatsDto stats, CellStyle headerStyle) {
        Row headerRow = sheet.createRow(0);
        Cell h1 = headerRow.createCell(0);
        h1.setCellValue("По статусам");
        h1.setCellStyle(headerStyle);
        
        Row statusHeader = sheet.createRow(1);
        statusHeader.createCell(0).setCellValue("Статус");
        statusHeader.createCell(1).setCellValue("Количество");
        
        int rowNum = 2;
        if (stats.getRequestsByStatus() != null) {
            for (Map.Entry<String, Long> entry : stats.getRequestsByStatus().entrySet()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(getRequestStatusLabel(entry.getKey()));
                row.createCell(1).setCellValue(entry.getValue());
            }
        }
    }

    private byte[] exportToCsv(DashboardStatsDto stats) {
        StringBuilder csv = new StringBuilder();
        csv.append("Показатель;Значение\n");
        csv.append("Всего пользователей;").append(stats.getTotalUsers()).append("\n");
        csv.append("Активных пользователей;").append(stats.getActiveUsers()).append("\n");
        csv.append("Всего нарушений;").append(stats.getTotalViolations()).append("\n");
        csv.append("Активных нарушений;").append(stats.getActiveViolations()).append("\n");
        csv.append("Всего заявок;").append(stats.getTotalRequests()).append("\n");
        csv.append("Ожидающих заявок;").append(stats.getPendingRequests()).append("\n");
        csv.append("Активных SOS сигналов;").append(stats.getActiveSosAlerts()).append("\n");
        csv.append("Всего SOS сигналов;").append(stats.getTotalSosAlerts()).append("\n");
        csv.append("Просроченных таймеров;").append(stats.getOverdueTimers()).append("\n");
        csv.append("Дата отчета;").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))).append("\n");
        
        csv.append("\nНарушения по статусам\n");
        csv.append("Статус;Количество\n");
        if (stats.getViolationsByStatus() != null) {
            for (Map.Entry<String, Long> entry : stats.getViolationsByStatus().entrySet()) {
                csv.append(getViolationStatusLabel(entry.getKey())).append(";").append(entry.getValue()).append("\n");
            }
        }
        
        csv.append("\nЗаявки по статусам\n");
        csv.append("Статус;Количество\n");
        if (stats.getRequestsByStatus() != null) {
            for (Map.Entry<String, Long> entry : stats.getRequestsByStatus().entrySet()) {
                csv.append(getRequestStatusLabel(entry.getKey())).append(";").append(entry.getValue()).append("\n");
            }
        }
        
        return csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private String getViolationStatusLabel(String status) {
        return switch (status) {
            case "REPORTED" -> "Сообщено";
            case "UNDER_REVIEW" -> "На рассмотрении";
            case "IN_PROGRESS" -> "В работе";
            case "RESOLVED" -> "Решено";
            case "CLOSED" -> "Закрыто";
            default -> status;
        };
    }

    private String getSeverityLabel(String severity) {
        return switch (severity) {
            case "LOW" -> "Низкая";
            case "MEDIUM" -> "Средняя";
            case "HIGH" -> "Высокая";
            case "CRITICAL" -> "Критическая";
            default -> severity;
        };
    }

    private String getRequestStatusLabel(String status) {
        return switch (status) {
            case "PENDING" -> "Ожидает";
            case "IN_PROGRESS" -> "В работе";
            case "COMPLETED" -> "Выполнено";
            case "CANCELLED" -> "Отменено";
            default -> status;
        };
    }
}
