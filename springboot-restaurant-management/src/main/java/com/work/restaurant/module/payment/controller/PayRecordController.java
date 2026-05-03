package com.work.restaurant.module.payment.controller;

import com.work.restaurant.common.Result;
import com.work.restaurant.module.payment.dto.PayRecordQueryDTO;
import com.work.restaurant.module.payment.entity.PayRecord;
import com.work.restaurant.module.payment.service.PayRecordService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/payRecord")
public class PayRecordController {

    @Resource
    private PayRecordService payRecordService;

    /**
     * 查询支付流水（支持分页）
     * isMember=null  全部
     * isMember=1     会员
     * isMember=0     散客
     */
    @PostMapping("/list")
    public Result listPayRecord(@RequestBody PayRecordQueryDTO query) {
        List<PayRecord> allRecords = payRecordService.listPayRecord(query);

        // 手动分页
        int page = query.getPage() != null ? query.getPage() : 1;
        int size = query.getSize() != null ? query.getSize() : 20;
        int total = allRecords.size();

        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, total);

        List<PayRecord> pagedRecords;
        if (fromIndex < total) {
            pagedRecords = allRecords.subList(fromIndex, toIndex);
        } else {
            pagedRecords = new java.util.ArrayList<>();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("records", pagedRecords);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);

        return Result.success(result);
    }
}

