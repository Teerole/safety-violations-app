package com.osd.safety.service;

import com.osd.safety.dto.auth.AuthResponse;
import com.osd.safety.dto.auth.LoginRequest;
import com.osd.safety.dto.auth.RefreshTokenRequest;
import com.osd.safety.dto.auth.RegisterRequest;
import com.osd.safety.entity.Role;
import com.osd.safety.entity.User;
import com.osd.safety.exception.BadRequestException;
import com.osd.safety.repository.RoleRepository;
import com.osd.safety.repository.UserRepository;
import com.osd.safety.security.JwtTokenProvider;
import com.osd.safety.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис аутентификации и регистрации
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Проверяем, не занят ли email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Пользователь с таким email уже существует");
        }

        boolean isSpecialist = "SPECIALIST".equalsIgnoreCase(request.getRole());
        String roleName = isSpecialist ? "ROLE_SPECIALIST" : "ROLE_USER";
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new BadRequestException("Роль " + roleName + " не найдена"));

        User.UserBuilder userBuilder = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .phone(request.getPhone())
                .isActive(true);

        if (isSpecialist) {
            userBuilder
                    .position(request.getPosition())
                    .specialization(request.getSpecialization())
                    .certificateNumber(request.getCertificateNumber());
        }

        User user = userBuilder.build();
        user.addRole(role);
        user = userRepository.save(user);

        log.info("Зарегистрирован новый пользователь: {}", user.getEmail());

        // Аутентифицируем пользователя
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Генерируем токены
        String accessToken = tokenProvider.generateAccessToken(authentication);
        String refreshToken = tokenProvider.generateRefreshToken(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        List<String> roles = userPrincipal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return AuthResponse.of(accessToken, refreshToken, user.getId(), 
                user.getEmail(), user.getFullName(), roles);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String accessToken = tokenProvider.generateAccessToken(authentication);
        String refreshToken = tokenProvider.generateRefreshToken(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        List<String> roles = userPrincipal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        log.info("Пользователь вошел в систему: {}", request.getEmail());

        return AuthResponse.of(accessToken, refreshToken, userPrincipal.getId(),
                userPrincipal.getEmail(), userPrincipal.getFullName(), roles);
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!tokenProvider.validateToken(refreshToken)) {
            throw new BadRequestException("Недействительный refresh token");
        }

        Long userId = tokenProvider.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("Пользователь не найден"));

        UserPrincipal userPrincipal = UserPrincipal.create(user);
        String newAccessToken = tokenProvider.generateAccessToken(userPrincipal);

        List<String> roles = userPrincipal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return AuthResponse.of(newAccessToken, refreshToken, user.getId(),
                user.getEmail(), user.getFullName(), roles);
    }
}
