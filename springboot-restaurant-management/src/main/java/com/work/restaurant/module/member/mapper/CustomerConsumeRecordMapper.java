package com.work.restaurant.module.member.mapper;

import com.work.restaurant.module.member.entity.CustomerConsumeRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerConsumeRecordMapper {
    void insert(CustomerConsumeRecord record);
}
