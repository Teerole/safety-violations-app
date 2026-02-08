package com.osd.safety.service;

import com.osd.safety.dto.safety.CreateSosRequest;
import com.osd.safety.dto.safety.SosAlertDto;
import com.osd.safety.entity.SosAlert;
import com.osd.safety.entity.SosStatus;
import com.osd.safety.entity.User;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.SosAlertRepository;
import com.osd.safety.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SosAlertServiceTest {

    @Mock
    private SosAlertRepository sosAlertRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private SosAlertService sosAlertService;

    private User user;
    private User responder;
    private SosAlert sosAlert;
    private CreateSosRequest createRequest;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEmail("test@example.com");

        responder = new User();
        responder.setId(2L);
        responder.setFirstName("Specialist");
        responder.setLastName("User");

        sosAlert = new SosAlert();
        sosAlert.setId(1L);
        sosAlert.setUser(user);
        sosAlert.setLatitude(55.7558);
        sosAlert.setLongitude(37.6173);
        sosAlert.setDescription("SOS сигнал");
        sosAlert.setStatus(SosStatus.ACTIVE);
        sosAlert.setCreatedAt(LocalDateTime.now());

        createRequest = new CreateSosRequest();
        createRequest.setLatitude(55.7558);
        createRequest.setLongitude(37.6173);
        createRequest.setDescription("SOS сигнал");
    }

    @Test
    void createSosAlert_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(sosAlertRepository.save(any(SosAlert.class))).thenReturn(sosAlert);

        // When
        SosAlertDto result = sosAlertService.createSosAlert(createRequest, 1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(55.7558, result.getLatitude());
        assertEquals(37.6173, result.getLongitude());
        assertEquals(SosStatus.ACTIVE, result.getStatus());
        verify(sosAlertRepository).save(any(SosAlert.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/sos"), any(SosAlertDto.class));
    }

    @Test
    void getActiveAlerts_Success() {
        // Given
        when(sosAlertRepository.findByStatusOrderByCreatedAtDesc(SosStatus.ACTIVE))
                .thenReturn(List.of(sosAlert));

        // When
        List<SosAlertDto> result = sosAlertService.getActiveAlerts();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(SosStatus.ACTIVE, result.get(0).getStatus());
    }

    @Test
    void respondToAlert_Success() {
        // Given
        when(sosAlertRepository.findById(1L)).thenReturn(Optional.of(sosAlert));
        when(userRepository.findById(2L)).thenReturn(Optional.of(responder));
        when(sosAlertRepository.save(any(SosAlert.class))).thenReturn(sosAlert);

        // When
        SosAlertDto result = sosAlertService.respondToAlert(1L, 2L);

        // Then
        assertNotNull(result);
        assertEquals(SosStatus.RESPONDED, sosAlert.getStatus());
        assertEquals(responder, sosAlert.getResponder());
        assertNotNull(sosAlert.getRespondedAt());
        verify(sosAlertRepository).save(sosAlert);
    }

    @Test
    void respondToAlert_NotFound_ThrowsException() {
        // Given
        when(sosAlertRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, 
                () -> sosAlertService.respondToAlert(1L, 2L));
    }

    @Test
    void resolveAlert_Success() {
        // Given
        sosAlert.setStatus(SosStatus.RESPONDED);
        when(sosAlertRepository.findById(1L)).thenReturn(Optional.of(sosAlert));
        when(sosAlertRepository.save(any(SosAlert.class))).thenReturn(sosAlert);

        // When
        SosAlertDto result = sosAlertService.resolveAlert(1L, "Помощь оказана");

        // Then
        assertNotNull(result);
        assertEquals(SosStatus.RESOLVED, sosAlert.getStatus());
        assertEquals("Помощь оказана", sosAlert.getResolution());
        assertNotNull(sosAlert.getResolvedAt());
    }

    @Test
    void cancelAlert_Success() {
        // Given
        when(sosAlertRepository.findById(1L)).thenReturn(Optional.of(sosAlert));
        when(sosAlertRepository.save(any(SosAlert.class))).thenReturn(sosAlert);

        // When
        SosAlertDto result = sosAlertService.cancelAlert(1L, 1L);

        // Then
        assertNotNull(result);
        assertEquals(SosStatus.CANCELLED, sosAlert.getStatus());
    }

    @Test
    void cancelAlert_NotOwner_ThrowsException() {
        // Given
        when(sosAlertRepository.findById(1L)).thenReturn(Optional.of(sosAlert));

        // When & Then - user id 99 is not the owner
        assertThrows(IllegalStateException.class, 
                () -> sosAlertService.cancelAlert(1L, 99L));
    }
}
