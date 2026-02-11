package com.osd.safety.service;

import com.osd.safety.dto.safety.LocationDto;
import com.osd.safety.dto.safety.SendLocationRequest;
import com.osd.safety.entity.LocationLog;
import com.osd.safety.entity.User;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.LocationLogRepository;
import com.osd.safety.repository.SosAlertRepository;
import com.osd.safety.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для работы с геолокацией (SHEQSY)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {

    private final LocationLogRepository locationRepository;
    private final UserRepository userRepository;
    private final SosAlertRepository sosAlertRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public LocationDto sendLocation(Long userId, SendLocationRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));

        LocationLog location = LocationLog.builder()
                .user(user)
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .address(request.getAddress())
                .accuracy(request.getAccuracy())
                .build();

        location = locationRepository.save(location);
        LocationDto locationDto = mapToDto(location);

        // Отправляем через WebSocket для обновления карты
        messagingTemplate.convertAndSend("/topic/location", locationDto);

        log.debug("Получена геолокация от {}: {}, {}", user.getEmail(), 
                request.getLatitude(), request.getLongitude());
        return locationDto;
    }

    public LocationDto getLatestLocation(Long userId) {
        return locationRepository.findLatestByUserId(userId)
                .map(this::mapToDto)
                .orElse(null);
    }

    public List<LocationDto> getTrackedUsersLocations() {
        List<User> trackedUsers = userRepository.findUsersWithTrackingEnabled();
        List<Long> userIds = trackedUsers.stream().map(User::getId).collect(Collectors.toList());
        
        if (userIds.isEmpty()) {
            return List.of();
        }

        return locationRepository.findLatestForUsers(userIds).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Page<LocationDto> getLocationHistory(Long userId, Pageable pageable) {
        return locationRepository.findByUserIdOrderByRecordedAtDesc(userId, pageable)
                .map(this::mapToDto);
    }

    public List<LocationDto> getLocationHistory(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        return locationRepository.findByUserIdAndDateRange(userId, startDate, endDate).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private LocationDto mapToDto(LocationLog location) {
        Long userId = location.getUser().getId();
        boolean hasSos = sosAlertRepository.hasActiveSosAlert(userId);
        
        return LocationDto.builder()
                .id(location.getId())
                .userId(userId)
                .userName(location.getUser().getFullName())
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .address(location.getAddress())
                .accuracy(location.getAccuracy())
                .recordedAt(location.getRecordedAt())
                .hasSos(hasSos)
                .build();
    }
}
