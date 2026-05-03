package com.work.restaurant.module.member.mapper;

import com.work.restaurant.module.member.entity.RestaurantStaff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RestaurantStaffMapper {
    RestaurantStaff loginByAccountOrPhone(
            @Param("account") String account,
            @Param("password") String password
    );

    RestaurantStaff selectByAccountOrPhone(@Param("account") String account);

    Integer checkPhoneExist(@Param("phone") String phone);

    int insert(RestaurantStaff staff);

    RestaurantStaff selectById(@Param("id") Long id);

    int updateById(RestaurantStaff staff);

    void updatePassword(@Param("id") Long id, @Param("password") String password);
}
