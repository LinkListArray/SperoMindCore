# 🚀 SperoMind 后端核心开发指南（V4 · 里程碑 1：Vben 接口实现）· 整理版

> 目标：以真实接口全面替换 Vue Vben Admin 系统管理模块（用户、菜单、角色）的 Mock 数据，完成前后端联调。

---

## 🎯 里程碑目标：真实接口替换 Vben Mock
- 构建 `mind-core` 多模块骨架
- 提供与 Vben Mock 等价/兼容的接口契约
- 完成登录、用户信息、菜单、用户分页、角色列表等关键点

---

## 🌟 核心理念与技术栈

| 模块 | 要求/规范 | 理念/目的 |
| :--- | :--- | :--- |
| **项目基线** | **Spring Boot 3.x (JDK 21+)** | 追求“新生”和性能，为虚拟线程与现代特性预留 |
| **部署交付** | **Docker 容器化** | 解决客户老旧 JDK 8/11 环境兼容，保证“环境纯净” |
| **认证协议** | **OAuth2.0 Client + JWT** | 预留与客户 IdP 集成接口，统一身份体系 |
| **权限模型** | **RBAC + ABAC 混合** | RBAC 覆盖功能权限，ABAC 预留部门/岗位/数据权限 |
| **持久层** | **MyBatis-Plus** | 简化 CRUD，为低代码能力打基础 |

---

## 📐 架构与多模块结构（Maven）

**根目录：** `mind-core`（父 POM，`pom` 打包）

| 模块名 | 职责定位 | 核心功能实现要求 | Vben 接口对接重点 |
| :--- | :--- | :--- | :--- |
| **`speromind-common`** | 通用基础层 | 统一响应体、`BaseEntity`（自动填充/逻辑删除）、全局异常处理 | 统一返回结构必须符合 Vben 响应格式 |
| **`speromind-api`** | 契约层 | 系统管理（用户/角色/菜单）DTO/VO | 提供 `ListResultDto`、`PageResultDto` 等结构 |
| **`speromind-system`** | **系统管理核心** | User/Role/Menu/Dept/Position 的 Entity/Mapper/Service | 用户分页、角色查询、菜单树结构等业务逻辑 |
| **`speromind-auth`** | **安全认证核心** | Login/Logout、JWT 颁发与解析、Spring Security 配置 | **实现 `/auth/login`**，成功后返回 Token，用于后续鉴权 |
| **`speromind-server`** | **应用启动层** | Spring Boot 启动类、所有 REST Controller | **直接暴露 Vben 所需 API 路径**（如 `/system/user/list`） |
| **（预留）`speromind-workflow`** | 工作流/低代码地基 | `ProcessDef/ProcessInst/Task/Variable` 接口与表单定义 | 与权限模型映射（候选人=角色/岗位/部门） |

---

## 🧩 接口契约与统一规范（新增）

### 统一响应结构
- 顶层：`code / message / data`
- 约定：`0` 成功；`A01xx` 参数错误；`A03xx` 权限不足；`A04xx` 鉴权失败；`A05xx` 业务冲突；`A09xx` 系统异常

```json
{
  "code": 0,
  "message": "OK",
  "data": {}
}
```

### 分页/列表响应
```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "pageNo": 1,
    "pageSize": 20,
    "total": 132,
    "list": []
  }
}
```

### 命名与字段一致性
- 与 Vben Mock 对齐：`roleCode/roleName`、`permissionCode`、`menuType`、`status` 等
- API 版本：统一前缀 **`/api/v1`**（与前端代理 `/basic-api` 对齐）
- OpenAPI/Swagger：集成 springdoc-openapi 暴露 `/v3/api-docs` 与 `/swagger-ui`，用于对照字段

---

## 🔐 认证与会话管理（speromind-auth）

### 登录与用户信息
- **POST** `/auth/login`：用户名/密码 → 颁发访问令牌
- **GET** `/user/info`：从 JWT 解析用户，返回角色与权限点

**登录响应建议：**
```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "tokenType": "Bearer",
    "accessToken": "<jwt>",
    "expiresIn": 7200,
    "refreshToken": "<jwt-optional>"
  }
}
```

