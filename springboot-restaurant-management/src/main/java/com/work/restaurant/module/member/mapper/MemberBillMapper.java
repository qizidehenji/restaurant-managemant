package com.work.restaurant.module.member.mapper;

import com.work.restaurant.module.member.entity.MemberBill;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface MemberBillMapper {
    void insertBill(MemberBill bill);
    List<MemberBill> getBillListByMemberId(@Param("memberId") Long memberId);
}
