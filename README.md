# 校园集市 campus-market

面向本校学生的二手交易平台：发布闲置、浏览搜索、按分类筛选、预约面交，管理员审核商品与查看订单。项目采用前后端分离架构，后端提供 RESTful API，前端通过 Axios 调用并完成登录态与权限控制。

在基础版之上又做了 **7 项进阶增强**：管理后台 ECharts 数据看板、AOP 操作日志审计（`@OpLog` + 环绕通知）、站内通知、商品收藏与留言评论、搜索升级（价格区间 / 排序 / 热搜词）、图片上传、CSV 导出。详见 [高级功能说明](docs/11-高级功能说明.md)。

## 源码仓库与在线地址

- **GitHub 远程仓库**：<https://github.com/wangweijie7685/campus-market>（公开，15 次分阶段提交记录可见）
- 本地运行访问：<http://localhost:5173>（本项目为课程实训，未部署公网 Web 地址）

## 技术栈

| 层次 | 选型 | 说明 |
| --- | --- | --- |
| 后端 | Java 21 + Spring Boot 4.1.3 + Maven 3.9 | RESTful 服务、参数校验、统一响应 |
| 数据访问 | Spring Data JPA + Hibernate `ddl-auto: update` | 自动建表，无需 Flyway |
| 数据库 | MySQL 5.7.26（兼容 MySQL 8 语法） | utf8mb4 字符集 |
| 安全 | BCryptPasswordEncoder + 自定义 JWT 拦截器 | 密码加密、令牌鉴权、角色隔离 |
| 进阶 | Spring AOP（`spring-boot-starter-aspectj`）+ 自定义 `@OpLog` 注解 | 操作日志审计：操作人 / 模块 / 动作 / 参数摘要 / IP / 耗时 / 结果 |
| 前端 | Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios | 前后端分离单页应用 |
| 可视化 | ECharts 6 | 后台数据看板：环形饼图 ×2、双折线面积图、柱状图 |
| 测试 | Playwright + Edge 无头浏览器 | 端到端冒烟测试与截图 |

> 版本说明：实操手册示例写的是 Spring Boot `4.1.11` 与 MySQL 8，但 Maven 中央仓库中没有 `4.1.11` 发行版（可解析的最新 4.1.x 为 `4.1.3`），本机数据库为 MySQL `5.7.26`。因此本项目使用 **Spring Boot 4.1.3 + MySQL 5.7.26**，其余技术栈与手册一致。Hibernate 会提示 MySQL 5.7 不受官方支持，但建表、查询与分页实际运行正常。

## 本地运行

1. 确认已安装：JDK 21、Maven 3.9+、MySQL 5.7/8、Node.js 20+。
2. 创建数据库（字符集必须 utf8mb4）：

   ```sql
   CREATE DATABASE IF NOT EXISTS campus_market DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
   ```

3. 按需复制 `.env.example` 为 `.env` 并修改 `CAMPUS_DB_PASSWORD`、`CAMPUS_JWT_SECRET` 等配置项。**不要提交 `.env`。** 变量名统一加 `CAMPUS_` 前缀，避免与本机已有的 `DB_PASSWORD` 等环境变量冲突。
4. 启动后端（监听 8080，首次启动自动建表并写入种子数据）：

   ```bash
   cd backend
   mvn spring-boot:run
   ```

5. 启动前端（监听 5173，已配置 `/api` 代理到 8080）：

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

6. 浏览器打开 <http://localhost:5173>。

注意：若系统环境变量中存在 `SERVER__PORT`，Spring Boot 的宽松绑定会覆盖 `application.yml` 的 `server.port`。启动前可执行：

```bash
env -u SERVER__PORT -u SERVER__HOST mvn spring-boot:run
```

## 演示账号（仅开发环境）

| 角色 | 账号 | 密码 | 进入页面 |
| --- | --- | --- | --- |
| 学生 | 2024001 | Test@1234 | 闲置广场 / 个人中心 |
| 管理员 | admin01 | Test@1234 | 管理后台 |

学生账号 `2024001` 名下有一件《Java 程序设计教材（第3版）》（带 2 条演示留言），可直接体验编辑、删除、查看留言与站内通知；管理员登录后默认进入**数据看板**，可审核商品、导出 CSV、查看用户/订单/操作日志。

