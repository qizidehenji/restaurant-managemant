package com.work.restaurant.module.business.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BusinessDelayDTO {
    private LocalDateTime delayUntil;
}
