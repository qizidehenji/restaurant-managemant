package com.work.restaurant.module.member.controller;

import com.work.restaurant.common.Result;
import com.work.restaurant.module.member.dto.CustomerRegisterDTO;
import com.work.restaurant.module.member.entity.Member;
import com.work.restaurant.module.member.mapper.MemberMapper;
import com.work.restaurant.module.member.mapper.RestaurantStaffMapper;
import com.work.restaurant.module.member.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/member")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private RestaurantStaffMapper restaurantStaffMapper;

    @GetMapping("/listAll")
    public Result listAll() {
        return Result.success(memberService.list());
    }

    // ✅ 新接口1：获取所有员工
    @GetMapping("/listStaff")
    public Result listStaff() {
        List<Member> staffList = memberService.listAllStaff();
        return Result.success(staffList);
    }

    // ✅ 新接口2：获取所有顾客（支持搜索和分页）
    @GetMapping("/listCustomer")
    public Result listCustomer(
            @RequestParam(required = false) String memberAccount,
            @RequestParam(required = false) String memberName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) java.math.BigDecimal minBalance,
            @RequestParam(required = false) java.math.BigDecimal maxBalance,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        List<Member> customerList = memberService.listAllCustomerWithSearch(
                memberAccount, memberName, phone, minBalance, maxBalance);

        // 手动分页
        int total = customerList.size();
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, total);

        if (fromIndex < total) {
            customerList = customerList.subList(fromIndex, toIndex);
        } else {
            customerList = new java.util.ArrayList<>();
        }

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("records", customerList);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);

        return Result.success(result);
    }

    @GetMapping("/query")
    public Result queryMember(
            @RequestParam(required = false) String account,
            @RequestParam(required = false) String phone) {
        Member member = memberService.getByAccountOrPhone(account, phone);
        return Result.success(member);
    }

    @PostMapping("/updatePoints")
    public Result updatePoints(
            @RequestParam Long memberId,
            @RequestParam Integer addPoints) {
        memberService.updateMemberPoints(memberId, addPoints);
        return Result.success("积分更新成功，会员等级已自动更新");
    }

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        Map<String, Object> loginResult = memberService.universalLogin(username, password);
        return Result.success(loginResult);
    }

    // ==================== 【修复：myInfo 最终正确版】 ====================
    @GetMapping("/myInfo")
    public Result myInfo(HttpServletRequest request){
        Long userId = (Long) request.getAttribute("userId");
        List<String> roles = (List<String>) request.getAttribute("roles");

        if(userId == null){
            return Result.error("登录失效，请重新登录");
        }

        // 统一查 member（所有角色都走会员表，员工通过关联查）
        Member member = memberMapper.selectById(userId);
        return Result.success(member);
    }

    @PostMapping("/register/customer")
    public Result registerCustomer(@Valid @RequestBody CustomerRegisterDTO dto) {
        Map<String, Object> registerResult = memberService.registerCustomer(dto);
        return Result.success(registerResult);
    }

    @PostMapping("/register/staff")
    public Result registerStaff(@Valid @RequestBody CustomerRegisterDTO.StaffRegisterDTO dto) {
        memberService.registerStaff(dto);
        return Result.success("员工注册成功，会员账号已同步创建");
    }

    @PostMapping("/leave/staff")
    public Result staffLeave(
            @RequestParam String username,
            @RequestParam String reason) {
        memberService.staffLeave(username, reason);
        return Result.success("员工已办理离职，账号已禁用");
    }

    @PostMapping("/leave/customer")
    public Result customerCancel(
            @RequestParam String username,
            @RequestParam String reason) {
        memberService.customerCancelMember(username, reason);
        return Result.success("会员账号注销成功");
    }
}
