package com.work.restaurant.module.business.service;

import com.work.restaurant.module.business.dto.BusinessStatusVO;

import java.time.LocalDateTime;

public interface BusinessStatusService {
    BusinessStatusVO getStatus();

    void manualOpen();

    void manualClose();

    void delayClose(LocalDateTime delayUntil);

    void resetAuto();

    void ensureOrderingAllowed();
}
