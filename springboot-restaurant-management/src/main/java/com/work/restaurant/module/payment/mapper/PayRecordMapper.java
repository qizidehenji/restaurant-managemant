package com.work.restaurant.module.payment.mapper;

import com.work.restaurant.module.payment.dto.PayRecordQueryDTO;
import com.work.restaurant.module.payment.entity.PayRecord;

import java.util.List;

public interface PayRecordMapper {
    void insert(PayRecord payRecord);

    List<PayRecord> listPayRecord(PayRecordQueryDTO query);
}
