package com.work.restaurant.module.payment.service;

import com.work.restaurant.module.payment.dto.PayRecordQueryDTO;
import com.work.restaurant.module.payment.entity.PayRecord;

import java.util.List;

public interface PayRecordService {
    List<PayRecord> listPayRecord(PayRecordQueryDTO query);
}