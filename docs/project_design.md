# 仓库管理系统 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Frontend["前端 (Vue3 + Element Plus)"]
        A[登录页] --> B[主布局]
        B --> C[仪表盘]
        B --> D[商品管理]
        B --> E[入库管理]
        B --> F[出库管理]
        B --> G[库存查询]
        B --> H[用户管理]
        B --> I[操作日志]
    end

    subgraph Backend["后端 (Spring Boot 3)"]
        J[AuthController] --> N[AuthService]
        K[ProductController] --> O[ProductService]
        L[StockInController] --> P[StockInService]
        M[StockOutController] --> Q[StockOutService]
        R[InventoryController] --> S[InventoryService]
        T[UserController] --> U[UserService]
        V[LogController] --> W[LogService]
    end

    subgraph Database["数据库 (MySQL 8.0)"]
        X[(sys_user)]
        Y[(product)]
        Z[(stock_in)]
        AA[(stock_out)]
        AB[(inventory)]
        AC[(operation_log)]
    end

    Frontend -->|HTTP/REST| Backend
    Backend -->|MyBatis-Plus| Database
```

## 2. ER 图

```mermaid
erDiagram
    sys_user {
        bigint id PK
        varchar username
        varchar password
        varchar real_name
        varchar phone
        tinyint status
        datetime create_time
        datetime update_time
    }

    product {
        bigint id PK
        varchar code
        varchar name
        varchar category
        varchar unit
        varchar spec
        decimal price
        tinyint status
        datetime create_time
    }

    inventory {
        bigint id PK
        bigint product_id FK
        int quantity
        varchar location
        datetime update_time
    }

    stock_in {
        bigint id PK
        varchar order_no
        bigint product_id FK
        int quantity
        decimal price
        varchar supplier
        bigint operator_id FK
        datetime create_time
    }

    stock_out {
        bigint id PK
        varchar order_no
        bigint product_id FK
        int quantity
        varchar receiver
        bigint operator_id FK
        datetime create_time
    }

    operation_log {
        bigint id PK
        bigint user_id FK
        varchar module
        varchar action
        varchar content
        varchar ip
        datetime create_time
    }

    product ||--o{ inventory : has
    product ||--o{ stock_in : has
    product ||--o{ stock_out : has
    sys_user ||--o{ stock_in : operates
    sys_user ||--o{ stock_out : operates
    sys_user ||--o{ operation_log : generates
```

## 3. 接口清单

### AuthController
| Method | Path | Description |
|--------|------|-------------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/logout | 用户登出 |
| GET | /api/auth/info | 获取当前用户信息 |

### ProductController
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/product/list | 商品列表(分页) |
| POST | /api/product | 新增商品 |
| PUT | /api/product | 更新商品 |
| DELETE | /api/product/{id} | 删除商品 |

### StockInController
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/stock-in/list | 入库记录列表 |
| POST | /api/stock-in | 新增入库 |

### StockOutController
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/stock-out/list | 出库记录列表 |
| POST | /api/stock-out | 新增出库 |

### InventoryController
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/inventory/list | 库存列表 |
| GET | /api/inventory/warning | 库存预警 |

### UserController
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/user/list | 用户列表 |
| POST | /api/user | 新增用户 |
| PUT | /api/user | 更新用户 |
| DELETE | /api/user/{id} | 删除用户 |

### LogController
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/log/list | 操作日志列表 |

## 4. UI/UX 规范

| 属性 | 值 |
|------|-----|
| 主色调 | #409EFF |
| 成功色 | #67C23A |
| 警告色 | #E6A23C |
| 危险色 | #F56C6C |
| 背景色 | #F5F7FA |
| 卡片圆角 | 8px |
| 字体 | -apple-system, BlinkMacSystemFont, Segoe UI |
| 标题字号 | 18px |
| 正文字号 | 14px |
| 间距基数 | 8px (8/16/24) |
