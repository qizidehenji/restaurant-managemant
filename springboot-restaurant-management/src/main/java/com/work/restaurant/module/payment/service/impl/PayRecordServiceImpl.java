package com.work.restaurant.module.payment.service.impl;

import com.work.restaurant.module.payment.dto.PayRecordQueryDTO;
import com.work.restaurant.module.payment.entity.PayRecord;
import com.work.restaurant.module.payment.mapper.PayRecordMapper;
import com.work.restaurant.module.payment.service.PayRecordService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import java.util.List;

@Service
public class PayRecordServiceImpl implements PayRecordService {

    @Resource
    private PayRecordMapper payRecordMapper;

    @Override
    public List<PayRecord> listPayRecord(PayRecordQueryDTO query) {
        return payRecordMapper.listPayRecord(query);
    }
}
