# Restaurant Management API 文档

本文档根据当前后端代码整理，面向前端联调与日常调试。

## 1. 基本说明

- 后端默认地址：`http://localhost:8080`
- 如使用 `cpolar` 等内网穿透，请替换为你自己的临时域名，不要提交个人专用地址
- 前端开发环境常用代理前缀：`/api`
- 认证方式：请求头携带 `Authorization: Bearer <token>`
- 统一返回结构：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {}
}
```

- 常见状态码：
  - `200`：成功
  - `401`：未登录或 token 失效
  - `403`：权限不足
  - `500`：业务异常

## 2. 免登录接口

- `POST /login`
- `POST /register`
- `POST /member/register/customer`
- `POST /member/login`

## 3. 权限概览

- `ADMIN`：可访问全部接口
- `CASHIER`：会员、钱包、订单、支付、桌台、菜品列表、营业状态查询
- `WAITER`：桌台、下单、订单列表、催餐、支付、菜品列表、营业状态查询
- `KITCHEN`：订单列表、订单状态更新、催餐处理、菜品列表、营业状态查询
- `CUSTOMER`：顾客注册、本人信息、本人订单、下单、支付、催餐、钱包、桌台可用列表、菜品列表

## 4. 通用数据结构

### 4.1 Result

```json
{
  "code": 200,
  "msg": "成功",
  "data": "任意类型"
}
```

### 4.2 主要实体字段

#### Dish

```json
{
  "id": 1,
  "dishName": "鱼香肉丝",
  "categoryId": 2,
  "categoryName": "热菜",
  "price": 32.00,
  "imageUrl": "https://...",
  "description": "微辣",
  "status": 1,
  "createTime": "2026-05-15T13:35:28.000+00:00",
  "updateTime": "2026-05-15T13:35:28.000+00:00",
  "createBy": 1,
  "updateBy": 1
}
```

#### Member

```json
{
  "id": 1,
  "account": "demo_customer_01",
  "phone": "13900000000",
  "points": 100,
  "levelId": 1,
  "levelName": "普通会员",
  "discountRate": 0.95,
  "userType": "CUSTOMER",
  "sourceId": 8,
  "status": 1,
  "balance": 200.00,
  "totalRecharge": 500.00,
  "staffName": null,
  "role": null,
  "staffPhone": null,
  "customerName": "demo_customer",
  "createTime": "2026-05-15T13:35:28.000+00:00"
}
```

#### OrderInfo

```json
{
  "id": 10,
  "orderNo": "ORD202605150001",
  "memberId": 1,
  "tableNo": "A01",
  "totalAmount": 88.00,
  "orderStatus": "0",
  "createTime": "2026-05-15T13:35:28.000+00:00",
  "payType": "WECHAT",
  "actualPay": 83.60,
  "orderRemark": "少辣，不要香菜",
  "remindCount": 1,
  "lastRemindTime": "2026-05-15T13:40:00",
  "lastRemindBy": "demo_customer_01",
  "cashierId": 2,
  "payTime": "2026-05-15T14:00:00",
  "pointsAdded": 8,
  "startTime": "2026-05-15T13:38:00",
  "completeTime": "2026-05-15T13:55:00",
  "itemList": [
    {
      "orderId": 10,
      "dishId": 3,
      "dishName": "鱼香肉丝",
      "price": 32.00,
      "quantity": 2
    }
  ]
}
```

#### PayRecord

```json
{
  "id": 1,
  "tableNo": "A01",
  "orderNo": "ORD202605150001",
  "originalAmount": 88.00,
  "discountAmount": 4.40,
  "actualPay": 83.60,
  "payType": "WECHAT",
  "memberId": 1,
  "isMember": 1,
  "payTime": "2026-05-15T14:00:00",
  "cashierId": 2
}
```

#### TableInfo

```json
{
  "id": 1,
  "tableNo": "A01",
  "status": 1,
  "hasOrder": true,
  "orderNo": "ORD202605150001",
  "totalAmount": 88.00,
  "orderStatus": "0",
  "createTime": "2026-05-15T13:35:28.000+00:00",
  "dishCount": 3
}
```

## 5. 认证与登录

### 5.1 员工登录

- 方法：`POST`
- 地址：`/login`
- 权限：免登录
- 请求体：

```json
{
  "username": "demo_waiter_01",
  "password": "123456"
}
```

- 兼容字段：`staffAccount` 也可作为账号字段
- 返回：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "token": "jwt-token",
    "role": "WAITER",
    "username": "demo_waiter_01",
    "staffName": "服务员1"
  }
}
```

