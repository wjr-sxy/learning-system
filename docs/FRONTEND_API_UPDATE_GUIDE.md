# 前端API更新指南

## 概述
由于后端进行了安全优化，所有需要用户ID的接口现在都从JWT令牌中自动获取，前端需要相应更新API调用方式。

---

## 🔄 需要更新的API

### 1. 打卡相关API ✅ 已更新

**文件**: `frontend/src/api/checkin.ts`

```typescript
// ❌ 旧方式
export const getCheckinStatus = (userId: number) => {
  return request.get('/checkin/status', { params: { userId } })
}

export const dailyCheckin = (userId: number) => {
  return request.post('/checkin/daily', { userId })
}

// ✅ 新方式
export const getCheckinStatus = () => {
  return request.get('/checkin/status')
}

export const dailyCheckin = () => {
  return request.post('/checkin/daily')
}
```

**状态**: ✅ 已完成

---

### 2. 积分相关API ⏳ 待更新

**文件**: `frontend/src/api/points.ts`

```typescript
// ❌ 旧方式
export const getPointsLog = (userId: number) => {
  return request.get('/points/log', { params: { userId } })
}

export const getPointsTrend = (userId: number, days: number = 7) => {
  return request.get('/points/trend', { params: { userId, days } })
}

// ✅ 新方式
export const getPointsLog = () => {
  return request.get('/points/log')
}

export const getPointsTrend = (days: number = 7) => {
  return request.get('/points/trend', { params: { days } })
}
```

---

### 3. 用户相关API ⏳ 待更新

**文件**: `frontend/src/api/user.ts`

```typescript
// ❌ 旧方式
export const updateProfile = (data: any) => {
  return request.put('/user/profile', data) // data包含id字段
}

export const updatePassword = (userId: number, oldPassword: string, newPassword: string) => {
  return request.put('/user/password', { id: userId, oldPassword, newPassword })
}

export const getLoginLogs = (userId: number) => {
  return request.get('/user/login-logs', { params: { userId } })
}

export const getOperationLogs = (userId: number, params: any) => {
  return request.get('/user/operation-logs', { params: { userId, ...params } })
}

export const equipDecoration = (userId: number, productId: number, type: string) => {
  return request.post('/user/equip', { userId, productId, type })
}

export const wearDecoration = (userId: number, imageUrl: string) => {
  return request.post('/user/wearDecoration', { userId, imageUrl })
}

// ✅ 新方式
export const updateProfile = (data: any) => {
  // 移除id字段，后端从JWT获取
  const { id, ...profileData } = data
  return request.put('/user/profile', profileData)
}

export const updatePassword = (oldPassword: string, newPassword: string) => {
  return request.put('/user/password', { oldPassword, newPassword })
}

export const getLoginLogs = () => {
  return request.get('/user/login-logs')
}

export const getOperationLogs = (params: any) => {
  // 移除userId参数
  const { userId, ...otherParams } = params
  return request.get('/user/operation-logs', { params: otherParams })
}

export const equipDecoration = (productId: number, type: string) => {
  return request.post('/user/equip', { productId, type })
}

export const wearDecoration = (imageUrl: string) => {
  return request.post('/user/wearDecoration', { imageUrl })
}
```

---

## 📝 更新步骤

### 步骤1: 更新API文件

1. 打开 `frontend/src/api/points.ts`
2. 移除所有 `userId` 参数
3. 保存文件

```bash
# 在frontend目录下
code src/api/points.ts
```

### 步骤2: 更新API文件

1. 打开 `frontend/src/api/user.ts`
2. 移除所有 `userId` 参数
3. 保存文件

```bash
code src/api/user.ts
```

### 步骤3: 更新组件调用

查找并更新所有调用这些API的组件：

```bash
# 搜索使用这些API的地方
cd frontend/src
grep -r "getPointsLog" .
grep -r "updateProfile" .
grep -r "equipDecoration" .
```

### 步骤4: 测试验证

1. 启动前端开发服务器
2. 测试所有更新的功能
3. 检查浏览器控制台是否有错误

---

## 🔍 常见问题

### Q1: 为什么要移除userId参数？

**A**: 为了安全性。之前的方式允许用户在请求中传递任意userId，可能导致权限绕过。现在后端从JWT令牌中获取用户ID，确保用户只能操作自己的数据。

