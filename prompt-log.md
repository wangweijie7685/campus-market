# 提示词与调试过程档案

## 2026-12-14 搭建后端骨架

- 提示词：按手册实现校园集市后端，Spring Boot + JPA + MySQL，分层为 config/controller/dto/entity/repository/service/security。
- 结果：生成完整后端目录与 4 张表实体。
- 判断：成功。但手册给出的 Spring Boot `4.1.11` 在 Maven 仓库不存在。
- 修正：核对 Maven metadata，改用真实存在的 `4.1.3`。
- 学到：版本号不能照抄文档，必须先验证可解析性。

## 2026-12-14 修复启动失败（BCrypt 依赖缺失）

- 提示词：编译报错找不到 `org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder`，请修复。
- 结果：添加 `spring-security-crypto` 依赖后编译通过。
- 判断：成功。
- 学到：Spring Boot 4 不再由 `spring-boot-starter-security` 隐式提供该依赖，需显式引入。

## 2026-12-14 修复建表失败（MySQL 保留字）

- 提示词：启动报错 `near 'condition varchar(20)'`，请定位。
- 结果：`condition` 是 MySQL 保留字。
- 修正：实体字段改为 `@Column(name = "item_condition")`。中途误写成 Java 反引号语法，立即改回双引号。
- 学到：数据库字段名必须避开保留字；JPA 列名映射用字符串字面量。

## 2026-12-14 修复端口被环境变量覆盖

- 提示词：日志显示 Tomcat 启动在 59092 而不是 8080。
- 结果：系统存在 `SERVER__PORT=59092`，Spring Boot 宽松绑定覆盖了配置。
- 修正：启动时 `env -u SERVER__PORT -u SERVER__HOST`。
- 学到：容器/沙箱环境变量优先级高于 `application.yml`。

## 2026-12-14 修复搜索结果为空

- 提示词：`curl /api/items?keyword=Java` 返回 total=1，但页面显示暂无数据。
- 结果：前端 `el-pagination` 页码从 1 开始，后端 `PageRequest.of` 从 0 开始。
- 修正：请求参数改为 `page: query.page - 1`。
- 学到：前后端分页约定必须在接口文档中写死。

## 2026-12-14 修复发布弹窗提交报错

- 提示词：点击发布确定后控制台报 `formRef is not defined`。
- 结果：`Items.vue` 的 `save()` 调用了未声明的 `formRef.value.validate()`。
- 修正：补充 `const formRef = ref()` 并绑定到 `<el-form ref="formRef">`。
- 学到：表单校验引用要随表单一起声明，不能只写调用。

## 2026-12-14 修复 favicon 404

- 提示词：浏览器控制台仍有 favicon 404。
- 结果：Edge 请求 `/favicon.ico`，而项目只提供了 `/favicon.svg`。
- 修正：用 Pillow 生成 16/32/48/64 多尺寸 `public/favicon.ico`。
- 学到：仅声明 SVG icon 不保证浏览器不再回退请求 ICO。

## 2026-12-14 E2E 脚本自身语法错误

- 提示词：patch 后出现 `try:/n await ...` 的 `SyntaxError`。
- 结果：写入脚本时把字面量 `\n` 当成了换行。
- 修正：改为合法的 `try:` + 缩进 + `except Exception: pass`。
- 学到：批量 patch 后必须先 `python -m py_compile` 再运行。

## 2026-12-22 第二轮优化（老师反馈“太简单”，增量增强 7 项）

- 需求：在原有基础版上做“更高级一点”的增量优化，当晚就要验收，不能推翻重来。
- 方案：保留原分层结构，新增 4 张表（favorites / item_comments / notifications / operation_logs），做 7 项增强：数据看板（ECharts）、AOP 操作日志（`@OpLog` + `@Around`）、站内通知、收藏/留言评论、搜索升级（价格区间/排序/热搜词）、图片上传、CSV 导出。
- 遇到的坑 1：Spring Boot 4 没有 `spring-boot-starter-aop` 的 4.x 版本，AOP starter 已更名为 `spring-boot-starter-aspectj`。
- 遇到的坑 2：`DataInitializer` 的循环里用 lambda 引用循环变量 `j` 编译报错 `effectively final`，循环内加 `final long targetId = ids[j];` 解决。
- 遇到的坑 3：截图脚本里 `wait_for_url("**/items")` 对管理员登录超时——管理员登录后跳到 `/admin`，改为 `wait_for_function("location.pathname !== '/login'")`。
- 遇到的坑 4：商品详情弹窗打开后仍留在 DOM 里，`el-dialog textarea` 匹配到 2 个元素导致 strict mode 报错，统一改成 `.el-dialog:visible` 作用域。
- 验收：`tools/e2e_upgrade.py` 全绿（8 个热搜词、收藏 toggle、留言数 0→1、我的收藏、通知 4 条未读 3、看板 4 个 canvas、操作日志 10+ 行、页面 0 报错）。
- 数据：测试产生的留言/订单/通知已清理，`DataInitializer` 补了 10 条操作日志演示数据，保证新环境首次打开后台就能看到日志效果。
- 学到：AOP 写日志必须 `finally` + `try/catch` 吞异常，审计逻辑绝不能反过来把业务搞挂。
