# 更新记录

## v1.0.0 - 2026-12-14

- 新增：Spring Boot 后端、Vue 3 前端、MySQL 建表脚本与种子数据
- 新增：注册登录（BCrypt + JWT）、闲置商品增删改查、搜索分页、预约订单、管理员审核
- 新增：README、RULES、SKILL、提示词库、process log 与设计文档
- 新增：Playwright 端到端冒烟测试与验收截图
- 修复：`condition` 保留字冲突、前端分页页码偏移、编辑弹窗 `formRef` 未声明、favicon 404

## v2.0.0 - 2026-12-22（第二轮进阶优化）

- 新增：管理后台数据看板（ECharts 环形图 ×2、近 7 天趋势双折线图、价格区间柱状图 + 9 项指标）
- 新增：AOP 操作日志审计（自定义 `@OpLog` 注解 + `OperationLogAspect` 环绕通知，记录操作人/模块/动作/参数摘要/IP/耗时/结果）
- 新增：站内通知（预约、订单状态变更、审核结果、留言自动推送，顶栏铃铛未读红点，支持单条/全部已读）
- 新增：商品收藏（toggle 接口 + 我的收藏页）与留言评论（详情弹窗留言并通知卖家）
- 新增：搜索升级（最低价/最高价区间、价格升降序、热搜词 Top 8）
- 新增：商品图片上传（类型/大小/扩展名校验、UUID 文件名、`/uploads/**` 静态映射）
- 新增：管理员导出商品 CSV（UTF-8 BOM，Excel 打开中文不乱码）
- 新增：`favorites` / `item_comments` / `notifications` / `operation_logs` 四张表及种子数据
- 新增：`tools/e2e_upgrade.py` 进阶功能端到端验证脚本、`docs/11-高级功能说明.md`
- 新增：18 件演示商品内置实拍风格配图（`static/images/items/item-01~18.jpg`），广场缩略图、详情大图点击放大预览（`el-image`）、个人中心/后台表格缩略图，个人中心商品状态改为中文
- 新增：`tools/build_item_images.py`、`tools/build_report_figs.py`、`tools/refresh_report_images.py` 配图制作/报告刷新脚本
- 修复：打开新增/编辑弹窗时清除残留表单校验提示（`@opened` 调用 `clearValidate`）
- 文档：实验报告补充 3.5 节、4.2 节与表 4 验收用例，刷新全套验收截图
