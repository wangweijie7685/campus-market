# 校园集市 项目规则（AI 必读）

## 技术栈（不得擅自更换）

- 后端：Java 21 + Spring Boot 4.1.3 + Maven 3.9 + MySQL 5.7/8
- 数据访问：Spring Data JPA（`ddl-auto: update`），SQL 初始化脚本放 `sql/`
- 安全与校验：BCryptPasswordEncoder + JJWT + Jakarta Validation (`@Valid`)
- 前端：Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios
- E2E：Playwright（Edge 无头浏览器）

## 工作方式

1. 动手前先读 `docs/` 中与任务相关的文档，不确定就提问，不要猜。
2. 一次只做要求的一件事，不重构无关文件。
3. 修改前先列出要改动的文件；执行终端命令前说明作用，覆盖/删除/强推必须先确认。
4. 完成后输出：改了哪些文件 / 怎么验证 / 有什么风险。

## 后端分层

- `controller/`：只接收参数、`@Valid` 校验、调用 service、返回 `ApiResponse`，不写业务判断。
- `service/`：全部业务规则、数据权限判断与事务。
- `repository/`：继承 `JpaRepository`，使用 JPQL，严禁拼接 SQL 字符串。
- `entity/` 与 `dto/`：实体与接口出入参分离，严禁向前端返回 `password` 字段。

## 接口约定

- 统一返回 `{ code, message, data }`，成功 `code = 0`，失败 `code = 1`。
- 列表接口分页：前端 page 从 1 开始，传给后端前减 1；后端 `PageRequest` 从 0 开始。
- 所有写接口校验登录状态；商品编辑/删除必须校验 `sellerId`，管理员接口校验角色。

## 安全红线

- 数据库密码与 JWT 密钥不得写死在代码里，使用环境变量或 `.env`，且不得提交 `.env`。
- 密码只存 BCrypt 加密结果，任何接口都不得返回密码哈希。
- 禁止拼接原生 SQL。

## 命名与提交

- Java 类大驼峰，方法/变量小驼峰；数据库表字段小写下划线；前端文件小写短横线。
- 提交说明格式：`类型(范围): 说明`，如 `feat(item): 新增商品审核接口`。

## 已知环境注意事项

- MySQL 的 `condition` 是保留字，实体字段映射为 `item_condition`。
- 环境变量 `SERVER__PORT` 会覆盖 `server.port`，启动后端前需 `env -u SERVER__PORT`。
