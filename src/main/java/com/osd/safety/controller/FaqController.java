package com.osd.safety.controller;

import com.osd.safety.dto.faq.CreateFaqRequest;
import com.osd.safety.dto.faq.FaqDto;
import com.osd.safety.service.FaqService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Контроллер для работы с FAQ
 */
@RestController
@RequestMapping("/api/faq")
@RequiredArgsConstructor
@Tag(name = "FAQ", description = "API для работы с часто задаваемыми вопросами")
public class FaqController {

    private final FaqService faqService;

    @GetMapping
    @Operation(summary = "Получить активные FAQ")
    public ResponseEntity<List<FaqDto>> getActiveFaqs() {
        List<FaqDto> faqs = faqService.getActiveFaqs();
        return ResponseEntity.ok(faqs);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить все FAQ (только админ)")
    public ResponseEntity<List<FaqDto>> getAllFaqs() {
        List<FaqDto> faqs = faqService.getAllFaqs();
        return ResponseEntity.ok(faqs);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить FAQ по ID")
    public ResponseEntity<FaqDto> getFaqById(@PathVariable Long id) {
        FaqDto faq = faqService.getFaqById(id);
        return ResponseEntity.ok(faq);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Создать FAQ (только админ)")
    public ResponseEntity<FaqDto> createFaq(@Valid @RequestBody CreateFaqRequest request) {
        FaqDto faq = faqService.createFaq(request);
        return new ResponseEntity<>(faq, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Обновить FAQ (только админ)")
    public ResponseEntity<FaqDto> updateFaq(
            @PathVariable Long id,
            @Valid @RequestBody CreateFaqRequest request) {
        FaqDto faq = faqService.updateFaq(id, request);
        return ResponseEntity.ok(faq);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить FAQ (только админ)")
    public ResponseEntity<Void> deleteFaq(@PathVariable Long id) {
        faqService.deleteFaq(id);
        return ResponseEntity.noContent().build();
    }
}
