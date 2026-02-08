package com.osd.safety.service;

import com.osd.safety.dto.reference.CreateReferenceInfoRequest;
import com.osd.safety.dto.reference.ReferenceInfoDto;
import com.osd.safety.entity.ReferenceInfo;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.ReferenceInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для работы со справочной информацией
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReferenceInfoService {

    private final ReferenceInfoRepository referenceInfoRepository;

    public Page<ReferenceInfoDto> getAllReferenceInfo(Pageable pageable) {
        return referenceInfoRepository.findAll(pageable).map(this::mapToDto);
    }

    public Page<ReferenceInfoDto> getReferenceInfoByCategory(String category, Pageable pageable) {
        return referenceInfoRepository.findByCategory(category, pageable).map(this::mapToDto);
    }

    public ReferenceInfoDto getReferenceInfoById(Long id) {
        ReferenceInfo info = referenceInfoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Справочная информация", "id", id));
        return mapToDto(info);
    }

    public List<String> getAllCategories() {
        return referenceInfoRepository.findAllCategories();
    }

    public Page<ReferenceInfoDto> searchReferenceInfo(String search, Pageable pageable) {
        return referenceInfoRepository.searchReferenceInfo(search, pageable).map(this::mapToDto);
    }

    @Transactional
    public ReferenceInfoDto createReferenceInfo(CreateReferenceInfoRequest request) {
        ReferenceInfo info = ReferenceInfo.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .category(request.getCategory())
                .documentUrl(request.getDocumentUrl())
                .build();

        info = referenceInfoRepository.save(info);
        log.info("Создана справочная информация: {}", info.getTitle());
        return mapToDto(info);
    }

    @Transactional
    public ReferenceInfoDto updateReferenceInfo(Long id, CreateReferenceInfoRequest request) {
        ReferenceInfo info = referenceInfoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Справочная информация", "id", id));

        if (request.getTitle() != null) {
            info.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            info.setContent(request.getContent());
        }
        if (request.getCategory() != null) {
            info.setCategory(request.getCategory());
        }
        if (request.getDocumentUrl() != null) {
            info.setDocumentUrl(request.getDocumentUrl());
        }

        info = referenceInfoRepository.save(info);
        log.info("Обновлена справочная информация: {}", info.getTitle());
        return mapToDto(info);
    }

    @Transactional
    public void deleteReferenceInfo(Long id) {
        ReferenceInfo info = referenceInfoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Справочная информация", "id", id));
        
        referenceInfoRepository.delete(info);
        log.info("Удалена справочная информация: {}", info.getTitle());
    }

    private ReferenceInfoDto mapToDto(ReferenceInfo info) {
        return ReferenceInfoDto.builder()
                .id(info.getId())
                .title(info.getTitle())
                .content(info.getContent())
                .category(info.getCategory())
                .documentUrl(info.getDocumentUrl())
                .createdAt(info.getCreatedAt())
                .build();
    }
}
