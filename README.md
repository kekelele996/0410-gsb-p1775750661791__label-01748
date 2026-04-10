# 仓库管理系统

基于 Spring Boot 3 + Vue 3 + Element Plus 的前后端分离仓库管理系统。

## How to Run

### Docker 一键启动（推荐）

```bash
docker-compose up --build -d
```

### 手动启动

1. 创建数据库并执行 `backend/src/main/resources/schema.sql`

2. 启动后端
```bash
cd backend
mvn spring-boot:run
```

3. 启动前端
```bash
cd frontend-admin
npm install
npm run dev
```

## Services

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端管理系统 | http://localhost:8081 | Vue 3 + Element Plus |
| 后端 API | http://localhost:8080 | Spring Boot 3 |
| MySQL | localhost:3306 | 数据库 |

## 测试账号

| 用户名 | 密码 | 说明 |
|--------|------|------|
| admin | admin123 | 管理员账号 |

## 题目内容

帮我中做一个仓库管理系统，前后端分离。前后端分离，java，spring boot+vue，mysql

---

## 功能模块

- 仪表盘：统计概览、最近出入库记录
- 商品管理：商品的增删改查
- 入库管理：商品入库操作
- 出库管理：商品出库操作
- 库存查询：实时库存、库存预警
- 用户管理：系统用户管理
- 操作日志：系统操作记录

## 技术栈

- 后端：Java 17 + Spring Boot 3 + MyBatis-Plus + MySQL 8.0
- 前端：Vue 3 + Vite + Element Plus + Pinia + Axios
- 部署：Docker + Docker Compose