## 进阶功能速览

| 功能 | 体验路径 |
| --- | --- |
| 数据看板 | 管理员登录 → 数据看板（4 张 ECharts 图表 + 9 个指标） |
| AOP 操作日志 | 管理后台 → 操作日志（发布/编辑/审核/预约/改状态/留言/导出都会自动记录） |
| 站内通知 | 顶栏铃铛红点、个人中心 → 消息通知（预约、订单状态、审核、留言触发） |
| 收藏与留言 | 闲置广场 → 详情弹窗（收藏、看留言、发留言）；个人中心 → 我的收藏 |
| 搜索升级 | 闲置广场搜索栏（排序下拉、最低价/最高价、热门搜索标签） |
| 商品图片 | 18 件演示商品自带实拍风格配图：广场缩略图、详情大图点击放大、个人中心与后台缩略图；发布/编辑时也可上传自己的图 |
| 图片上传 | 发布/编辑商品 → 选择图片上传并即时预览 |
| CSV 导出 | 管理后台 → 商品审核 → 导出 CSV（Excel 打开中文不乱码） |

## 目录结构

```text
campus-market/
├── backend/                     Spring Boot 后端
│   └── src/main/java/com/campus/market/
│       ├── annotation/          自定义 @OpLog 注解
│       ├── config/              启动种子数据、异常与 Web 配置、AOP 日志切面、上传目录映射
│       ├── controller/          Auth / Item / Category / Order / Admin / Favorite / Notification / Upload
│       ├── dto/                 请求与统一响应对象
│       ├── entity/              User / Category / Item / Order / Favorite / ItemComment / Notification / OperationLog
│       ├── exception/           业务异常
│       ├── repository/          JPA 数据访问层
│       ├── security/            JWT 与登录上下文
│       └── service/             业务逻辑层
├── frontend/                    Vue 3 前端
│   └── src/
│       ├── api/                 Axios 封装与令牌注入
│       ├── router/              路由与权限守卫
│       ├── stores/              Pinia 用户状态
│       └── views/               Login / Register / Items / Mine / Admin
├── sql/campus_market.sql        建库建表脚本（8 张表）
├── backend/src/main/resources/static/images/items/  18 件演示商品的内置配图（/images/items/item-XX.jpg）
├── uploads/                     图片上传目录（运行时生成，已被 .gitignore 忽略）
├── docs/                        需求、架构、数据库、权限、接口、目录与高级功能说明
├── prompts/                     可复用提示词模板
├── skills/code-review/SKILL.md  代码审查操作手册
├── screenshots/                 验收截图与报告配图
├── e2e_smoke.py                 Playwright 端到端冒烟测试
├── tools/                       截图与报告生成脚本
├── 实验报告_校园二手交易平台.docx  按模板填写的最终实验报告
└── prompt-log.md                开发过程档案
```

## 文档

- [需求说明](docs/01-需求.md)
- [系统架构](docs/02-架构.md)
- [数据库设计](docs/03-数据库.md)
- [权限设计](docs/04-权限.md)
- [接口清单](docs/05-接口清单.md)
- [目录说明](docs/09-目录说明.md)
- [搜索功能通俗说明](docs/10-搜索功能通俗说明.md)（大佬同学看不懂查找逻辑？先看这份）
- [高级功能说明](docs/11-高级功能说明.md)（数据看板 / AOP 日志 / 通知 / 收藏留言 / 图片上传 / CSV 导出）
- [规则与过程档案](RULES.md) / [提示词记录](prompt-log.md)

## 验证

```bash
# 后端启动后
curl http://127.0.0.1:8080/api/categories
curl http://127.0.0.1:8080/api/items?size=3

# 前端启动后执行端到端测试
python e2e_smoke.py
```

端到端测试覆盖：公开商品广场、注册/登录页、学生登录、关键字搜索、发布/编辑/删除弹窗、个人中心、管理员后台，并将截图写入 `screenshots/`。

进阶功能端到端验证脚本（热搜词、收藏、留言、通知、看板图表 canvas、操作日志）：

```bash
python tools/e2e_upgrade.py
# 提示：若后端/前端不是默认端口，可用环境变量覆盖，如 CM_BASE=http://127.0.0.1:5174
```
