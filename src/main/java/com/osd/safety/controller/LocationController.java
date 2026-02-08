package com.osd.safety.controller;

import com.osd.safety.dto.safety.LocationDto;
import com.osd.safety.dto.safety.SendLocationRequest;
import com.osd.safety.security.CurrentUser;
import com.osd.safety.security.UserPrincipal;
import com.osd.safety.service.LocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Контроллер для работы с геолокацией (SHEQSY)
 */
@RestController
@RequestMapping("/api/location")
@RequiredArgsConstructor
@Tag(name = "Геолокация", description = "API для отслеживания местоположения сотрудников")
public class LocationController {

    private final LocationService locationService;

    @PostMapping
    @Operation(summary = "Отправить текущую геолокацию")
    public ResponseEntity<LocationDto> sendLocation(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody SendLocationRequest request) {
        LocationDto location = locationService.sendLocation(currentUser.getId(), request);
        return ResponseEntity.ok(location);
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить позиции отслеживаемых пользователей")
    public ResponseEntity<List<LocationDto>> getTrackedUsersLocations() {
        List<LocationDto> locations = locationService.getTrackedUsersLocations();
        return ResponseEntity.ok(locations);
    }

    @GetMapping("/{userId}/latest")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить последнюю позицию пользователя")
    public ResponseEntity<LocationDto> getLatestLocation(@PathVariable Long userId) {
        LocationDto location = locationService.getLatestLocation(userId);
        return ResponseEntity.ok(location);
    }

    @GetMapping("/{userId}/history")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить историю перемещений пользователя")
    public ResponseEntity<Page<LocationDto>> getLocationHistory(
            @PathVariable Long userId,
            Pageable pageable) {
        Page<LocationDto> history = locationService.getLocationHistory(userId, pageable);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{userId}/history/range")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить историю перемещений за период")
    public ResponseEntity<List<LocationDto>> getLocationHistoryByRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<LocationDto> history = locationService.getLocationHistory(userId, startDate, endDate);
        return ResponseEntity.ok(history);
    }
}
