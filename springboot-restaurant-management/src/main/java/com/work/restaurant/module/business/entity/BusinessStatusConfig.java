package com.work.restaurant.module.business.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BusinessStatusConfig {
    private Long id;
    private String manualMode;
    private LocalDate businessDate;
    private LocalDateTime delayUntil;
    private Long updatedBy;
    private LocalDateTime updatedAt;
}
