# SperoMind Backend

基于 Spring Boot 3.x + MyBatis Plus + JWT 的企业级后端管理系统，专为 Vben Admin 前端框架设计。

## 📋 项目概述

SperoMind 是一个现代化的企业级后端管理系统，采用多模块 Maven 项目结构，提供了完整的用户认证、权限管理、系统监控等功能。项目严格按照里程碑目标开发，确保与 Vben Admin 前端框架的完美集成。

## 🏗️ 项目结构

```
mind-core/
├── speromind-common/          # 通用基础层
│   ├── model/                 # 统一响应、基础实体
│   ├── enums/                 # 枚举类
│   ├── exception/             # 异常处理
│   ├── config/                # 配置类
│   └── utils/                 # 工具类
├── speromind-api/             # API契约层
│   ├── dto/                   # 数据传输对象
│   └── vo/                    # 视图对象
├── speromind-system/          # 系统管理核心
│   ├── entity/                # 实体类
│   ├── mapper/                # 数据访问层
│   └── service/               # 业务逻辑层
├── speromind-auth/            # 安全认证核心
│   ├── config/                # 安全配置
│   ├── service/               # 认证服务
│   ├── security/              # 安全组件
│   └── utils/                 # JWT工具
├── speromind-server/          # 应用启动层
│   ├── controller/            # REST控制器
│   ├── config/                # 应用配置
│   └── resources/             # 配置文件
├── docker/                    # Docker配置
│   ├── mysql/                 # MySQL配置
│   └── nginx/                 # Nginx配置
├── pom.xml                    # 父POM
├── Dockerfile                 # Docker镜像构建
├── docker-compose.yml         # Docker编排
└── README.md                  # 项目文档
```

## 🚀 技术栈

### 核心框架
- **Spring Boot 3.x** - 应用框架
- **Spring Security** - 安全框架
- **MyBatis Plus** - ORM框架
- **MySQL 8.0** - 关系型数据库
- **Redis** - 缓存数据库

### 安全认证
- **JWT (RS256)** - 无状态认证
- **Spring Security** - 权限控制
- **BCrypt** - 密码加密
- **Redis黑名单** - 令牌管理

### 工具库
- **MapStruct** - 对象映射
- **Lombok** - 代码简化
- **Hutool** - 工具类库
- **Fastjson2** - JSON处理
- **Druid** - 数据库连接池

### 文档监控
- **SpringDoc OpenAPI** - API文档
- **Actuator** - 应用监控
- **Prometheus** - 指标收集
- **Flyway** - 数据库迁移

### 容器化
- **Docker** - 容器化部署
- **Docker Compose** - 服务编排
- **Nginx** - 反向代理

## 📦 快速开始

### 环境要求

- JDK 21+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- Docker (可选)

### 本地开发

1. **克隆项目**
```bash
git clone <repository-url>
cd mind-core
```

2. **配置数据库**
```bash
# 创建数据库
CREATE DATABASE speromind_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **修改配置**
```yaml
# speromind-server/src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/speromind_dev
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
```

4. **构建运行**
```bash
# 编译项目
mvn clean compile

# 启动应用
mvn spring-boot:run -pl speromind-server
```

5. **访问应用**
- API文档: http://localhost:8080/swagger-ui.html
- 健康检查: http://localhost:8080/actuator/health
- 默认账号: admin / admin123

### Docker部署

1. **开发环境**
```bash
# 启动开发环境
docker-compose -f docker-compose.dev.yml up -d
```

2. **生产环境**
```bash
# 构建镜像
docker build -t speromind:latest .

# 启动服务
docker-compose up -d
```

## 🔐 API接口

### 认证接口
```bash
# 用户登录
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123",
  "captcha": "123456",
  "captchaKey": "uuid"
}

# 用户登出
POST /api/v1/auth/logout
Authorization: Bearer <token>

# 刷新令牌
POST /api/v1/auth/refresh?refreshToken=<refresh_token>

# 获取验证码
GET /api/v1/auth/captcha
```

### 用户接口
```bash
# 获取当前用户信息
GET /api/v1/user/info
Authorization: Bearer <token>

