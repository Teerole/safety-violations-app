package com.osd.safety.service;

import com.osd.safety.dto.user.UpdateUserRequest;
import com.osd.safety.dto.user.UserDto;
import com.osd.safety.entity.Role;
import com.osd.safety.entity.User;
import com.osd.safety.exception.BadRequestException;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.RoleRepository;
import com.osd.safety.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * Сервис для работы с пользователями
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserDto getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));
        return mapToDto(user);
    }

    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", id));
        return mapToDto(user);
    }

    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::mapToDto);
    }

    public Page<UserDto> getActiveUsers(Pageable pageable) {
        return userRepository.findByIsActiveTrue(pageable).map(this::mapToDto);
    }

    public Page<UserDto> searchUsers(String search, Pageable pageable) {
        return userRepository.searchUsers(search, pageable).map(this::mapToDto);
    }

    public Page<UserDto> getUsersByRole(String roleName, Pageable pageable) {
        // Добавляем префикс ROLE_ если его нет
        String fullRoleName = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;
        return userRepository.findActiveByRoleName(fullRoleName, pageable).map(this::mapToDto);
    }

    @Transactional
    public UserDto updateUser(Long userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getIsTrackingEnabled() != null) {
            user.setIsTrackingEnabled(request.getIsTrackingEnabled());
        }

        user = userRepository.save(user);
        log.info("Обновлен профиль пользователя: {}", user.getEmail());
        return mapToDto(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));
        
        userRepository.delete(user);
        log.info("Удален пользователь: {}", user.getEmail());
    }

    @Transactional
    public UserDto blockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));
        
        user.setIsActive(false);
        user = userRepository.save(user);
        log.info("Заблокирован пользователь: {}", user.getEmail());
        return mapToDto(user);
    }

    @Transactional
    public UserDto unblockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));
        
        user.setIsActive(true);
        user = userRepository.save(user);
        log.info("Разблокирован пользователь: {}", user.getEmail());
        return mapToDto(user);
    }

    @Transactional
    public UserDto assignRole(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));
        
        // Добавляем префикс ROLE_ если его нет
        String fullRoleName = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;
        Role role = roleRepository.findByName(fullRoleName)
                .orElseThrow(() -> new BadRequestException("Роль не найдена: " + roleName));
        
        user.addRole(role);
        user = userRepository.save(user);
        log.info("Пользователю {} назначена роль {}", user.getEmail(), fullRoleName);
        return mapToDto(user);
    }

    @Transactional
    public UserDto removeRole(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));
        
        // Добавляем префикс ROLE_ если его нет
        String fullRoleName = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;
        Role role = roleRepository.findByName(fullRoleName)
                .orElseThrow(() -> new BadRequestException("Роль не найдена: " + roleName));
        
        user.removeRole(role);
        user = userRepository.save(user);
        log.info("У пользователя {} удалена роль {}", user.getEmail(), fullRoleName);
        return mapToDto(user);
    }

    private UserDto mapToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .isActive(user.getIsActive())
                .isTrackingEnabled(user.getIsTrackingEnabled())
                .roles(user.getRoles().stream()
                        .map(Role::getName)
                        .collect(Collectors.toList()))
                .createdAt(user.getCreatedAt())
                .build();
    }
}
