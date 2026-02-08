package com.osd.safety.service;

import com.osd.safety.dto.service.CreateServiceRequest;
import com.osd.safety.dto.service.ServiceDto;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для работы с услугами
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceService {

    private final ServiceRepository serviceRepository;

    public List<ServiceDto> getAllActiveServices() {
        return serviceRepository.findByIsActiveTrue().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Page<ServiceDto> getActiveServices(Pageable pageable) {
        return serviceRepository.findByIsActiveTrue(pageable).map(this::mapToDto);
    }

    public Page<ServiceDto> getAllServices(Pageable pageable) {
        return serviceRepository.findAll(pageable).map(this::mapToDto);
    }

    public ServiceDto getServiceById(Long id) {
        com.osd.safety.entity.Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Услуга", "id", id));
        return mapToDto(service);
    }

    public Page<ServiceDto> searchServices(String search, Pageable pageable) {
        return serviceRepository.searchActiveServices(search, pageable).map(this::mapToDto);
    }

    @Transactional
    public ServiceDto createService(CreateServiceRequest request) {
        com.osd.safety.entity.Service service = com.osd.safety.entity.Service.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        service = serviceRepository.save(service);
        log.info("Создана услуга: {}", service.getTitle());
        return mapToDto(service);
    }

    @Transactional
    public ServiceDto updateService(Long id, CreateServiceRequest request) {
        com.osd.safety.entity.Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Услуга", "id", id));

        if (request.getTitle() != null) {
            service.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            service.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            service.setPrice(request.getPrice());
        }
        if (request.getIsActive() != null) {
            service.setIsActive(request.getIsActive());
        }

        service = serviceRepository.save(service);
        log.info("Обновлена услуга: {}", service.getTitle());
        return mapToDto(service);
    }

    @Transactional
    public void deleteService(Long id) {
        com.osd.safety.entity.Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Услуга", "id", id));
        
        serviceRepository.delete(service);
        log.info("Удалена услуга: {}", service.getTitle());
    }

    private ServiceDto mapToDto(com.osd.safety.entity.Service service) {
        return ServiceDto.builder()
                .id(service.getId())
                .title(service.getTitle())
                .description(service.getDescription())
                .price(service.getPrice())
                .isActive(service.getIsActive())
                .createdAt(service.getCreatedAt())
                .build();
    }
}
