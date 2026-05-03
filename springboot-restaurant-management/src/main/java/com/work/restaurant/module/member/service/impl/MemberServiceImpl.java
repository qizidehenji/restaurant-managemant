package com.work.restaurant.module.member.service.impl;

import com.work.restaurant.common.Result;
import com.work.restaurant.module.member.dto.CustomerRegisterDTO;
import com.work.restaurant.module.member.dto.RechargeRecordQueryDTO;
import com.work.restaurant.module.member.dto.RestaurantStaffDTO;
import com.work.restaurant.module.member.entity.*;
import com.work.restaurant.module.member.mapper.*;
import com.work.restaurant.module.member.service.MemberService;
import com.work.restaurant.util.JwtUtil;
import com.work.restaurant.util.PasswordUtil;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class MemberServiceImpl implements MemberService {

    private static final Logger logger = LoggerFactory.getLogger(MemberServiceImpl.class);

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private RestaurantStaffMapper restaurantStaffMapper;

    @Autowired
    private RestaurantStaffMapper staffMapper;

    @Autowired
    private MemberLevelRuleMapper memberLevelRuleMapper;

    @Autowired
    private MemberBillMapper memberBillMapper;

    @Resource
    private RechargeRecordMapper rechargeRecordMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordUtil passwordUtil;

    @Override
    public List<Member> list() {
        return memberMapper.list();
    }

    @Override
    public List<Member> listAllStaff() {
        return memberMapper.listAllStaff();
    }

    @Override
    public List<Member> listAllCustomer() {
        return memberMapper.listAllCustomer();
    }

    @Override
    public List<Member> listAllCustomerWithSearch(
            String memberAccount,
            String memberName,
            String phone,
            java.math.BigDecimal minBalance,
            java.math.BigDecimal maxBalance) {
        return memberMapper.listAllCustomerWithSearch(memberAccount, memberName, phone, minBalance, maxBalance);
    }

    @Override
    public Member getMemberByCustomerId(Long customerId) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            return null;
        }
        return memberMapper.selectById(customer.getMemberId());
    }

    @Override
    @Transactional
    public void addMember(Member member) {
        member.setCreateTime(LocalDateTime.now());
        member.setUpdateTime(LocalDateTime.now());
        memberMapper.insert(member);
    }

    @Override
    public void editMember(Member member) {
        memberMapper.updateMember(member);
    }

    @Override
    public Member getById(Long id) {
        return memberMapper.selectById(id);
    }

    @Override
    public Member getByAccountOrPhone(String account, String phone) {
        return memberMapper.selectByAccountOrPhone(account, phone);
    }

    @Override
    public Member login(String username, String password) {
        return memberMapper.login(username, password);
    }

    @Override
    public Member getByAccount(String username) {
        return memberMapper.selectByAccount(username);
    }

    @Override
    public Member getByPhone(String phone) {
        return memberMapper.selectByPhone(phone);
    }

    @Override
    public Member getByAccountOrPhoneAndStatus(String account, String phone, Integer status) {
        return memberMapper.selectByAccountOrPhoneAndStatus(account, phone, status);
    }

    @Override
    public void updateMemberBalance(Long memberId, BigDecimal newBalance) {
        memberMapper.updateBalance(memberId, newBalance);
    }

    @Override
    public void updateMember(Member member) {
        memberMapper.updateById(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCustomer(Customer customer) {
        customerMapper.insertCustomerToCustomerTable(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCustomerMemberId(Customer customer) {
        customerMapper.updateCustomerMemberId(customer);
    }

    @Override
    public Map<String, Object> universalLogin(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new RuntimeException("账号不能为空");
        }
        if (password == null || password.isBlank()) {
            throw new RuntimeException("密码不能为空");
        }

        Member member = memberMapper.selectByAccountOrPhone(username, username);

        if (member == null) {
            throw new RuntimeException("账号不存在");
        }

        if (member.getStatus() == 0) {
            throw new RuntimeException("账号已注销");
        }

        if (!passwordUtil.verifyPassword(password, member.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        List<String> roles = new ArrayList<>();
        roles.add("CUSTOMER");
        String name = member.getAccount();

        if ("STAFF".equals(member.getUserType())) {
            RestaurantStaff staff = staffMapper.selectById(member.getSourceId());
            if (staff == null || staff.getStatus() == 0) {
                throw new RuntimeException("员工信息不存在或已离职");
            }
            name = staff.getStaffName() == null ? member.getAccount() : staff.getStaffName();

            String staffRole = staff.getRole();
            if ("ADMIN".equals(staffRole)) roles.add("ADMIN");
            if ("CASHIER".equals(staffRole)) roles.add("CASHIER");
            if ("WAITER".equals(staffRole)) roles.add("WAITER");
            if ("KITCHEN".equals(staffRole)) roles.add("KITCHEN");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", member.getId());
        claims.put("roles", roles);
        String token = jwtUtil.createToken(claims);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("roles", roles);
        result.put("name", name);
        result.put("memberId", member.getId());
        result.put("account", member.getAccount());
        return result;
    }

    private String generateUnique13Account() {
        String account;
        do {
            long timeSuffix = System.currentTimeMillis() % 10000000000L;
            int random = new Random().nextInt(900) + 100;
            account = timeSuffix + String.valueOf(random);
            if (account.length() > 13) {
                account = account.substring(0, 13);
            }
        } while (memberMapper.selectByAccount(account) != null);

        return account;
    }

    @Override
    public Member createMember(String account, String phone, String password, String userType, Long sourceId) {
        Member member = new Member();
        member.setAccount(account);
        member.setPhone(phone);
        member.setPassword(password);
        member.setUserType(userType);
        member.setSourceId(sourceId);
        member.setPoints(0);
        member.setBalance(new BigDecimal("0"));
        member.setStatus(1);
        member.setCreateTime(LocalDateTime.now());
        member.setUpdateTime(LocalDateTime.now());

        memberMapper.insert(member);
        return member;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberPoints(Long memberId, Integer addPoints) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        member.setPoints(member.getPoints() + addPoints);
        memberMapper.updateById(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> registerCustomer(CustomerRegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new RuntimeException("两次密码不一致");
        }

        if (customerMapper.checkPhoneExist(dto.getPhone()) > 0) {
            throw new RuntimeException("手机号已注册");
        }

        String encryptedPassword = passwordUtil.encryptPassword(dto.getPassword());

        Customer customer = new Customer();
        customer.setCustomerAccount(generateUnique13Account());
        customer.setCustomerName(dto.getCustomerName());
        customer.setPhone(dto.getPhone());
        customer.setPassword(encryptedPassword);
        customer.setStatus(1);

        customerMapper.insertCustomerToCustomerTable(customer);

        Member member = createMember(
                customer.getCustomerAccount(),
                dto.getPhone(),
                encryptedPassword,
                "CUSTOMER",
                customer.getId()
        );

        customer.setMemberId(member.getId());
        customerMapper.updateCustomerMemberId(customer);

        return universalLogin(member.getAccount(), dto.getPassword());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerStaff(CustomerRegisterDTO.StaffRegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new RuntimeException("两次密码不一致");
        }

        String encryptedPassword = passwordUtil.encryptPassword(dto.getPassword());

        RestaurantStaff staff = new RestaurantStaff();
        staff.setStaffAccount(dto.getStaffAccount());
        staff.setStaffName(dto.getStaffName());
        staff.setPhone(dto.getPhone());
        staff.setRole(dto.getRole());
        staff.setPassword(encryptedPassword);
        staff.setStatus(1);

        staffMapper.insert(staff);

        Member member = new Member();
        member.setAccount(dto.getStaffAccount());
        member.setPhone(dto.getPhone());
        member.setPassword(encryptedPassword);
        member.setUserType("STAFF");
        member.setSourceId(staff.getId());
        member.setPoints(9999999);
        member.setBalance(new BigDecimal("0"));
        member.setStatus(1);

        memberMapper.insert(member);

        staff.setMemberId(member.getId());
        staffMapper.updateById(staff);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recharge(String username, BigDecimal amount) {
        if (username == null || username.isBlank()) {
            throw new RuntimeException("用户名/手机号不能为空");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }

        Member member = memberMapper.selectByAccountOrPhone(username, username);

        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        if (member.getStatus() == 0) {
            throw new RuntimeException("会员已注销，无法充值");
        }

        BigDecimal oldBalance = member.getBalance();
        BigDecimal newBalance = oldBalance.add(amount);

        memberMapper.updateBalance(member.getId(), newBalance);

        MemberBill bill = new MemberBill();
        bill.setMemberId(member.getId());
        bill.setType(1);
        bill.setAmount(amount);
        bill.setBeforeBalance(oldBalance);
        bill.setAfterBalance(newBalance);
        bill.setRemark("会员充值");
        bill.setCreateTime(LocalDateTime.now());
        memberBillMapper.insertBill(bill);

        RechargeRecord record = new RechargeRecord();
        record.setMemberId(member.getId());
        record.setAmount(amount);
        record.setRechargeTime(LocalDateTime.now());
        record.setPayType("现金");
        record.setRemark("柜台充值");
        rechargeRecordMapper.insertRechargeRecord(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchRecharge(List<String> usernames, BigDecimal amount) {
        if (usernames == null || usernames.isEmpty()) {
            throw new RuntimeException("充值列表不能为空");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }

        int successCount = 0;
        int failCount = 0;
        StringBuilder errorMsg = new StringBuilder();

        for (String username : usernames) {
            try {
                Member member = memberMapper.selectByAccountOrPhone(username, username);

                if (member == null) {
                    failCount++;
                    errorMsg.append(username).append(": 会员不存在; ");
                    continue;
                }

                if (member.getStatus() == 0) {
                    failCount++;
                    errorMsg.append(username).append(": 会员已注销; ");
                    continue;
                }

                BigDecimal oldBalance = member.getBalance();
                BigDecimal newBalance = oldBalance.add(amount);

                memberMapper.updateBalance(member.getId(), newBalance);

                MemberBill bill = new MemberBill();
                bill.setMemberId(member.getId());
                bill.setType(1);
                bill.setAmount(amount);
                bill.setBeforeBalance(oldBalance);
                bill.setAfterBalance(newBalance);
                bill.setRemark("批量充值");
                bill.setCreateTime(LocalDateTime.now());
                memberBillMapper.insertBill(bill);

                RechargeRecord record = new RechargeRecord();
                record.setMemberId(member.getId());
                record.setAmount(amount);
                record.setRechargeTime(LocalDateTime.now());
                record.setPayType("批量充值");
                record.setRemark("批量充值操作");

                rechargeRecordMapper.insertRechargeRecord(record);

                successCount++;
            } catch (Exception e) {
                failCount++;
                errorMsg.append(username).append(": ").append(e.getMessage()).append("; ");
            }
        }

        if (failCount > 0) {
            throw new RuntimeException("批量充值完成，成功: " + successCount + "，失败: " + failCount + "。错误: " + errorMsg.toString());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payByBalance(Long memberId, String orderNo, BigDecimal payAmount) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        if (member.getStatus() == 0) {
            throw new RuntimeException("会员已注销");
        }

        if (member.getBalance().compareTo(payAmount) < 0) {
            throw new RuntimeException("余额不足");
        }

        BigDecimal oldBalance = member.getBalance();
        BigDecimal newBalance = oldBalance.subtract(payAmount);

        memberMapper.updateBalance(memberId, newBalance);

        MemberBill bill = new MemberBill();
        bill.setMemberId(memberId);
        bill.setType(2);
        bill.setAmount(payAmount);
        bill.setBeforeBalance(oldBalance);
        bill.setAfterBalance(newBalance);
        bill.setOrderNo(orderNo);
        bill.setRemark("余额支付");
        memberBillMapper.insertBill(bill);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void staffLeave(String username, String reason) {
        Member member = memberMapper.selectByAccountOrPhoneAndStatus(username, null, 1);
        if (member == null || !"STAFF".equals(member.getUserType())) {
            throw new RuntimeException("非员工账号，无法注销");
        }

        RestaurantStaff staff = staffMapper.selectById(member.getSourceId());
        if (staff == null) {
            throw new RuntimeException("员工信息不存在");
        }

        staff.setStatus(0);
        staff.setLeaveTime(LocalDateTime.now());
        staffMapper.updateById(staff);

        member.setStatus(0);
        member.setCancelTime(LocalDateTime.now());
        member.setCancelReason("员工离职注销：" + reason);
        member.setUpdateTime(LocalDateTime.now());

        memberMapper.updateById(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void customerCancelMember(String username, String reason) {
        Member member = memberMapper.selectByAccount(username);
        if (member == null || !"CUSTOMER".equals(member.getUserType())) {
            throw new RuntimeException("非顾客账号");
        }

        if (member.getStatus() == 0) {
            throw new RuntimeException("该账号已注销");
        }

        LocalDateTime cancelTime = LocalDateTime.now();
        BigDecimal refundAmount = member.getBalance();

        member.setStatus(0);
        member.setCancelTime(cancelTime);
        member.setCancelReason("用户注销：" + reason);
        member.setBalance(BigDecimal.ZERO);
        memberMapper.updateById(member);

        Customer customer = customerMapper.selectByMemberId(member.getId());
        if (customer != null) {
            customer.setStatus(0);
            customer.setCancelTime(cancelTime);
            customer.setUpdateTime(cancelTime);
            customerMapper.updateCustomerStatus(customer);
        }

        if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            MemberBill cancelBill = new MemberBill();
            cancelBill.setMemberId(member.getId());
            cancelBill.setType(3);
            cancelBill.setAmount(refundAmount);
            cancelBill.setBeforeBalance(refundAmount);
            cancelBill.setAfterBalance(BigDecimal.ZERO);
            cancelBill.setRemark("顾客注销退款，余额清零");
            cancelBill.setCreateTime(cancelTime);
            memberBillMapper.insertBill(cancelBill);
        }
    }

    @Override
    public Map<String, Object> getMemberWalletInfo(String username) {
        Member member = memberMapper.selectByAccountOrPhone(username, username);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        Map<String, Object> map = new HashMap<>();
        map.put("balance", member.getBalance());
        map.put("points", member.getPoints());
        map.put("levelName", member.getLevelName());
        map.put("discountRate", member.getDiscountRate());
        map.put("bills", memberBillMapper.getBillListByMemberId(member.getId()));
        return map;
    }

    @Override
    public Map<String, Object> getRechargeRecords(RechargeRecordQueryDTO query) {
        if (query == null) {
            query = new RechargeRecordQueryDTO();
        }
        if (query.getPage() == null || query.getPage() < 1) {
            query.setPage(1);
        }
        if (query.getSize() == null || query.getSize() < 1) {
            query.setSize(20);
        }

        List<RechargeRecord> records = rechargeRecordMapper.selectRechargeRecords(query);
        Long total = rechargeRecordMapper.countRechargeRecords(query);

        Map<String, Object> result = new HashMap<>();
        result.put("list", records);
        result.put("total", total);
        result.put("page", query.getPage());
        result.put("size", query.getSize());
        result.put("pages", (total + query.getSize() - 1) / query.getSize());

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addStaff(RestaurantStaffDTO staffDTO) {
        if (!staffDTO.getPassword().equals(staffDTO.getConfirmPassword())) {
            throw new RuntimeException("两次输入的密码不一致，注册失败");
        }

        if (staffDTO.getStatus() == null) {
            staffDTO.setStatus(1);
        }

        String encryptedPassword = passwordUtil.encryptPassword(staffDTO.getPassword());

        RestaurantStaff staff = new RestaurantStaff();
        staff.setStaffAccount(staffDTO.getStaffAccount());
        staff.setPhone(staffDTO.getPhone());
        staff.setPassword(encryptedPassword);
        staff.setStatus(staffDTO.getStatus());
        staff.setStaffName(staffDTO.getStaffName());
        staff.setRole(staffDTO.getRole());

        restaurantStaffMapper.insert(staff);

        Member member = new Member();
        member.setAccount(staff.getStaffAccount());
        member.setPhone(staff.getPhone());
        member.setPassword(encryptedPassword);
        member.setUserType("STAFF");
        member.setSourceId(staff.getId());
        member.setPoints(9999999);
        member.setBalance(new BigDecimal("0"));
        member.setStatus(1);

        memberMapper.insert(member);

        staff.setMemberId(member.getId());
        restaurantStaffMapper.updateById(staff);
    }

    @Override
    @Deprecated
    public void register(Map<String, Object> params) {}
}
