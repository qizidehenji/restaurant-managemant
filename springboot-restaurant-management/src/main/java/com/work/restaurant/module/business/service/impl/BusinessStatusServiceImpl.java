package com.work.restaurant.module.business.service.impl;

import com.work.restaurant.common.UserContext;
import com.work.restaurant.module.business.dto.BusinessStatusVO;
import com.work.restaurant.module.business.entity.BusinessStatusConfig;
import com.work.restaurant.module.business.mapper.BusinessStatusMapper;
import com.work.restaurant.module.business.service.BusinessStatusService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class BusinessStatusServiceImpl implements BusinessStatusService {

    private static final LocalTime DEFAULT_OPEN_TIME = LocalTime.of(8, 0);
    private static final LocalTime DEFAULT_CLOSE_TIME = LocalTime.of(22, 0);

    @Resource
    private BusinessStatusMapper businessStatusMapper;

    @Override
    public BusinessStatusVO getStatus() {
        BusinessStatusConfig config = getOrCreateConfig();
        LocalDateTime now = LocalDateTime.now();
        boolean autoOpen = isAutoOpen(now.toLocalTime());
        String manualMode = safeMode(config.getManualMode());

        String effectiveMode = "AUTO";
        boolean open = autoOpen;

        if ("DELAY".equals(manualMode) && config.getDelayUntil() != null && now.isBefore(config.getDelayUntil())) {
            open = true;
            effectiveMode = "DELAY";
        } else if (config.getBusinessDate() != null && config.getBusinessDate().isEqual(now.toLocalDate())) {
            switch (manualMode) {
                case "MANUAL_OPEN" -> {
                    open = now.toLocalTime().isBefore(DEFAULT_CLOSE_TIME);
                    effectiveMode = "MANUAL_OPEN";
                }
                case "MANUAL_CLOSE" -> {
                    open = false;
                    effectiveMode = "MANUAL_CLOSE";
                }
                default -> {
                    open = autoOpen;
                    effectiveMode = "AUTO";
                }
            }
        }

        BusinessStatusVO vo = new BusinessStatusVO();
        vo.setOpen(open);
        vo.setManualMode(manualMode);
        vo.setEffectiveMode(effectiveMode);
        vo.setDefaultOpenTime("08:00");
        vo.setDefaultCloseTime("22:00");
        vo.setDelayUntil(config.getDelayUntil());
        vo.setStatusText(buildStatusText(open, effectiveMode, config.getDelayUntil()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualOpen() {
        BusinessStatusConfig config = getOrCreateConfig();
        config.setManualMode("MANUAL_OPEN");
        config.setBusinessDate(LocalDate.now());
        config.setDelayUntil(null);
        config.setUpdatedBy(UserContext.getUserId());
        businessStatusMapper.update(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualClose() {
        BusinessStatusConfig config = getOrCreateConfig();
        config.setManualMode("MANUAL_CLOSE");
        config.setBusinessDate(LocalDate.now());
        config.setDelayUntil(null);
        config.setUpdatedBy(UserContext.getUserId());
        businessStatusMapper.update(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delayClose(LocalDateTime delayUntil) {
        if (delayUntil == null || !delayUntil.isAfter(LocalDateTime.now())) {
            throw new RuntimeException("延迟营业时间必须晚于当前时间");
        }

        BusinessStatusConfig config = getOrCreateConfig();
        config.setManualMode("DELAY");
        config.setBusinessDate(LocalDate.now());
        config.setDelayUntil(delayUntil);
        config.setUpdatedBy(UserContext.getUserId());
        businessStatusMapper.update(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetAuto() {
        BusinessStatusConfig config = getOrCreateConfig();
        config.setManualMode("AUTO");
        config.setBusinessDate(null);
        config.setDelayUntil(null);
        config.setUpdatedBy(UserContext.getUserId());
        businessStatusMapper.update(config);
    }

    @Override
    public void ensureOrderingAllowed() {
        if (!Boolean.TRUE.equals(getStatus().getOpen())) {
            throw new RuntimeException("当前餐厅未营业，默认营业时间为 08:00-22:00");
        }
    }

    private BusinessStatusConfig getOrCreateConfig() {
        BusinessStatusConfig config = businessStatusMapper.findCurrent();
        if (config != null) {
            return config;
        }

        BusinessStatusConfig newConfig = new BusinessStatusConfig();
        newConfig.setManualMode("AUTO");
        newConfig.setUpdatedBy(null);
        businessStatusMapper.insert(newConfig);
        return businessStatusMapper.findCurrent();
    }

    private boolean isAutoOpen(LocalTime currentTime) {
        return !currentTime.isBefore(DEFAULT_OPEN_TIME) && currentTime.isBefore(DEFAULT_CLOSE_TIME);
    }

    private String safeMode(String manualMode) {
        return manualMode == null || manualMode.isBlank() ? "AUTO" : manualMode;
    }

    private String buildStatusText(boolean open, String effectiveMode, LocalDateTime delayUntil) {
        if ("MANUAL_CLOSE".equals(effectiveMode)) {
            return "已手动闭店";
        }
        if (!open) {
            return "休息中";
        }
        return switch (effectiveMode) {
            case "MANUAL_OPEN" -> "已手动开业";
            case "DELAY" -> "延迟营业至 " + delayUntil;
            default -> "营业中";
        };
    }
}
