package com.work.restaurant.module.member.mapper;

import com.work.restaurant.module.member.dto.RechargeRecordQueryDTO;
import com.work.restaurant.module.member.entity.RechargeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RechargeRecordMapper {
    // 新增充值操作原始记录
    void insertRechargeRecord(RechargeRecord record);

    // 查询充值记录列表（支持筛选）
    List<RechargeRecord> selectRechargeRecords(@Param("query") RechargeRecordQueryDTO query);

    // 查询充值记录总数
    Long countRechargeRecords(@Param("query") RechargeRecordQueryDTO query);
}
