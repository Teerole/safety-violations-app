package com.osd.safety.service;

import com.osd.safety.dto.violation.CreateViolationRequest;
import com.osd.safety.dto.violation.ViolationCategoryDto;
import com.osd.safety.dto.violation.ViolationDto;
import com.osd.safety.entity.User;
import com.osd.safety.entity.Violation;
import com.osd.safety.entity.ViolationCategory;
import com.osd.safety.entity.enums.ViolationSeverity;
import com.osd.safety.entity.enums.ViolationStatus;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.UserRepository;
import com.osd.safety.repository.ViolationCategoryRepository;
import com.osd.safety.repository.ViolationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для работы с нарушениями
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ViolationService {

    private final ViolationRepository violationRepository;
    private final ViolationCategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public List<ViolationCategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::mapCategoryToDto)
                .collect(Collectors.toList());
    }

    public Page<ViolationDto> getAllViolations(Pageable pageable) {
        return violationRepository.findAll(pageable).map(this::mapToDto);
    }

    public Page<ViolationDto> getActiveViolations(Pageable pageable) {
        return violationRepository.findActiveViolationsOrderBySeverity(pageable).map(this::mapToDto);
    }

    public Page<ViolationDto> getViolationsByReporter(Long reporterId, Pageable pageable) {
        return violationRepository.findByReporterIdOrderByCreatedAtDesc(reporterId, pageable)
                .map(this::mapToDto);
    }

    public Page<ViolationDto> getViolationsByStatus(ViolationStatus status, Pageable pageable) {
        return violationRepository.findByStatusOrderByCreatedAtDesc(status, pageable)
                .map(this::mapToDto);
    }

    public Page<ViolationDto> getViolationsBySeverity(ViolationSeverity severity, Pageable pageable) {
        return violationRepository.findBySeverityOrderByCreatedAtDesc(severity, pageable)
                .map(this::mapToDto);
    }

    public Page<ViolationDto> getViolationsByCategory(Long categoryId, Pageable pageable) {
        return violationRepository.findByCategoryIdOrderByCreatedAtDesc(categoryId, pageable)
                .map(this::mapToDto);
    }

    public ViolationDto getViolationById(Long id) {
        Violation violation = violationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Нарушение", "id", id));
        return mapToDto(violation);
    }

    @Transactional
    public ViolationDto createViolation(Long reporterId, CreateViolationRequest request) {
        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", reporterId));

        ViolationCategory category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Категория", "id", request.getCategoryId()));
        }

        Violation violation = Violation.builder()
                .reporter(reporter)
                .category(category)
                .title(request.getTitle())
                .description(request.getDescription())
                .severity(request.getSeverity() != null ? request.getSeverity() : ViolationSeverity.MEDIUM)
                .status(ViolationStatus.REPORTED)
                .location(request.getLocation())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .imageUrl(request.getImageUrl())
                .incidentDate(request.getIncidentDate())
                .build();

        violation = violationRepository.save(violation);
        log.info("Создано нарушение #{}: {} от {}", violation.getId(), violation.getTitle(), reporter.getEmail());
        return mapToDto(violation);
    }

    @Transactional
    public ViolationDto updateViolationStatus(Long id, ViolationStatus status) {
        Violation violation = violationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Нарушение", "id", id));

        violation.setStatus(status);
        violation = violationRepository.save(violation);

        log.info("Статус нарушения #{} изменен на {}", id, status);
        return mapToDto(violation);
    }

    @Transactional
    public ViolationCategoryDto createCategory(ViolationCategoryDto dto) {
        ViolationCategory category = ViolationCategory.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .colorCode(dto.getColorCode())
                .build();

        category = categoryRepository.save(category);
        log.info("Создана категория нарушений: {}", category.getName());
        return mapCategoryToDto(category);
    }

    private ViolationDto mapToDto(Violation violation) {
        return ViolationDto.builder()
                .id(violation.getId())
                .reporterId(violation.getReporter().getId())
                .reporterName(violation.getReporter().getFullName())
                .categoryId(violation.getCategory() != null ? violation.getCategory().getId() : null)
                .categoryName(violation.getCategory() != null ? violation.getCategory().getName() : null)
                .categoryColor(violation.getCategory() != null ? violation.getCategory().getColorCode() : null)
                .title(violation.getTitle())
                .description(violation.getDescription())
                .severity(violation.getSeverity())
                .severityDisplayName(violation.getSeverity().getDisplayName())
                .status(violation.getStatus())
                .statusDisplayName(violation.getStatus().getDisplayName())
                .location(violation.getLocation())
                .latitude(violation.getLatitude())
                .longitude(violation.getLongitude())
                .imageUrl(violation.getImageUrl())
                .incidentDate(violation.getIncidentDate())
                .createdAt(violation.getCreatedAt())
                .build();
    }

    private ViolationCategoryDto mapCategoryToDto(ViolationCategory category) {
        return ViolationCategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .colorCode(category.getColorCode())
                .build();
    }
}
