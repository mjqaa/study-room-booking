# 校园自习室座位预约系统 - 后端

基于Spring Boot 3.2.0 + MyBatis-Plus + JWT的校园自习室座位预约系统后端服务。

## 🚀 项目特性

- **用户管理**：学生注册登录、个人信息管理、信用分系统
- **自习室管理**：自习室信息维护、座位分类管理、状态实时更新
- **预约管理**：在线座位预约、二维码签到、自动释放机制
- **信用体系**：信用分管理、约束机制、信用记录追踪
- **数据统计**：使用率统计、高峰时段分析、数据可视化

## 📋 技术栈

- **框架**：Spring Boot 3.2.0
- **数据库**：MySQL 8.0
- **ORM**：MyBatis-Plus 3.5.5
- **认证**：JWT (jsonwebtoken)
- **工具库**：Hutool 5.8.23, Lombok
- **二维码**：Google ZXing
- **构建工具**：Maven 3.6+
- **JDK版本**：Java 21

## 🏗️ 项目结构

```
src/main/java/com/xiaou/studyroom/
├── StudyRoomApplication.java          # 启动类
├── config/                           # 配置类
│   ├── CorsConfig.java               # 跨域配置
│   ├── MybatisPlusConfig.java        # MyBatis-Plus配置
│   └── WebConfig.java               # Web配置
├── controller/                       # 控制器层
│   └── UserController.java           # 用户接口
├── service/                          # 服务层
│   ├── UserService.java              # 用户服务接口
│   └── impl/
│       └── UserServiceImpl.java      # 用户服务实现
├── mapper/                           # 数据访问层
│   ├── UserMapper.java               # 用户Mapper
│   ├── StudyRoomMapper.java          # 自习室Mapper
│   ├── SeatMapper.java               # 座位Mapper
│   ├── ReservationMapper.java        # 预约记录Mapper
│   ├── CreditRecordMapper.java       # 信用记录Mapper
│   ├── UsageStatisticsMapper.java    # 使用统计Mapper
│   └── SystemConfigMapper.java       # 系统配置Mapper
├── entity/                           # 实体类
│   ├── User.java                     # 用户实体
│   ├── StudyRoom.java               # 自习室实体
│   ├── Seat.java                     # 座位实体
│   ├── Reservation.java             # 预约记录实体
│   ├── CreditRecord.java            # 信用记录实体
│   ├── UsageStatistics.java         # 使用统计实体
│   └── SystemConfig.java            # 系统配置实体
├── common/                           # 通用类
│   └── Result.java                   # 统一响应结果
├── interceptor/                       # 拦截器
│   └── JwtInterceptor.java           # JWT拦截器
└── utils/                            # 工具类
    ├── JwtUtil.java                  # JWT工具类
    └── QRCodeUtil.java               # 二维码工具类
```

## 🗄️ 数据库设计

项目包含7张核心表：

1. **user** - 用户表（存储用户基本信息、信用分等）
2. **study\_room** - 自习室表（自习室信息、开放时间等）
3. **seat** - 座位表（座位信息、类型、状态、坐标等）
4. **reservation** - 预约记录表（预约信息、签到时间、状态等）
5. **credit\_record** - 信用记录表（信用分变动记录）
6. **usage\_statistics** - 使用统计表（自习室使用率统计）
7. **system\_config** - 系统配置表（系统参数配置）

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 安装步骤

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd 022-backend
   ```
2. **数据库配置**
   ```sql
   # 创建数据库并导入表结构和初始数据
   mysql -u root -p
   source sql/init.sql
   ```
3. **修改配置**
   编辑 `src/main/resources/application.yml` 中的数据库连接信息：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/study_room?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=GMT%2B8
       username: your_username
       password: your_password
   ```
4. **启动项目**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```
5. **访问接口**
   项目启动后，API访问地址：`http://localhost:8080/api`

## 📚 API文档

### 用户模块 `/api/user`

| 方法   | 路径               | 描述     | 请求参数                                                       |
| ---- | ---------------- | ------ | ---------------------------------------------------------- |
| POST | `/user/login`    | 用户登录   | `{username, password}`                                     |
| POST | `/user/register` | 用户注册   | `{username, password, realName, department, grade, phone}` |
| GET  | `/user/info`     | 获取用户信息 | Header: Authorization                                      |
| PUT  | `/user/update`   | 更新用户信息 | `{realName, department, grade, phone}`                     |
| GET  | `/user/page`     | 获取用户列表 | `current, size, keyword`                                   |

