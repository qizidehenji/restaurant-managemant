package com.work.restaurant.module.business.mapper;

import com.work.restaurant.module.business.entity.BusinessStatusConfig;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BusinessStatusMapper {
    BusinessStatusConfig findCurrent();

    void insert(BusinessStatusConfig config);

    void update(BusinessStatusConfig config);
}
