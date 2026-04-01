# 智能记账系统 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Frontend["前端 (Vue 3 + Element Plus)"]
        A[登录/注册页] --> B[主页面]
        B --> C[记账管理]
        B --> D[分类管理]
        B --> E[统计报表]
        B --> F[个人设置]
    end
    
    subgraph Backend["后端 (Spring Boot 3)"]
        G[Controller层] --> H[Service层]
        H --> I[Mapper层]
        I --> J[(MySQL 8.0)]
    end
    
    Frontend -->|Axios HTTP| Backend
```

## 2. ER 图

```mermaid
erDiagram
    USER ||--o{ ACCOUNT_RECORD : creates
    USER ||--o{ CATEGORY : manages
    CATEGORY ||--o{ ACCOUNT_RECORD : belongs_to
    
    USER {
        bigint id PK
        varchar username
        varchar password
        varchar nickname
        varchar avatar
        datetime create_time
        datetime update_time
    }
    
    CATEGORY {
        bigint id PK
        bigint user_id FK
        varchar name
        varchar icon
        tinyint type "1:收入 2:支出"
        int sort_order
        datetime create_time
    }
    
    ACCOUNT_RECORD {
        bigint id PK
        bigint user_id FK
        bigint category_id FK
        decimal amount
        tinyint type "1:收入 2:支出"
        varchar remark
        date record_date
        datetime create_time
        datetime update_time
    }
```

## 3. 接口清单

### AuthController - 认证接口
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/logout | 退出登录 |
| GET | /api/auth/info | 获取当前用户信息 |

### RecordController - 记账记录接口
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/records | 分页查询记录 |
| POST | /api/records | 新增记录 |
| PUT | /api/records/{id} | 修改记录 |
| DELETE | /api/records/{id} | 删除记录 |

### CategoryController - 分类管理接口
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/categories | 获取分类列表 |
| POST | /api/categories | 新增分类 |
| PUT | /api/categories/{id} | 修改分类 |
| DELETE | /api/categories/{id} | 删除分类 |

### StatisticsController - 统计接口
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/statistics/summary | 获取收支汇总 |
| GET | /api/statistics/trend | 获取趋势数据 |
| GET | /api/statistics/category | 按分类统计 |

## 4. UI/UX 规范

- **主色调**: #409EFF (Element Plus 默认蓝)
- **成功色**: #67C23A
- **警告色**: #E6A23C  
- **危险色**: #F56C6C
- **收入色**: #67C23A (绿色)
- **支出色**: #F56C6C (红色)
- **字体**: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto
- **圆角**: 4px (小), 8px (中), 12px (大)
- **间距**: 8px, 16px, 24px, 32px
- **卡片阴影**: 0 2px 12px 0 rgba(0, 0, 0, 0.1)
