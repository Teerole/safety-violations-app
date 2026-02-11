package com.osd.safety.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.osd.safety.dto.violation.CreateViolationRequest;
import com.osd.safety.dto.violation.ViolationDto;
import com.osd.safety.entity.enums.ViolationSeverity;
import com.osd.safety.entity.enums.ViolationStatus;
import com.osd.safety.security.JwtTokenProvider;
import com.osd.safety.service.ViolationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ViolationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ViolationService violationService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    private ViolationDto violationDto;
    private CreateViolationRequest createRequest;

    @BeforeEach
    void setUp() {
        violationDto = ViolationDto.builder()
                .id(1L)
                .categoryId(1L)
                .categoryName("Пожарная безопасность")
                .description("Неисправный огнетушитель")
                .location("Цех №1")
                .severity(ViolationSeverity.HIGH)
                .status(ViolationStatus.REPORTED)
                .reporterId(1L)
                .reporterName("Test User")
                .createdAt(LocalDateTime.now())
                .build();

        createRequest = new CreateViolationRequest();
        createRequest.setCategoryId(1L);
        createRequest.setDescription("Неисправный огнетушитель");
        createRequest.setLocation("Цех №1");
        createRequest.setSeverity(ViolationSeverity.HIGH);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllViolations_ReturnsPageOfViolations() throws Exception {
        Page<ViolationDto> page = new PageImpl<>(List.of(violationDto));
        when(violationService.getAllViolations(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/violations")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].description").value("Неисправный огнетушитель"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getViolationById_ReturnsViolation() throws Exception {
        when(violationService.getViolationById(1L)).thenReturn(violationDto);

        mockMvc.perform(get("/api/violations/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.severity").value("HIGH"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateViolationStatus_ReturnsUpdatedViolation() throws Exception {
        violationDto.setStatus(ViolationStatus.UNDER_REVIEW);
        when(violationService.updateViolationStatus(eq(1L), any(ViolationStatus.class)))
                .thenReturn(violationDto);

        mockMvc.perform(put("/api/violations/1/status")
                        .param("status", "UNDER_REVIEW")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));
    }

    @Test
    void getAllViolations_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/violations")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
