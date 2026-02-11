package com.osd.safety.controller;

import com.osd.safety.dto.user.UpdateUserRequest;
import com.osd.safety.dto.user.UserDto;
import com.osd.safety.security.CurrentUser;
import com.osd.safety.security.UserPrincipal;
import com.osd.safety.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/**
 * Контроллер для работы с пользователями
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Пользователи", description = "API для работы с пользователями")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Получить текущего пользователя")
    public ResponseEntity<UserDto> getCurrentUser(@CurrentUser UserPrincipal currentUser) {
        UserDto user = userService.getCurrentUser(currentUser.getId());
        return ResponseEntity.ok(user);
    }

    @PutMapping("/me")
    @Operation(summary = "Обновить профиль текущего пользователя")
    public ResponseEntity<UserDto> updateCurrentUser(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody UpdateUserRequest request) {
        UserDto user = userService.updateUser(currentUser.getId(), request);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/me/avatar")
    @Operation(summary = "Загрузить аватар")
    public ResponseEntity<Map<String, String>> uploadAvatar(
            @CurrentUser UserPrincipal currentUser,
            @RequestParam("file") MultipartFile file) throws IOException {
        
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : ".jpg";
        String filename = UUID.randomUUID() + extension;
        
        Path uploadDir = Paths.get("uploads", "avatars");
        Files.createDirectories(uploadDir);
        Path filePath = uploadDir.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        String avatarUrl = "/uploads/avatars/" + filename;
        UpdateUserRequest request = UpdateUserRequest.builder().avatarUrl(avatarUrl).build();
        userService.updateUser(currentUser.getId(), request);
        
        return ResponseEntity.ok(Map.of("avatarUrl", avatarUrl));
    }

    @DeleteMapping("/me")
    @Operation(summary = "Удалить свой аккаунт")
    public ResponseEntity<Void> deleteCurrentUser(@CurrentUser UserPrincipal currentUser) {
        userService.deleteUser(currentUser.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить всех пользователей (только админ)")
    public ResponseEntity<Page<UserDto>> getAllUsers(Pageable pageable) {
        Page<UserDto> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/specialists")
    @PreAuthorize("hasAnyRole('ADMIN', 'SPECIALIST')")
    @Operation(summary = "Получить список специалистов")
    public ResponseEntity<Page<UserDto>> getSpecialists(Pageable pageable) {
        Page<UserDto> users = userService.getUsersByRole("SPECIALIST", pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить пользователя по ID (только админ)")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Поиск пользователей")
    public ResponseEntity<Page<UserDto>> searchUsers(
            @RequestParam String query,
            Pageable pageable) {
        Page<UserDto> users = userService.searchUsers(query, pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/role/{roleName}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SPECIALIST')")
    @Operation(summary = "Получить пользователей по роли")
    public ResponseEntity<Page<UserDto>> getUsersByRole(
            @PathVariable String roleName,
            Pageable pageable) {
        Page<UserDto> users = userService.getUsersByRole(roleName, pageable);
        return ResponseEntity.ok(users);
    }

    @PutMapping("/{id}/block")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Заблокировать пользователя")
    public ResponseEntity<UserDto> blockUser(@PathVariable Long id) {
        UserDto user = userService.blockUser(id);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}/unblock")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Разблокировать пользователя")
    public ResponseEntity<UserDto> unblockUser(@PathVariable Long id) {
        UserDto user = userService.unblockUser(id);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/{id}/roles/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Назначить роль пользователю")
    public ResponseEntity<UserDto> assignRole(
            @PathVariable Long id,
            @PathVariable String roleName) {
        UserDto user = userService.assignRole(id, roleName);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{id}/roles/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить роль у пользователя")
    public ResponseEntity<UserDto> removeRole(
            @PathVariable Long id,
            @PathVariable String roleName) {
        UserDto user = userService.removeRole(id, roleName);
        return ResponseEntity.ok(user);
    }
}
