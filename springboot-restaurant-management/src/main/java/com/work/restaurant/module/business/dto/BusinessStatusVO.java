package com.work.restaurant.module.business.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BusinessStatusVO {
    private Boolean open;
    private String manualMode;
    private String effectiveMode;
    private String defaultOpenTime;
    private String defaultCloseTime;
    private LocalDateTime delayUntil;
    private String statusText;
}
