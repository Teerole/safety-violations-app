package com.osd.safety.dto.request;

import com.osd.safety.entity.enums.RequestStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для обновления статуса заявки
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRequestStatusDto {

    @NotNull(message = "Статус обязателен")
    private RequestStatus status;
}