### 5.2 员工注册

- 方法：`POST`
- 地址：`/register`
- 权限：当前代码放开为免登录，但业务上建议只供管理员使用
- 请求体：

```json
{
  "staffAccount": "demo_waiter_02",
  "phone": "13900000001",
  "password": "123456",
  "confirmPassword": "123456",
  "status": 1,
  "role": "WAITER",
  "staffName": "服务员2"
}
```

### 5.3 统一会员/顾客登录

- 方法：`POST`
- 地址：`/member/login`
- 权限：免登录
- 请求体：

```json
{
  "username": "demo_customer_01",
  "password": "123456"
}
```

### 5.4 获取当前登录用户信息

- 方法：`GET`
- 地址：`/member/myInfo`
- 权限：全部已登录角色
- 参数：无

## 6. 会员与员工

### 6.1 查询全部成员

- `GET /member/listAll`
- 权限：管理员

### 6.2 查询员工列表

- `GET /member/listStaff`
- 权限：管理员、收银

### 6.3 查询顾客列表

- `GET /member/listCustomer`
- 权限：管理员、收银、顾客
- Query 参数：
  - `memberAccount`：会员账号，可选
  - `memberName`：会员姓名，可选
  - `phone`：手机号，可选
  - `minBalance`：最小余额，可选
  - `maxBalance`：最大余额，可选
  - `page`：页码，默认 `1`
  - `size`：每页数量，默认 `10`
