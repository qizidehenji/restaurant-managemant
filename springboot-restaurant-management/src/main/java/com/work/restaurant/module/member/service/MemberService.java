package com.work.restaurant.module.member.service;

import com.work.restaurant.module.member.dto.CustomerRegisterDTO;
import com.work.restaurant.module.member.dto.RechargeRecordQueryDTO;
import com.work.restaurant.module.member.dto.RestaurantStaffDTO;
import com.work.restaurant.module.member.entity.Customer;
import com.work.restaurant.module.member.entity.Member;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface MemberService {

    List<Member> list();
    List<Member> listAllStaff();
    List<Member> listAllCustomer();
    Member getMemberByCustomerId(Long customerId);
    void addMember(Member member);
    void editMember(Member member);
    Member getById(Long id);
    Member getByAccountOrPhone(String account, String phone);
    Member login(String username, String password);
    Member getByAccount(String username);
    Member getByPhone(String phone);
    Member getByAccountOrPhoneAndStatus(String account, String phone, Integer status);
    void updateMemberBalance(Long memberId, BigDecimal newBalance);
    void updateMember(Member member);

    void addCustomer(Customer customer);
    void updateCustomerMemberId(Customer customer);

    Map<String, Object> universalLogin(String username, String password);

    Member createMember(String account, String phone, String password, String userType, Long sourceId);

    void updateMemberPoints(Long memberId, Integer addPoints);

    Map<String, Object> registerCustomer(CustomerRegisterDTO dto);

    void registerStaff(CustomerRegisterDTO.StaffRegisterDTO dto);

    void recharge(String username, BigDecimal amount);

    void batchRecharge(List<String> usernames, BigDecimal amount);

    void payByBalance(Long memberId, String orderNo, BigDecimal payAmount);

    void staffLeave(String username, String reason);

    void customerCancelMember(String username, String reason);

    Map<String, Object> getMemberWalletInfo(String username);

    Map<String, Object> getRechargeRecords(RechargeRecordQueryDTO query);

    void addStaff(RestaurantStaffDTO staffDTO);

    @Deprecated
    void register(Map<String, Object> params);

    List<Member> listAllCustomerWithSearch(
            String memberAccount,
            String memberName,
            String phone,
            BigDecimal minBalance,
            BigDecimal maxBalance
    );
}
