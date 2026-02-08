package com.osd.safety.service;

import com.osd.safety.dto.faq.CreateFaqRequest;
import com.osd.safety.dto.faq.FaqDto;
import com.osd.safety.entity.Faq;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.FaqRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для работы с FAQ
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FaqService {

    private final FaqRepository faqRepository;

    public List<FaqDto> getActiveFaqs() {
        return faqRepository.findByIsActiveTrueOrderBySortOrderAsc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<FaqDto> getAllFaqs() {
        return faqRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public FaqDto getFaqById(Long id) {
        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FAQ", "id", id));
        return mapToDto(faq);
    }

    @Transactional
    public FaqDto createFaq(CreateFaqRequest request) {
        Faq faq = Faq.builder()
                .question(request.getQuestion())
                .answer(request.getAnswer())
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        faq = faqRepository.save(faq);
        log.info("Создан FAQ: {}", faq.getQuestion());
        return mapToDto(faq);
    }

    @Transactional
    public FaqDto updateFaq(Long id, CreateFaqRequest request) {
        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FAQ", "id", id));

        if (request.getQuestion() != null) {
            faq.setQuestion(request.getQuestion());
        }
        if (request.getAnswer() != null) {
            faq.setAnswer(request.getAnswer());
        }
        if (request.getSortOrder() != null) {
            faq.setSortOrder(request.getSortOrder());
        }
        if (request.getIsActive() != null) {
            faq.setIsActive(request.getIsActive());
        }

        faq = faqRepository.save(faq);
        log.info("Обновлен FAQ: {}", faq.getQuestion());
        return mapToDto(faq);
    }

    @Transactional
    public void deleteFaq(Long id) {
        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FAQ", "id", id));
        
        faqRepository.delete(faq);
        log.info("Удален FAQ: {}", faq.getQuestion());
    }

    private FaqDto mapToDto(Faq faq) {
        return FaqDto.builder()
                .id(faq.getId())
                .question(faq.getQuestion())
                .answer(faq.getAnswer())
                .sortOrder(faq.getSortOrder())
                .isActive(faq.getIsActive())
                .build();
    }
}