- 返回：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "records": [],
    "total": 0,
    "page": 1,
    "size": 10
  }
}
```

### 6.4 按账号或手机号查询会员

- `GET /member/query`
- 权限：管理员、收银
- Query 参数：
  - `account`：可选
  - `phone`：可选

### 6.5 更新会员积分

- `POST /member/updatePoints`
- 权限：管理员、收银
- Query 参数：
  - `memberId`：必填
  - `addPoints`：必填

### 6.6 顾客注册

- `POST /member/register/customer`
- 权限：免登录
- 请求体：

```json
{
  "phone": "13900000000",
  "customerName": "demo_customer",
  "password": "123456",
  "confirmPassword": "123456"
}
```

- 注意：前端目前会额外传 `levelId`，后端 DTO 未声明该字段，通常会被忽略

### 6.7 员工注册

- `POST /member/register/staff`
- 权限：管理员
- 请求体：

```json
{
  "staffAccount": "demo_cashier_01",
  "staffName": "收银员1",
  "phone": "13900000002",
  "role": "CASHIER",
  "password": "123456",
  "confirmPassword": "123456"
}
```

### 6.8 员工离职

- `POST /member/leave/staff`
- 权限：管理员、收银
- Query 参数：
  - `username`
  - `reason`

### 6.9 顾客注销会员

- `POST /member/leave/customer`
- 权限：管理员、收银
- Query 参数：
  - `username`
  - `reason`

### 6.10 兼容旧地址的离职/注销接口

- `POST /leave/staff`
- `POST /leave/customer`
- 参数同上

## 7. 钱包与充值

### 7.1 单个会员充值

- 方法：`POST`
- 地址：`/memberwallet/recharge`
- 权限：管理员、收银、顾客
- 参数位置：Query
  - `username`
  - `amount`

示例：

```http
POST /memberwallet/recharge?username=demo_customer_01&amount=200
```

### 7.2 批量充值

- 方法：`POST`
- 地址：`/memberwallet/batchRecharge`
- 权限：管理员、收银
- 请求体：

```json
{
  "usernames": ["demo_customer_01", "demo_customer_02"],
  "amount": "100"
}
```

### 7.3 查询钱包信息

- 方法：`GET`
- 地址：`/memberwallet/wallet`
- 权限：管理员、收银、顾客、后厨、服务员
- Query 参数：
  - `username`

- 返回 `data` 为一个对象，通常包含会员基本信息和 `bills` 账单列表

### 7.4 查询充值记录

- 方法：`POST`
- 地址：`/memberwallet/recharge/records`
- 权限：当前代码未做更细 controller 限制，建议管理员/收银使用
- 请求体可为空，支持字段：
  - `memberId`
  - `memberAccount`
  - `payType`
  - `startTime`
  - `endTime`
  - `page`
  - `size`

示例：

```json
{
  "memberAccount": "demo_customer_01",
  "payType": "WECHAT",
  "page": 1,
  "size": 20
}
```

## 8. 营业状态

### 8.1 查询营业状态

- `GET /business/status`
- 权限：所有角色
- 返回 `BusinessStatusVO`：
  - `open`
  - `manualMode`
  - `effectiveMode`
  - `defaultOpenTime`
  - `defaultCloseTime`
  - `delayUntil`
  - `statusText`

### 8.2 手动开业

- `POST /business/open`
- 权限：管理员

### 8.3 手动闭店

- `POST /business/close`
- 权限：管理员

### 8.4 延迟营业

- `POST /business/delay`
- 权限：管理员
- 请求体：

```json
{
  "delayUntil": "2026-05-15T23:30:00"
}
```

### 8.5 恢复自动营业

- `POST /business/reset-auto`
- 权限：管理员

## 9. 菜品与分类

### 9.1 查询分类列表

- `GET /category/list`
- 权限：已登录即可访问

### 9.2 查询全部菜品

- `GET /dish/list`
- 权限：所有角色

### 9.3 查询菜品详情

- `GET /dish/{id}`
- 权限：已登录即可访问

### 9.4 新增菜品

- `POST /dish/add`
- 权限：管理员
- `Content-Type`：`multipart/form-data`
- FormData 字段：
  - `dishName`
  - `price`
  - `categoryId`
  - `status`
  - `description` 可选
  - `file` 可选，图片文件

说明：
- 控制器同时要求 `categoryId` 请求参数
- `Dish` 实体中的同名字段也会自动绑定

### 9.5 修改菜品

- `PUT /dish/update`
- 权限：管理员
- `Content-Type`：`multipart/form-data`
- Query 参数：
  - `managerId`
- FormData 常用字段：
  - `id`
  - `dishName`
  - `price`
  - `categoryId`
  - `status`
  - `description`
  - `file`

### 9.6 删除菜品

- `DELETE /dish/delete/{id}`
- 权限：管理员

## 10. 桌台

### 10.1 可用桌台列表

- `GET /table/list`
- 权限：收银、服务员、顾客、管理员

### 10.2 使用中桌台列表

- `GET /table/listUse`
- 权限：已登录角色

### 10.3 全部桌台列表

- `GET /table/listAll`
- 权限：收银、服务员、管理员

## 11. 订单

### 11.1 创建订单

- 方法：`POST`
- 地址：`/order/create`
- 权限：顾客、服务员、收银
- 请求体：

```json
{
  "tableNo": "A01",
  "dishList": [
    {
      "dishName": "鱼香肉丝",
      "quantity": 2
    },
    {
      "dishName": "米饭",
      "quantity": 2
    }
  ],
  "remark": "少辣，不要香菜"
}
```

说明：
- 当前项目已支持点餐备注 `remark`
- 追加下单时：
  - 如果原订单未开始制作，可合并到原单
  - 一旦开始制作或已制作完成未支付，则生成新的待制作订单

### 11.2 支付订单

- 方法：`POST`
- 地址：`/order/pay`
- 权限：顾客、服务员、收银
- 参数位置：Query
  - `tableNo`：必填，按桌支付
  - `payType`：必填，如 `WECHAT`、`ALIPAY`、`CASH`、`BALANCE`
  - `username`：可选，余额支付时通常传会员账号

示例：

```http
POST /order/pay?tableNo=A01&payType=WECHAT
```

### 11.3 查询订单列表

- 方法：`GET`
- 地址：`/order/list`
- 权限：管理员、收银、服务员、后厨
- Query 参数：
  - `tableNo` 可选

### 11.4 查询我的订单

- `GET /order/my`
- 权限：仅顾客

### 11.5 更新订单状态

- 方法：`POST`
- 地址：`/order/updateStatus`
- 权限：后厨、管理员
- Query 参数：
  - `orderNo`
  - `status`

订单状态含义：
- `0`：待制作未支付
- `1`：待制作已支付
- `2`：制作中未支付
- `3`：制作中已支付
- `4`：已完成未支付
- `5`：已完成已支付

### 11.6 催餐

- 方法：`POST`
- 地址：`/order/remind`
- 权限：顾客、服务员、管理员
- Query 参数：
  - `orderNo`

说明：
- 后厨、服务员、管理员可通过提醒列表看到催餐状态

### 11.7 清除催餐提醒

- 方法：`POST`
- 地址：`/order/clearRemind`
- 权限：后厨、服务员、管理员
- Query 参数：
  - `orderNo`

### 11.8 查询催餐列表

- 方法：`GET`
- 地址：`/order/reminders`
- 权限：服务员、后厨、管理员

## 12. 订单明细

### 12.1 按订单号查询明细

- `GET /orderitem/list`
- 权限：顾客、服务员、后厨、收银、管理员
- Query 参数：
  - `orderNo`

## 13. 支付记录

### 13.1 查询支付流水

- 方法：`POST`
- 地址：`/payRecord/list`
- 权限：建议管理员使用
- 请求体字段：
  - `tableNo`
  - `payType`
  - `isMember`
  - `startTime`
  - `endTime`
  - `orderNo`
  - `page`
  - `size`

示例：

```json
{
  "tableNo": "A01",
  "payType": "WECHAT",
  "isMember": 1,
  "orderNo": "ORD202605150001",
  "page": 1,
  "size": 20
}
```

- 返回：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "records": [],
    "total": 0,
    "page": 1,
    "size": 20
  }
}
```

## 14. 前端对接注意事项

- 时间字段目前后端返回的多为 ISO/UTC 风格字符串，前端应统一按中国时区显示
- 大部分接口使用统一 `Result` 包装，但以下接口不是标准 `Result`：
  - `GET /dish/{id}` 直接返回 `Dish`
  - `GET /dish/list` 直接返回 `List<Dish>`
  - `POST /dish/add` / `PUT /dish/update` / `DELETE /dish/delete/{id}` 返回纯文本
  - `GET /category/list` 返回 `ResponseEntity<Result<List<Category>>>`
- `memberwallet/recharge` 和 `order/pay` 都是 `POST`，但参数走 Query，不是 JSON body
- `dish/add`、`dish/update` 必须用 `multipart/form-data`
- 顾客注册 DTO 里没有 `levelId`，如果前端传了通常会被忽略
- 顾客只能查看 `GET /order/my`，不能直接调用全量订单接口

## 15. 建议联调顺序

1. 登录拿 token
2. 查询菜品、桌台、营业状态
3. 顾客或服务员创建订单
4. 后厨查询订单并更新状态
5. 顾客催餐，后厨/服务员读取提醒
6. 收银或顾客支付
7. 管理员查询支付流水、充值记录、会员数据

