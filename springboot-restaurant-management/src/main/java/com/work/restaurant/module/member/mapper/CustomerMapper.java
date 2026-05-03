package com.work.restaurant.module.member.mapper;

import com.work.restaurant.module.member.entity.Customer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CustomerMapper {
    void insertCustomerToCustomerTable(Customer customer);
    void updateCustomerMemberId(Customer customer);
    Customer selectById(Long id);
    Customer selectByMemberId(Long memberId);
    Integer checkPhoneExist(@Param("phone") String phone);
    Integer checkAccountExist(@Param("account") String account);
    void updateCustomerStatus(Customer customer);

    void updatePassword(@Param("id") Long id, @Param("password") String password);
}