**用户信息响应示例：**
```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "userId": "1",
    "username": "admin",
    "roles": ["admin"],
    "permCodes": [
      "system:user:query",
      "system:user:add",
      "system:role:list"
    ],
    "avatar": "",
    "dept": {"id": "100", "name": "总部"}
  }
}
```

### JWT 与安全要点（新增）
- 签名算法：**RS256**；包含 `exp/iat/nbf/jti/kid`；`leeway` 处理时钟偏移
- 生命周期：`accessToken` 2h，`refreshToken` 7d（可选）；刷新轮换并作废旧令牌
- 登出：Redis 黑名单（按 `jti/exp` 过期）
- CSRF：无状态 API 关闭 CSRF，限制 CORS 来源
- 登录节流/锁定：失败阈值与 IP/账户维度限流；可选验证码
- 权限注解：`@PreAuthorize("hasAuthority('system:user:query')")`
- 缓存：登录后缓存 `roles/permCodes` 到 Redis

---

## 🗃️ 数据模型与持久化（speromind-system）

### 实体要求
- **User**：`username`、`password(BCrypt)`、`status`、`deptId`、`positionId`
- **Role**：`roleCode`（用于权限校验）
- **Menu**：树形结构；包含 `permissionCode(s)`，与路由/按钮权限映射

### MyBatis-Plus 配置（新增）
- 分页插件、逻辑删除字段（`deleted`）
- 自动填充：`createTime/updateTime/createBy/updateBy`
- 乐观锁：`version`
- 统一 ID 策略：Snowflake/ULID/UUID（选一并固化）
- 统一查询规约：`BaseQuery`（分页、排序、时间区间）+ Wrapper 组装工具

### 菜单树响应（示意）
```json
{
  "code": 0,
  "message": "OK",
  "data": [
    {
      "id": "1",
      "parentId": "0",
      "name": "System",
      "path": "/system",
      "component": "LAYOUT",
      "meta": {"title": "系统管理", "icon": "ion:settings-outline", "orderNo": 10},
      "children": [
        {
          "id": "1-1",
          "parentId": "1",
          "name": "User",
          "path": "/system/user",
          "component": "/system/user/index",
          "meta": {"title": "用户管理", "icon": "ant-design:user-outlined", "orderNo": 1}
        }
      ]
    }
  ]
}
```

---

## 🔗 Vben 接口对应关系（speromind-server）

| Vben Mock 接口 | SperoMind Controller | 核心功能 |
| :--- | :--- | :--- |
| `/login` | `AuthController` | 用户登录，返回 Token |
| `/getUserInfo` | `UserController` | 获取当前用户信息及权限列表 |
| `/system/getMenuList` | `MenuController` | 获取树形菜单数据 |
| `/system/user/list` | `UserController` | 用户分页查询，支持模糊搜索 |
| `/system/role/list` | `RoleController` | 角色列表查询（非分页） |

### 参数与约定（新增）
- 分页查询：`pageNo/pageSize/keyword/status/sortField/sortOrder`（`ascend/descend`）
- 鉴权：`Authorization: Bearer <token>`
- 版本与前缀：统一 **`/api/v1`**

---

## 🧪 前端联调与对接要点（新增）
- 代理与 CORS：Vite 代理 `/basic-api` → 后端 `/api/v1`；或开启允许源 `http://localhost:5173`
- 登录成功：持久化 `token/expiresIn/tokenType`；Axios 拦截器附带 `Authorization`
- 401/403：统一跳转与刷新令牌（若实现）
- 菜单字段映射：`id/parentId/name/path/component/redirect/meta{title,icon,orderNo,hideMenu,roles,ignoreKeepAlive,affix}`
- 列表查询：分页与排序参数名一致
- 按钮权限：前端指令与后端 `permCodes` 一一对应

---

