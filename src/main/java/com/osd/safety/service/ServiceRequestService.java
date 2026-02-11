package com.osd.safety.service;

import com.osd.safety.dto.request.CreateServiceRequestDto;
import com.osd.safety.dto.request.ServiceRequestDto;
import com.osd.safety.dto.request.UpdateRequestStatusDto;
import com.osd.safety.entity.ServiceRequest;
import com.osd.safety.entity.User;
import com.osd.safety.entity.enums.RequestStatus;
import com.osd.safety.exception.BadRequestException;
import com.osd.safety.exception.ForbiddenException;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.ServiceRepository;
import com.osd.safety.repository.ServiceRequestRepository;
import com.osd.safety.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

/**
 * Сервис для работы с заявками на услуги
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceRequestService {

    private final ServiceRequestRepository requestRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;

    public Page<ServiceRequestDto> getMyRequests(Long userId, RequestStatus status, Pageable pageable) {
        if (status != null) {
            return requestRepository.findByUserIdAndStatus(userId, status, pageable).map(this::mapToDto);
        }
        return requestRepository.findByUserId(userId, pageable).map(this::mapToDto);
    }

    public Page<ServiceRequestDto> getAllRequests(Pageable pageable) {
        return requestRepository.findAll(pageable).map(this::mapToDto);
    }

    public Page<ServiceRequestDto> getIncomingRequests(Long specialistId, Pageable pageable) {
        return requestRepository.findBySpecialistIdAndStatusIn(
                specialistId,
                Arrays.asList(RequestStatus.PENDING, RequestStatus.ACCEPTED, RequestStatus.IN_PROGRESS),
                pageable
        ).map(this::mapToDto);
    }

    public Page<ServiceRequestDto> getPendingRequests(Pageable pageable) {
        return requestRepository.findPendingRequestsWithoutSpecialist(pageable).map(this::mapToDto);
    }

    public Page<ServiceRequestDto> getRequestsByStatus(RequestStatus status, Pageable pageable) {
        return requestRepository.findByStatus(status, pageable).map(this::mapToDto);
    }

    public ServiceRequestDto getRequestById(Long id) {
        ServiceRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка", "id", id));
        return mapToDto(request);
    }

    @Transactional
    public ServiceRequestDto createRequest(Long userId, CreateServiceRequestDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));

        com.osd.safety.entity.Service service = serviceRepository.findById(dto.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Услуга", "id", dto.getServiceId()));

        if (!Boolean.TRUE.equals(service.getIsActive())) {
            throw new BadRequestException("Услуга недоступна");
        }

        ServiceRequest request = ServiceRequest.builder()
                .user(user)
                .service(service)
                .description(dto.getDescription())
                .status(RequestStatus.PENDING)
                .build();

        request = requestRepository.save(request);
        log.info("Создана заявка #{} от пользователя {}", request.getId(), user.getEmail());
        return mapToDto(request);
    }

    @Transactional
    public ServiceRequestDto acceptRequest(Long requestId, Long specialistId) {
        ServiceRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка", "id", requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException("Заявка уже обрабатывается");
        }

        User specialist = userRepository.findById(specialistId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", specialistId));

        request.setSpecialist(specialist);
        request.setStatus(RequestStatus.ACCEPTED);
        request = requestRepository.save(request);

        log.info("Заявка #{} принята специалистом {}", requestId, specialist.getEmail());
        return mapToDto(request);
    }

    @Transactional
    public ServiceRequestDto updateStatus(Long requestId, Long userId, UpdateRequestStatusDto dto) {
        ServiceRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка", "id", requestId));

        // Проверяем права на изменение статуса
        boolean isOwner = request.getUser().getId().equals(userId);
        boolean isSpecialist = request.getSpecialist() != null && request.getSpecialist().getId().equals(userId);

        // Проверяем, является ли пользователь админом
        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));
        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(r -> r.getName().equals("ROLE_ADMIN"));

        if (!isOwner && !isSpecialist && !isAdmin) {
            throw new ForbiddenException("Нет прав на изменение статуса заявки");
        }

        // Валидация переходов статусов (админ может делать любые переходы)
        if (!isAdmin) {
            validateStatusTransition(request.getStatus(), dto.getStatus(), isOwner, isSpecialist);
        }

        request.setStatus(dto.getStatus());
        request = requestRepository.save(request);

        log.info("Статус заявки #{} изменен на {}", requestId, dto.getStatus());
        return mapToDto(request);
    }

    @Transactional
    public ServiceRequestDto cancelRequest(Long requestId, Long userId) {
        ServiceRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка", "id", requestId));

        if (!request.getUser().getId().equals(userId)) {
            throw new ForbiddenException("Нет прав на отмену заявки");
        }

        if (request.getStatus() == RequestStatus.COMPLETED) {
            throw new BadRequestException("Нельзя отменить выполненную заявку");
        }

        request.setStatus(RequestStatus.CANCELLED);
        request = requestRepository.save(request);

        log.info("Заявка #{} отменена пользователем", requestId);
        return mapToDto(request);
    }

    private void validateStatusTransition(RequestStatus current, RequestStatus next, 
                                          boolean isOwner, boolean isSpecialist) {
        // Пользователь может только отменить свою заявку
        if (isOwner && !isSpecialist) {
            if (next != RequestStatus.CANCELLED) {
                throw new BadRequestException("Вы можете только отменить заявку");
            }
        }

        // Специалист может менять статусы
        if (isSpecialist) {
            switch (current) {
                case ACCEPTED:
                    if (next != RequestStatus.IN_PROGRESS && next != RequestStatus.REJECTED) {
                        throw new BadRequestException("Недопустимый переход статуса");
                    }
                    break;
                case IN_PROGRESS:
                    if (next != RequestStatus.COMPLETED) {
                        throw new BadRequestException("Недопустимый переход статуса");
                    }
                    break;
                default:
                    throw new BadRequestException("Недопустимый переход статуса");
            }
        }
    }

    private ServiceRequestDto mapToDto(ServiceRequest request) {
        return ServiceRequestDto.builder()
                .id(request.getId())
                .userId(request.getUser().getId())
                .userName(request.getUser().getFullName())
                .specialistId(request.getSpecialist() != null ? request.getSpecialist().getId() : null)
                .specialistName(request.getSpecialist() != null ? request.getSpecialist().getFullName() : null)
                .serviceId(request.getService().getId())
                .serviceTitle(request.getService().getTitle())
                .status(request.getStatus())
                .statusDisplayName(request.getStatus().getDisplayName())
                .description(request.getDescription())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }
}
