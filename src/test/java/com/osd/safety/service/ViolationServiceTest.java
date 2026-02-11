package com.osd.safety.service;

import com.osd.safety.dto.violation.CreateViolationRequest;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ViolationServiceTest {

    @Mock
    private ViolationRepository violationRepository;

    @Mock
    private ViolationCategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ViolationService violationService;

    private User reporter;
    private ViolationCategory category;
    private Violation violation;
    private CreateViolationRequest createRequest;

    @BeforeEach
    void setUp() {
        reporter = new User();
        reporter.setId(1L);
        reporter.setFullName("Test User");
        reporter.setEmail("test@example.com");

        category = new ViolationCategory();
        category.setId(1L);
        category.setName("Пожарная безопасность");

        violation = new Violation();
        violation.setId(1L);
        violation.setCategory(category);
        violation.setDescription("Неисправный огнетушитель");
        violation.setLocation("Цех №1");
        violation.setSeverity(ViolationSeverity.HIGH);
        violation.setStatus(ViolationStatus.REPORTED);
        violation.setReporter(reporter);

        createRequest = new CreateViolationRequest();
        createRequest.setCategoryId(1L);
        createRequest.setDescription("Неисправный огнетушитель");
        createRequest.setLocation("Цех №1");
        createRequest.setSeverity(ViolationSeverity.HIGH);
    }

    @Test
    void createViolation_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(userRepository.findById(1L)).thenReturn(Optional.of(reporter));
        when(violationRepository.save(any(Violation.class))).thenReturn(violation);

        // When
        ViolationDto result = violationService.createViolation(1L, createRequest);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Неисправный огнетушитель", result.getDescription());
        assertEquals(ViolationSeverity.HIGH, result.getSeverity());
        verify(violationRepository).save(any(Violation.class));
    }

    @Test
    void createViolation_CategoryNotFound_ThrowsException() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(reporter));
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, 
                () -> violationService.createViolation(1L, createRequest));
        verify(violationRepository, never()).save(any(Violation.class));
    }

    @Test
    void getAllViolations_Success() {
        // Given
        Page<Violation> page = new PageImpl<>(List.of(violation));
        Pageable pageable = PageRequest.of(0, 10);
        when(violationRepository.findAll(pageable)).thenReturn(page);

        // When
        Page<ViolationDto> result = violationService.getAllViolations(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Неисправный огнетушитель", result.getContent().get(0).getDescription());
    }

    @Test
    void getViolationById_Success() {
        // Given
        when(violationRepository.findById(1L)).thenReturn(Optional.of(violation));

        // When
        ViolationDto result = violationService.getViolationById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getViolationById_NotFound_ThrowsException() {
        // Given
        when(violationRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, 
                () -> violationService.getViolationById(1L));
    }

    @Test
    void updateViolationStatus_Success() {
        // Given
        when(violationRepository.findById(1L)).thenReturn(Optional.of(violation));
        when(violationRepository.save(any(Violation.class))).thenReturn(violation);

        // When
        ViolationDto result = violationService.updateViolationStatus(1L, ViolationStatus.UNDER_REVIEW);

        // Then
        assertNotNull(result);
        assertEquals(ViolationStatus.UNDER_REVIEW, violation.getStatus());
        verify(violationRepository).save(violation);
    }
}
