# 商品选购系统

基于 Spring Boot + MyBatis Plus + Vue 3 的商品选购系统

## How to Run

### 使用 Docker Compose 一键启动

```bash
# 克隆项目后，在项目根目录执行
docker-compose up --build -d

# 等待所有服务启动完成（约2-3分钟）
# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

### 访问地址

- 前端: http://localhost:8081
- 后端API: http://localhost:8080
- MySQL: localhost:3307

### 停止服务

```bash
docker-compose down

# 如需删除数据卷
docker-compose down -v
```

### 本地开发启动（非Docker）

#### 环境要求
- JDK 8+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0

#### 1. 启动数据库
```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS shopping DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 导入初始数据
mysql -u root -p shopping < db/init.sql
```

#### 2. 启动后端
```bash
cd backend

# 修改数据库配置（如需要）
# 编辑 src/main/resources/application.yml 中的数据库连接信息

# 编译并运行
mvn spring-boot:run
```
后端启动后访问: http://localhost:8080

#### 3. 启动前端
```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```
前端启动后访问: http://localhost:5173

#### 4. 配置说明
- 后端配置文件: `backend/src/main/resources/application.yml`
- 前端代理配置: `frontend/vite.config.js`
- 数据库初始化: `db/init.sql`

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| frontend | 8081 | Vue 3 前端应用，使用 Nginx 托管 |
| backend | 8080 | Spring Boot 后端服务 |
| mysql | 3307 | MySQL 8.0 数据库 |

### 技术栈

**后端**
- Spring Boot 2.7.18
- MyBatis Plus 3.5.3
- MySQL 8.0
- Hutool 工具库

**前端**
- Vue 3.4
- Vue Router 4
- Element Plus 2.5
- Axios
- Vite 5

## 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | 123456 | 管理商家、分类、公告 |
| 商家 | merchant | 123456 | 管理商品、处理订单 |
| 用户 | user | 123456 | 浏览商品、购物、下单 |

## 题目内容

3 、基于spring(或者spring boot)和mybatis（或mybatisPlus）的商品选购系统（前端vue可选）。(1)管理员      1）VIP商家管理：查看商家、添加商家和删除商家。2）商品分类管理：查看分类信息、添加分类或者删除分类。      3）公告管理：发布公告、删除公告。(2)商家      1） 商品信息管理：查看商品信息、添加商品或者删除商品。      3）订单管理：查看订单信息、设置订单备注和标注发货。（3）用户1）商品浏览分类查找：浏览商品、收藏商品、评价商品。可以根据商品分类或者查询，点击收藏商品后会被添加到用户的收藏夹内。      2）购物车管理：用户可将选中的商品加入购物车。      3）创建订单：用户可以选择商品后直接创建订单，或冲购物车中创建订单。

---

## 项目结构

```
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/com/shop/
│   │   ├── controller/     # 控制器层
│   │   ├── service/        # 服务层
│   │   ├── mapper/         # MyBatis Mapper
│   │   ├── entity/         # 实体类
│   │   ├── config/         # 配置类
│   │   └── common/         # 通用类
│   ├── Dockerfile
│   └── pom.xml
├── frontend/               # Vue 3 前端
│   ├── src/
│   │   ├── views/         # 页面组件
│   │   ├── api/           # API 接口
│   │   └── router/        # 路由配置
│   ├── Dockerfile
│   └── package.json
├── db/                     # 数据库初始化脚本
│   └── init.sql
├── docker-compose.yml      # Docker 编排文件
├── .gitignore
└── README.md
```

## 功能截图

### 管理员端
- 商家管理：添加/删除 VIP 商家
- 分类管理：管理商品分类
- 公告管理：发布/删除系统公告

### 商家端
- 商品管理：添加/删除商品，设置价格库存
- 订单管理：查看订单，设置备注，标记发货

### 用户端
- 首页：浏览商品，搜索/分类筛选
- 商品详情：查看详情，加入购物车/收藏
- 购物车：管理购物车，批量结算
- 我的订单：查看订单状态，支付/确认收货/评价
- 收藏夹：管理收藏的商品
