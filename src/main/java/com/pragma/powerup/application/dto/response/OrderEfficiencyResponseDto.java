package com.pragma.powerup.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class OrderEfficiencyResponseDto {
    private Long orderId;
    private Long durationInMinutes;
}