### Q2: 如果我忘记更新某个API调用会怎样？

**A**: 后端会忽略请求中的userId参数，使用JWT中的用户ID。但为了代码清晰和避免混淆，建议全部更新。

### Q3: 管理员查看其他用户数据怎么办？

**A**: 管理员接口使用不同的路由（如 `/api/admin/users/:userId`），这些接口保持原有的参数传递方式。

---

## 📋 更新检查清单

### API文件更新
- [x] `checkin.ts` - 打卡相关
- [ ] `points.ts` - 积分相关
- [ ] `user.ts` - 用户相关

### 组件更新
- [x] `Dashboard.vue` - 打卡功能
- [ ] `PointsCenter.vue` - 积分中心
- [ ] `UserInfo.vue` - 用户信息
- [ ] `Security.vue` - 安全设置
- [ ] `Logs.vue` - 日志查询
- [ ] `Decorations.vue` - 装饰品管理

### 测试验证
- [ ] 打卡功能测试
- [ ] 补卡功能测试
- [ ] 积分查询测试
- [ ] 个人资料更新测试
- [ ] 密码修改测试
- [ ] 装饰品佩戴测试
- [ ] 日志查询测试

---

## 🎯 完整示例

### 示例1: 积分中心页面更新

**文件**: `frontend/src/views/PointsCenter.vue`

```typescript
// ❌ 旧代码
import { getPointsLog, getPointsTrend } from '@/api/points'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const loadData = async () => {
  const logs = await getPointsLog(userStore.user.id)
  const trend = await getPointsTrend(userStore.user.id, 7)
}

// ✅ 新代码
import { getPointsLog, getPointsTrend } from '@/api/points'

const loadData = async () => {
  const logs = await getPointsLog()
  const trend = await getPointsTrend(7)
}
```

### 示例2: 用户信息页面更新

**文件**: `frontend/src/views/profile/UserInfo.vue`

```typescript
// ❌ 旧代码
import { updateProfile } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const handleSubmit = async () => {
  await updateProfile({
    id: userStore.user.id,
    email: form.email,
    fullName: form.fullName
  })
}

// ✅ 新代码
import { updateProfile } from '@/api/user'

const handleSubmit = async () => {
  await updateProfile({
    email: form.email,
    fullName: form.fullName
  })
}
```

### 示例3: 装饰品页面更新

**文件**: `frontend/src/views/profile/Decorations.vue`

```typescript
// ❌ 旧代码
import { equipDecoration, wearDecoration } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const handleEquip = async (productId: number, type: string) => {
  await equipDecoration(userStore.user.id, productId, type)
}

const handleWear = async (imageUrl: string) => {
  await wearDecoration(userStore.user.id, imageUrl)
}

// ✅ 新代码
import { equipDecoration, wearDecoration } from '@/api/user'

const handleEquip = async (productId: number, type: string) => {
  await equipDecoration(productId, type)
}

const handleWear = async (imageUrl: string) => {
  await wearDecoration(imageUrl)
}
```

---

## 🚀 批量更新脚本

如果你想快速更新所有API调用，可以使用以下脚本：

```bash
#!/bin/bash
# update-api-calls.sh

cd frontend/src

# 更新getPointsLog调用
find . -name "*.vue" -o -name "*.ts" | xargs sed -i 's/getPointsLog(userStore\.user\.id)/getPointsLog()/g'
find . -name "*.vue" -o -name "*.ts" | xargs sed -i 's/getPointsLog(user\.id)/getPointsLog()/g'

# 更新getPointsTrend调用
find . -name "*.vue" -o -name "*.ts" | xargs sed -i 's/getPointsTrend(userStore\.user\.id,/getPointsTrend(/g'
find . -name "*.vue" -o -name "*.ts" | xargs sed -i 's/getPointsTrend(user\.id,/getPointsTrend(/g'

echo "API调用已更新，请手动检查并测试"
```

**注意**: 使用脚本前请先备份代码！

---

## 📞 需要帮助？

如果在更新过程中遇到问题：

1. 查看浏览器控制台错误信息
2. 检查网络请求的参数是否正确
3. 确认JWT令牌是否有效
4. 参考本文档的示例代码

---

**文档版本**: v1.0  
**更新时间**: 2024-12-31  
**适用版本**: 后端 v2.0+
