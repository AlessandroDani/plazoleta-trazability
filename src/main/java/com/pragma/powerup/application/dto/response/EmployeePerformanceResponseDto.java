package com.pragma.powerup.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class EmployeePerformanceResponseDto {
    private Long employeeId;
    private Double averageDurationInMinutes;
}