package com.work.restaurant.module.member.mapper;

import com.work.restaurant.module.member.entity.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface MemberMapper {
    List<Member> list();
    Member selectMemberByCustomerId(Long customerId);
    void insertMember(Member member);
    void updateMember(Member member);
    Member selectById(Long id);
    Member selectByAccountOrPhone(@Param("account") String account, @Param("phone") String phone);
    Member login(@Param("username") String username, @Param("password") String password);
    Member selectByAccount(@Param("account") String account);
    Member selectByPhone(@Param("phone") String phone);
    Member selectByAccountOrPhoneAndStatus(
            @Param("account") String account,
            @Param("phone") String phone,
            @Param("status") Integer status
    );
    void updateBalance(@Param("memberId") Long memberId, @Param("newBalance") BigDecimal newBalance);
    void updateById(Member member);

    void insert(Member member);

    BigDecimal getMemberDiscountByMemberId(Long memberId);
    List<Member> listAllStaff();
    List<Member> listAllCustomer();

    List<Member> listAllCustomerWithSearch(
            @Param("memberAccount") String memberAccount,
            @Param("memberName") String memberName,
            @Param("phone") String phone,
            @Param("minBalance") BigDecimal minBalance,
            @Param("maxBalance") BigDecimal maxBalance
    );

    void updatePassword(@Param("id") Long id, @Param("password") String password);
}
