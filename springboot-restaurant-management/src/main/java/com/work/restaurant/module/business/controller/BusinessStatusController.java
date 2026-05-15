package com.work.restaurant.module.business.controller;

import com.work.restaurant.common.Result;
import com.work.restaurant.common.UserContext;
import com.work.restaurant.module.business.dto.BusinessDelayDTO;
import com.work.restaurant.module.business.dto.BusinessStatusVO;
import com.work.restaurant.module.business.service.BusinessStatusService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/business")
public class BusinessStatusController {

    @Resource
    private BusinessStatusService businessStatusService;

    @GetMapping("/status")
    public Result<BusinessStatusVO> getStatus() {
        return Result.success(businessStatusService.getStatus());
    }

    @PostMapping("/open")
    public Result<String> open() {
        checkAdmin();
        businessStatusService.manualOpen();
        return Result.success("餐厅已手动开业");
    }

    @PostMapping("/close")
    public Result<String> close() {
        checkAdmin();
        businessStatusService.manualClose();
        return Result.success("餐厅已手动闭店");
    }

    @PostMapping("/delay")
    public Result<String> delay(@RequestBody BusinessDelayDTO dto) {
        checkAdmin();
        businessStatusService.delayClose(dto.getDelayUntil());
        return Result.success("延迟营业设置成功");
    }

    @PostMapping("/reset-auto")
    public Result<String> resetAuto() {
        checkAdmin();
        businessStatusService.resetAuto();
        return Result.success("已恢复默认营业时间");
    }

    private void checkAdmin() {
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new RuntimeException("仅管理员可操作营业设置");
        }
    }
}
