# Vben Admin Mock 接口替换指南

本指南详细说明如何将 Vben Admin 前端项目中的 mock 接口替换为 SperoMind 后端真实接口。

## 📋 目录

- [环境准备](#环境准备)
- [接口映射表](#接口映射表)
- [配置文件修改](#配置文件修改)
- [API 接口替换](#api-接口替换)
- [类型定义适配](#类型定义适配)
- [认证集成](#认证集成)
- [错误处理](#错误处理)
- [测试验证](#测试验证)

## 🔧 环境准备

### 1. 启动后端服务

```bash
# 方式一：本地开发环境
cd mind-core
mvn spring-boot:run -pl speromind-server

# 方式二：Docker 环境
cd mind-core
docker-compose -f docker-compose.dev.yml up -d
```

### 2. 验证服务可用性

```bash
# 检查健康状态
curl http://localhost:8080/actuator/health

# 检查 API 文档
curl http://localhost:8080/v3/api-docs
```

## 🗺️ 接口映射表

### 认证相关接口

| Vben Mock 路径 | SperoMind 路径 | 方法 | 说明 |
|----------------|-----------------|------|------|
| `/api/auth/login` | `/api/v1/auth/login` | POST | 用户登录 |
| `/api/auth/logout` | `/api/v1/auth/logout` | POST | 用户登出 |
| `/api/auth/refresh-token` | `/api/v1/auth/refresh` | POST | 刷新令牌 |
| `/api/auth/get-captcha` | `/api/v1/auth/captcha` | GET | 获取验证码 |
| `/api/auth/get-user-info` | `/api/v1/auth/user-info` | GET | 获取用户信息 |

### 用户管理接口

| Vben Mock 路径 | SperoMind 路径 | 方法 | 说明 |
|----------------|-----------------|------|------|
| `/api/system/user/page` | `/api/v1/user/list` | GET | 分页查询用户 |
| `/api/system/user/create` | `/api/v1/user` | POST | 创建用户 |
| `/api/system/user/update` | `/api/v1/user` | PUT | 更新用户 |
| `/api/system/user/delete` | `/api/v1/user/{id}` | DELETE | 删除用户 |
| `/api/system/user/detail` | `/api/v1/user/{id}` | GET | 获取用户详情 |
| `/api/system/user/change-status` | `/api/v1/user/{id}/status` | PUT | 修改用户状态 |
| `/api/system/user/reset-password` | `/api/v1/user/{id}/password` | PUT | 重置密码 |

### 角色管理接口

| Vben Mock 路径 | SperoMind 路径 | 方法 | 说明 |
|----------------|-----------------|------|------|
| `/api/system/role/list` | `/api/v1/role/list` | GET | 查询角色列表 |
| `/api/system/role/create` | `/api/v1/role` | POST | 创建角色 |
| `/api/system/role/update` | `/api/v1/role` | PUT | 更新角色 |
| `/api/system/role/delete` | `/api/v1/role/{id}` | DELETE | 删除角色 |
| `/api/system/role/detail` | `/api/v1/role/{id}` | GET | 获取角色详情 |
| `/api/system/role/assign-menu` | `/api/v1/role/{id}/menus` | PUT | 分配菜单权限 |

### 菜单管理接口

| Vben Mock 路径 | SperoMind 路径 | 方法 | 说明 |
|----------------|-----------------|------|------|
| `/api/system/menu/tree` | `/api/v1/menu/tree` | GET | 获取菜单树 |
| `/api/system/menu/user-tree` | `/api/v1/menu/user-tree` | GET | 获取用户菜单树 |
| `/api/system/menu/create` | `/api/v1/menu` | POST | 创建菜单 |
| `/api/system/menu/update` | `/api/v1/menu` | PUT | 更新菜单 |
| `/api/system/menu/delete` | `/api/v1/menu/{id}` | DELETE | 删除菜单 |
| `/api/system/menu/detail` | `/api/v1/menu/{id}` | GET | 获取菜单详情 |

## ⚙️ 配置文件修改

### 1. 修改 Vite 配置

```typescript
// vite.config.ts
export default defineConfig({
  server: {
    proxy: {
      // 将 /api 代理到后端服务
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '/api/v1')
      }
    }
  }
})
```

### 2. 修改环境变量

```typescript
// .env.development
VITE_GLOB_API_URL=/api
VITE_GLOB_API_URL_PREFIX=/api/v1

// .env.production
VITE_GLOB_API_URL=https://your-domain.com/api
VITE_GLOB_API_URL_PREFIX=/api/v1
```

### 3. 更新 API 基础配置

```typescript
// src/api/request.ts
import { createAxios } from '@vben/utils'

const axios = createAxios({
  baseURL: import.meta.env.VITE_GLOB_API_URL,
  timeout: 30000,
  // 添加请求拦截器处理认证
  interceptors: {
    requestInterceptors: [
      (config) => {
        const token = getToken()
        if (token) {
          config.headers.Authorization = `Bearer ${token}`
        }
        return config
      }
    ],
    responseInterceptors: [
      (response) => {
        // 处理统一响应格式
        const { data } = response
        if (data.code === 200) {
          return data.data
        } else {
          throw new Error(data.message)
        }
      }
    ]
  }
})
```

## 🔌 API 接口替换

### 1. 认证接口

```typescript
// src/api/auth.ts
import { requestClient } from '#/api/request'

export interface LoginParams {
  username: string
  password: string
  captcha?: string
  captchaKey?: string
}

export interface LoginResult {
  accessToken: string
  refreshToken: string
  expiresIn: number
}

export interface UserInfo {
  userId: string
  username: string
  nickname: string
  avatar?: string
  email?: string
  phone?: string
  roles: string[]
  permCodes: string[]
}

// 登录
export async function loginApi(params: LoginParams): Promise<LoginResult> {
  return requestClient.post('/auth/login', params)
}

// 登出
export async function logoutApi(): Promise<void> {
  return requestClient.post('/auth/logout')
}

// 刷新令牌
export async function refreshTokenApi(refreshToken: string): Promise<LoginResult> {
  return requestClient.post('/auth/refresh', null, {
    params: { refreshToken }
  })
}

// 获取验证码
export async function getCaptchaApi(captchaKey: string): Promise<string> {
  return requestClient.get('/auth/captcha', {
    params: { captchaKey }
  })
}

// 获取用户信息
export async function getUserInfoApi(): Promise<UserInfo> {
  return requestClient.get('/auth/user-info')
}
```

### 2. 用户管理接口

```typescript
// src/api/system/user.ts
import { requestClient } from '#/api/request'

export interface UserPageParams {
  pageNo: number
  pageSize: number
  username?: string
  nickname?: string
  email?: string
  phone?: string
  status?: number
  deptId?: number
  positionId?: number
}

export interface UserCreateParams {
  username: string
  password: string
  nickname: string
  email?: string
  phone?: string
  sex?: number
  deptId?: number
  positionId?: number
  roleIds: number[]
}

export interface UserUpdateParams {
  id: number
  username?: string
  nickname?: string
  email?: string
  phone?: string
  sex?: number
  deptId?: number
  positionId?: number
  roleIds?: number[]
}

// 分页查询用户
export async function getUserPageApi(params: UserPageParams) {
  return requestClient.get('/user/list', { params })
}

// 创建用户
export async function createUserApi(params: UserCreateParams) {
  return requestClient.post('/user', params)
}

// 更新用户
export async function updateUserApi(params: UserUpdateParams) {
  return requestClient.put('/user', params)
}

// 删除用户
export async function deleteUserApi(id: number) {
  return requestClient.delete(`/user/${id}`)
}

// 获取用户详情
export async function getUserDetailApi(id: number) {
  return requestClient.get(`/user/${id}`)
}

// 修改用户状态
export async function changeUserStatusApi(id: number, status: number) {
  return requestClient.put(`/user/${id}/status`, null, {
    params: { status }
  })
}

// 重置用户密码
export async function resetUserPasswordApi(id: number, password: string) {
  return requestClient.put(`/user/${id}/password`, null, {
    params: { password }
  })
}
```

### 3. 角色管理接口

```typescript
// src/api/system/role.ts
import { requestClient } from '#/api/request'

export interface RoleCreateParams {
  roleCode: string
  roleName: string
  description?: string
  orderNum?: number
}

export interface RoleUpdateParams extends RoleCreateParams {
  id: number
  status?: number
}

// 查询角色列表
export async function getRoleListApi() {
  return requestClient.get('/role/list')
}

// 查询启用角色列表
export async function getEnabledRoleListApi() {
  return requestClient.get('/role/enabled')
}

// 创建角色
export async function createRoleApi(params: RoleCreateParams) {
  return requestClient.post('/role', params)
}

// 更新角色
export async function updateRoleApi(params: RoleUpdateParams) {
  return requestClient.put('/role', params)
}

// 删除角色
export async function deleteRoleApi(id: number) {
  return requestClient.delete(`/role/${id}`)
}

// 获取角色详情
export async function getRoleDetailApi(id: number) {
  return requestClient.get(`/role/${id}`)
}

// 分配角色菜单权限
export async function assignRoleMenusApi(id: number, menuIds: number[]) {
  return requestClient.put(`/role/${id}/menus`, menuIds)
}

// 获取角色菜单权限
export async function getRoleMenusApi(id: number) {
  return requestClient.get(`/role/${id}/menus`)
}
```

### 4. 菜单管理接口

```typescript
// src/api/system/menu.ts
import { requestClient } from '#/api/request'

export interface MenuCreateParams {
  parentId: number
  name: string
  path?: string
  component?: string
  redirect?: string
  menuType: number
  permissionCode?: string
  icon?: string
  title?: string
  orderNo?: number
  hideMenu?: boolean
  ignoreKeepAlive?: boolean
  affix?: boolean
}

export interface MenuUpdateParams extends MenuCreateParams {
  id: number
  status?: number
}

// 获取菜单树
export async function getMenuTreeApi() {
  return requestClient.get('/menu/tree')
}

// 获取用户菜单树
export async function getUserMenuTreeApi() {
  return requestClient.get('/menu/user-tree')
}

// 创建菜单
export async function createMenuApi(params: MenuCreateParams) {
  return requestClient.post('/menu', params)
}

// 更新菜单
export async function updateMenuApi(params: MenuUpdateParams) {
  return requestClient.put('/menu', params)
}

// 删除菜单
export async function deleteMenuApi(id: number) {
  return requestClient.delete(`/menu/${id}`)
}

// 获取菜单详情
export async function getMenuDetailApi(id: number) {
  return requestClient.get(`/menu/${id}`)
}

// 获取按钮权限列表
export async function getButtonPermissionsApi() {
  return requestClient.get('/menu/buttons')
}
```

## 🎨 类型定义适配

### 1. 用户相关类型

```typescript
// src/types/api/user.ts
export interface UserItem {
  id: string
  username: string
  nickname: string
  avatar?: string
  email?: string
  phone?: string
  sex: number
  deptId?: number
  positionId?: number
  status: number
  lastLoginTime?: string
  lastLoginIp?: string
  createTime: string
  updateTime: string
  roles?: RoleItem[]
}

export interface RoleItem {
  id: string
  roleCode: string
  roleName: string
  description?: string
  orderNum: number
  status: number
  createTime: string
}

export interface DeptItem {
  id: string
  parentId: string
  name: string
  code?: string
  orderNum: number
  leader?: string
  phone?: string
  email?: string
  status: number
}

export interface PositionItem {
  id: string
  name: string
  code?: string
  orderNum: number
  status: number
}
```

### 2. 菜单相关类型

```typescript
// src/types/api/menu.ts
export interface MenuItem {
  id: string
  parentId: string
  name: string
  path?: string
  component?: string
  redirect?: string
  menuType: number
  permissionCode?: string
  icon?: string
  title?: string
  orderNo: number
  hideMenu: boolean
  ignoreKeepAlive: boolean
  affix: boolean
  status: number
  children?: MenuItem[]
  meta?: {
    title: string
    icon?: string
    orderNo: number
    hideMenu: boolean
    ignoreKeepAlive: boolean
    affix: boolean
    permissionCode?: string
  }
}
```

## 🔐 认证集成

### 1. 更新认证状态管理

```typescript
// src/store/modules/auth.ts
import { defineStore } from 'pinia'
import { loginApi, logoutApi, refreshTokenApi, getUserInfoApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: '',
    refreshToken: '',
    userInfo: null as UserInfo | null,
    roleRouters: [],
    perms: []
  }),
  
  actions: {
    async login(params: LoginParams) {
      try {
        const result = await loginApi(params)
        this.token = result.accessToken
        this.refreshToken = result.refreshToken
        
        // 设置令牌到本地存储
        setToken(result.accessToken)
        setRefreshToken(result.refreshToken)
        
        return true
      } catch (error) {
        return false
      }
    },
    
    async logout() {
      try {
        await logoutApi()
      } finally {
        this.token = ''
        this.refreshToken = ''
        this.userInfo = null
        clearToken()
        clearRefreshToken()
      }
    },
    
    async getUserInfo() {
      try {
        const userInfo = await getUserInfoApi()
        this.userInfo = userInfo
        this.perms = userInfo.permCodes
        return userInfo
      } catch (error) {
        throw error
      }
    },
    
    async refreshToken() {
      try {
        const result = await refreshTokenApi(this.refreshToken)
        this.token = result.accessToken
        this.refreshToken = result.refreshToken
        setToken(result.accessToken)
        setRefreshToken(result.refreshToken)
        return true
      } catch (error) {
        await this.logout()
        return false
      }
    }
  }
})
```

### 2. 更新路由守卫

```typescript
// src/router/guard/index.ts
router.beforeEach(async (to, from, next) => {
  const authStore = useAuthStore()
  const token = getToken()
  
  if (token) {
    if (!authStore.userInfo) {
      try {
        await authStore.getUserInfo()
        // 动态生成路由
        const { generateRoutes } = usePermissionStore()
        const routes = await generateRoutes()
        routes.forEach(route => {
          router.addRoute(route)
        })
        next({ ...to, replace: true })
      } catch (error) {
        await authStore.logout()
        next('/login')
      }
    } else {
      next()
    }
  } else {
    if (to.meta.requiresAuth) {
      next('/login')
    } else {
      next()
    }
  }
})
```

## ⚠️ 错误处理

### 1. 统一错误处理

```typescript
// src/utils/error-handler.ts
export function handleApiError(error: any) {
  if (error.response) {
    const { status, data } = error.response
    
    switch (status) {
      case 401:
        // 令牌过期或无效
        const authStore = useAuthStore()
        authStore.logout()
        router.push('/login')
        break
      case 403:
        // 权限不足
        message.error('权限不足')
        break
      case 404:
        // 资源不存在
        message.error('请求的资源不存在')
        break
      case 500:
        // 服务器错误
        message.error('服务器内部错误')
        break
      default:
        message.error(data?.message || '请求失败')
    }
  } else {
    message.error('网络错误')
  }
}
```

### 2. 请求拦截器错误处理

```typescript
// src/api/request.ts
interceptors: {
  responseInterceptors: [
    (response) => {
      const { data } = response
      if (data.code === 200) {
        return data.data
      } else {
        throw new Error(data.message || '请求失败')
      }
    },
    (error) => {
      handleApiError(error)
      return Promise.reject(error)
    }
  ]
}
```

## 🧪 测试验证

### 1. 功能测试清单

- [ ] 用户登录功能
- [ ] 用户登出功能
- [ ] 令牌刷新功能
- [ ] 验证码生成和验证
- [ ] 用户信息获取
- [ ] 用户分页查询
- [ ] 用户创建、更新、删除
- [ ] 角色管理功能
- [ ] 菜单管理功能
- [ ] 权限控制功能

### 2. 测试步骤

```bash
# 1. 启动后端服务
cd mind-core
mvn spring-boot:run -pl speromind-server

# 2. 启动前端开发服务器
cd vben-admin
pnpm dev

# 3. 访问应用
# 浏览器打开 http://localhost:5173

# 4. 执行测试
# 使用默认账号登录：admin / admin123
# 逐项测试各个功能模块
```

### 3. API 测试

```bash
# 使用 curl 测试接口
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

curl -X GET http://localhost:8080/api/v1/user/list \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## 📝 注意事项

1. **跨域配置**：确保后端 CORS 配置允许前端域名访问
2. **令牌管理**：前端需要妥善管理访问令牌和刷新令牌
3. **错误处理**：统一的错误处理机制提升用户体验
4. **类型安全**：TypeScript 类型定义确保代码质量
5. **环境配置**：不同环境使用不同的 API 基础地址
6. **性能优化**：合理使用缓存和请求拦截
7. **安全考虑**：敏感信息不要存储在前端

## 🎯 完成标准

完成替换后，应该满足以下标准：

- ✅ 所有 mock 接口已替换为真实 API 调用
- ✅ 用户认证流程正常工作
- ✅ 权限控制机制生效
- ✅ 错误处理友好且统一
- ✅ 类型定义完整且准确
- ✅ 代码结构清晰且可维护
- ✅ 性能表现良好
- ✅ 安全性符合要求

通过以上步骤，您就可以成功将 Vben Admin 的 mock 接口替换为 SperoMind 后端的真实接口，实现完整的前后端集成。
