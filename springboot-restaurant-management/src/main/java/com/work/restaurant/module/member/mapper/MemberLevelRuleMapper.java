package com.work.restaurant.module.member.mapper;

import com.work.restaurant.module.member.entity.MemberLevelRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MemberLevelRuleMapper {
    MemberLevelRule getLevelByPoints(@Param("points") Integer points);
}