### 自习室模块 `/api/room`

| 方法     | 路径           | 描述      |
| ------ | ------------ | ------- |
| GET    | `/room/list` | 获取自习室列表 |
| GET    | `/room/{id}` | 获取自习室详情 |
| POST   | `/room`      | 创建自习室   |
| PUT    | `/room/{id}` | 更新自习室信息 |
| DELETE | `/room/{id}` | 删除自习室   |

### 座位模块 `/api/seat`

| 方法     | 路径                | 描述     |
| ------ | ----------------- | ------ |
| GET    | `/seat/list`      | 获取座位列表 |
| GET    | `/seat/available` | 获取可用座位 |
| POST   | `/seat`           | 添加座位   |
| PUT    | `/seat/{id}`      | 更新座位信息 |
| DELETE | `/seat/{id}`      | 删除座位   |

### 预约模块 `/api/reservation`

| 方法   | 路径                         | 描述      |
| ---- | -------------------------- | ------- |
| POST | `/reservation`             | 创建预约    |
| GET  | `/reservation/my`          | 我的预约列表  |
| PUT  | `/reservation/{id}/cancel` | 取消预约    |
| POST | `/reservation/checkin`     | 签到核销    |
| GET  | `/reservation/qrcode/{id}` | 获取预约二维码 |

## 🔧 核心功能特性

### JWT认证

- 基于Token的无状态认证
- 自动过期和续期机制
- 统一鉴权拦截器

### 信用体系

- 初始信用分100分
- 动态信用分计算
- 约束机制和限制规则

### 预约规则

- 提前最多2天预约
- 单次最长4小时
- 15分钟签到有效
- 超时自动释放

### 数据统计

- 实时座位使用率
- 高峰时段分析
- 用户行为统计

## 📝 业务规则

### 预约规则

1. 可提前最多2天预约，最少提前1小时
2. 单次预约最长4小时，每天最多8小时
3. 同时只能有一个有效预约
4. 预约开始后15分钟内必须签到

### 信用分规则

1. 初始信用分100分
2. 正常签到使用完毕+2分
3. 超时未签到-5分，提前离开-2分
4. 信用分<60分时限制预约
5. 信用分<30分时暂停预约权限

## 🎯 API响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

- `code`: 状态码（200成功，500失败，401未授权）
- `message`: 响应消息
- `data`: 响应数据

## 🔒 安全机制

- JWT Token认证
- 密码MD5加密存储
- 参数验证和SQL注入防护
- 跨域请求控制

## 🛠️ 开发工具

- **IDE**: IntelliJ IDEA / Eclipse
- **API测试**: Postman / Apifox
- **数据库管理**: MySQL Workbench / Navicat

## ✅ 已完成功能

- [x] 完整的用户管理模块（注册、登录、信息管理）
- [x] 自习室管理模块（增删改查、状态管理）
- [x] 座位管理模块（增删改查、批量操作、状态更新）
- [x] 完整的预约管理模块（预约、取消、签到、结束）
- [x] 二维码生成和验证系统
- [x] 信用记录模块（积分管理、记录查询）
- [x] 数据统计分析模块（使用率、高峰时段、报表）
- [x] 定时任务（超时释放、自动统计）
- [x] JWT认证和拦截器
- [x] 全局异常处理
- [x] 参数校验和数据验证

## 📝 待完成功能

- [ ] WebSocket实时座位状态更新
- [ ] 管理员后台接口
- [ ] 日志记录和审计功能
- [ ] 数据导出功能
- [ ] 邮件/短信通知功能

## 🤝 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 📞 联系方式

如有问题或建议，请通过以下方式联系：

- 项目Issue: [GitHub Issues](https://github.com/your-username/022-backend/issues)
- 邮箱: <your-email@example.com>

***

**注意**: 这是一个校园自习室座位预约系统的后端实现，适合作为毕业设计项目使用。如需在生产环境使用，请确保完善安全机制和性能优化。