## 🛡️ 工程化、运维与可观测性（新增）
- **数据库迁移**：Flyway/Liquibase（建表 + 初始化种子：`admin` 用户/角色/菜单/权限点）
- **配置与密钥**：`dev/test/prod` Profile；外部化配置；JWT 私钥走 KMS/环境变量（不入仓）
- **日志与追踪**：Logback JSON + TraceId；Micrometer + Prometheus/Grafana；OpenTelemetry（可选）
- **健康检查**：`/actuator/health`、就绪/存活探针（K8s）
- **容器化**：多阶段 Dockerfile（编译镜像 + 运行时 JDK 21），非 root，限制 `/actuator` 暴露
- **CI/CD**：JUnit5/MockMvc；Testcontainers（MySQL/Redis）；代码规范（Spotless/Checkstyle）；SCA/依赖漏洞扫描
- **RateLimiter**：Bucket4j/Redis；对登录与热点接口限流

---

## 🧱 样板设施与最佳实践（新增）
- **`MetaObjectHandler`**：自动填充公共字段
- **`@ControllerAdvice`**：参数校验（`MethodArgumentNotValidException`）与业务异常统一返回
- **`SecurityConfig`**：`OncePerRequestFilter` 解析 JWT；放行 `/auth/login`、`/v3/api-docs/**`、`/swagger-ui/**`、`/actuator/health`
- **审计与操作日志**：登录日志、接口审计（脱敏）、异常告警
- **字典/枚举**：统一 `status/sex/menuType`，提供 `/dict/:type` 接口并缓存

---

## ✅ 自检清单（落地可用）

### 合同与契约
- [ ] 所有接口响应均为 `code/message/data`
- [ ] 错误码字典已在网关/前端统一处理
- [ ] `/api/v1` 前缀与前端代理一致
- [ ] Swagger 文档字段与 Mock 完全对齐

### 认证与安全
- [ ] 登录返回 `tokenType/accessToken/expiresIn/(refreshToken)`
- [ ] 访问接口需 `Authorization: Bearer <token>`
- [ ] RS256 密钥与 `kid` 管理，支持轮换
- [ ] Redis 黑名单/刷新令牌策略落地
- [ ] 失败锁定与限流已启用

### 数据与持久化
- [ ] MP 分页/乐观锁/逻辑删除启用
- [ ] `createTime/updateTime/createBy/updateBy` 自动填充
- [ ] ID 策略统一且文档化
- [ ] `MapStruct` 转换 + `Jakarta Validation`
- [ ] Flyway/Liquibase 初始化超管与菜单权限

### 对接与联调
- [ ] `/login`、`/getUserInfo`、`/system/getMenuList`、`/system/user/list`、`/system/role/list` 全量打通
- [ ] 分页/排序/关键字参数名一致
- [ ] 权限点与前端按钮权一致

### 运维与可观测性
- [ ] Actuator 健康检查通过
- [ ] 容器镜像非 root 运行
- [ ] 日志含 TraceId，接入 Prometheus/Grafana

---

## 📦 Dockerfile（多阶段示例）
```dockerfile
# ===== Build stage =====
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -q -DskipTests package

# ===== Runtime stage =====
FROM eclipse-temurin:21-jre
ENV TZ=Asia/Shanghai
WORKDIR /app
COPY --from=build /workspace/speromind-server/target/speromind-server.jar /app/app.jar
USER 1000:1000
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar","--spring.profiles.active=prod"]
```

---

## 📝 约定的分页与查询参数（可直接复用）
- `pageNo`（默认 1）
- `pageSize`（默认 20，上限 200）
- `keyword`（模糊匹配 `username/nickName/phone` 等）
- `status`（启用/禁用）
- `sortField` + `sortOrder`（`ascend/descend`）
- 时间区间：`beginTime/endTime`

---

## 🧭 低代码/工作流地基（预埋）
- 预留 `speromind-workflow` 模块接口（`ProcessDef/ProcessInst/Task/Variable`）
- 表单定义：JSON Schema + 表单数据存储
- 领域事件：用户创建/角色变更事件，支持后续编排
- 权限与流程联动：任务候选人=角色/岗位/部门映射

---

## 🔚 结语
以上整理版已将原始里程碑内容与缺口扫描点合并，开箱可用于落地开发与联调。后续若需要，我可以补充**父 POM、多模块骨架样例、SecurityConfig/异常处理/MetaObjectHandler 样板代码**等可直接复制的模板。