# 分页查询用户列表
GET /api/v1/user/list?pageNo=1&pageSize=10&username=admin
Authorization: Bearer <token>

# 创建用户
POST /api/v1/user
Authorization: Bearer <token>
Content-Type: application/json

{
  "username": "test",
  "password": "123456",
  "nickname": "测试用户",
  "email": "test@example.com"
}
```

### 角色接口
```bash
# 查询角色列表
GET /api/v1/role/list
Authorization: Bearer <token>

# 创建角色
POST /api/v1/role
Authorization: Bearer <token>
Content-Type: application/json

{
  "roleCode": "TEST",
  "roleName": "测试角色",
  "description": "测试角色描述"
}
```

### 菜单接口
```bash
# 获取菜单树
GET /api/v1/menu/tree
Authorization: Bearer <token>

# 获取用户菜单树
GET /api/v1/menu/user-tree
Authorization: Bearer <token>
```

## 🎯 核心功能

### 1. 统一响应格式
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    // 响应数据
  }
}
```

### 2. 分页查询
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

### 3. JWT认证
- 访问令牌有效期：2小时
- 刷新令牌有效期：7天
- 支持令牌黑名单机制
- 自动令牌刷新

### 4. 权限控制
- 基于RBAC的权限模型
- 支持菜单级和按钮级权限控制
- 数据权限过滤
- 接口权限注解

### 5. 系统监控
- 应用健康检查
- 性能指标监控
- 日志链路追踪
- 数据库连接池监控

## 📊 数据库设计

### 核心表结构
- `sys_user` - 用户表
- `sys_role` - 角色表
- `sys_menu` - 菜单表
- `sys_dept` - 部门表
- `sys_position` - 岗位表
- `sys_user_role` - 用户角色关联表
- `sys_role_menu` - 角色菜单关联表

### 数据库迁移
项目使用Flyway进行数据库版本管理，迁移脚本位于：
```
speromind-server/src/main/resources/db/migration/
```

## 🔧 配置说明

### 应用配置
```yaml
# application.yml
spring:
  profiles:
    active: dev  # 环境配置
  
jwt:
  secret: your-secret-key
  access-token-expiration: 7200  # 访问令牌过期时间
  refresh-token-expiration: 604800  # 刷新令牌过期时间
```

### 安全配置
- 支持CORS跨域
- JWT无状态认证
- 接口权限控制
- 密码加密存储

## 🧪 测试

### 单元测试
```bash
# 运行单元测试
mvn test

# 运行集成测试
mvn verify
```

### API测试
项目提供完整的API文档，可通过Swagger UI进行在线测试。

## 📈 性能优化

### 数据库优化
- 索引优化
- 查询优化
- 连接池配置

### 缓存策略
- Redis缓存
- 本地缓存
- 查询结果缓存

### JVM优化
```bash
# 生产环境JVM参数
-Xms2g -Xmx2g
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200
```

## 🚀 部署指南

### 传统部署
```bash
# 打包应用
mvn clean package -Pprod

# 运行应用
java -jar speromind-server/target/speromind-server-1.0.0-SNAPSHOT.jar
```

### Docker部署
```bash
# 构建镜像
docker build -t speromind:latest .

# 运行容器
docker run -d -p 8080:8080 speromind:latest
```

### Kubernetes部署
```yaml
# k8s-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: speromind
spec:
  replicas: 3
  selector:
    matchLabels:
      app: speromind
  template:
    metadata:
      labels:
        app: speromind
    spec:
      containers:
      - name: speromind
        image: speromind:latest
        ports:
        - containerPort: 8080
```

## 🤝 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 📞 联系我们

- 项目主页: [GitHub Repository]
- 问题反馈: [GitHub Issues]
- 邮箱: support@speromind.com

## 🙏 致谢

感谢以下开源项目的支持：
- [Spring Boot](https://spring.io/projects/spring-boot)
- [MyBatis Plus](https://baomidou.com/)
- [Vben Admin](https://github.com/vbenjs/vue-vben-admin)
- [Spring Security](https://spring.io/projects/spring-security)
