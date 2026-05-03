package com.work.restaurant.module.member.controller;

import com.work.restaurant.common.Result;
import com.work.restaurant.module.member.dto.RestaurantStaffDTO;
import com.work.restaurant.module.member.entity.RestaurantStaff;
import com.work.restaurant.module.member.mapper.RestaurantStaffMapper;
import com.work.restaurant.module.member.service.MemberService;
import com.work.restaurant.util.JwtUtil;
import com.work.restaurant.util.PasswordUtil;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @Resource
    private RestaurantStaffMapper restaurantStaffMapper;

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private MemberService memberService;

    @Resource
    private PasswordUtil passwordUtil;


    @PostMapping("/login")
    public Result login(@RequestBody RestaurantStaff reqStaff) {

        String account = reqStaff.getUsername();
        if(account == null || account.isBlank()){
            account = reqStaff.getStaffAccount();
        }

        String password = reqStaff.getPassword();

        if (account == null || account.isBlank()) {
            logger.warn("登录失败：用户名为空");
            return Result.error("账号不能为空");
        }

        if (password == null || password.isBlank()) {
            logger.warn("登录失败：密码为空，用户名：{}", account);
            return Result.error("密码不能为空");
        }

        RestaurantStaff dbStaff = restaurantStaffMapper.selectByAccountOrPhone(account);

        if (dbStaff == null) {
            logger.warn("登录失败：账号不存在，输入账号：{}", account);
            return Result.error("账号/手机号或密码错误");
        }

        if (dbStaff.getStatus() == 0) {
            return Result.error("该员工已离职，禁止登录");
        }

        if (!passwordUtil.verifyPassword(password, dbStaff.getPassword())) {
            logger.warn("登录失败：密码错误，账号：{}", account);
            return Result.error("账号/手机号或密码错误");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", dbStaff.getId());
        claims.put("roles", List.of(dbStaff.getRole()));
        String token = jwtUtil.createToken(claims);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("role", dbStaff.getRole());
        data.put("username", dbStaff.getStaffAccount());
        data.put("staffName", dbStaff.getStaffName());

        logger.info("登录成功，登录账号：{}", account);
        return Result.success(data);
    }


    @PostMapping("/register")
    public Result staffRegister(@RequestBody RestaurantStaff staffEntity) {
        try {
            RestaurantStaffDTO staffDTO = new RestaurantStaffDTO();

            staffDTO.setStaffAccount(staffEntity.getStaffAccount());
            staffDTO.setPhone(staffEntity.getPhone());
            staffDTO.setPassword(staffEntity.getPassword());
            staffDTO.setConfirmPassword(staffEntity.getConfirmPassword());
            staffDTO.setStatus(staffEntity.getStatus());
            staffDTO.setRole(staffEntity.getRole());
            staffDTO.setStaffName(staffEntity.getStaffName());

            memberService.addStaff(staffDTO);

            return Result.success("员工注册成功");

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("员工注册失败：" + e.getMessage());
        }
    }
}
