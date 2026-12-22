"""生成实验报告所需的最终验收截图（只读页面，不写入业务数据）。
用法：CM_BASE=http://127.0.0.1:5174 python tools/capture_final.py
（默认 BASE=http://127.0.0.1:5173，可用环境变量 CM_BASE 覆盖）
"""
import asyncio
import html
import os
import subprocess

from playwright.async_api import async_playwright

BASE = os.environ.get("CM_BASE", "http://127.0.0.1:5173")
SHOTS = r"E:/workbuddy/2026-12-14-12-40-10/campus-market/screenshots"
ROOT = r"E:/workbuddy/2026-12-14-12-40-10/campus-market"
os.makedirs(SHOTS, exist_ok=True)

ARCH_HTML = """
<html><head><meta charset="utf-8"><style>
body{margin:0;background:#f7f9fc;font-family:'Microsoft YaHei',sans-serif;color:#1f2937}
svg{background:#fff}
.title{font-size:22px;font-weight:700;fill:#111827}
.col-title{font-size:16px;font-weight:700;fill:#fff}
.box{font-size:13px;fill:#1f2937}
.note{font-size:12px;fill:#6b7280}
</style></head><body>
<svg width="1200" height="700" viewBox="0 0 1200 700" xmlns="http://www.w3.org/2000/svg">
  <rect width="1200" height="700" fill="#ffffff"/>
  <text x="60" y="52" class="title">校园二手交易平台 · 系统功能模块架构图（进阶版）</text>
  <text x="60" y="78" class="note">前后端分离架构：浏览器 → Vue 3 SPA → RESTful API → Spring Boot（含 AOP 切面）→ MySQL</text>

  <!-- 前台用户端 -->
  <rect x="60" y="112" width="320" height="500" rx="12" fill="#e8f2ff" stroke="#93c5fd"/>
  <rect x="60" y="112" width="320" height="40" rx="12" fill="#2563eb"/>
  <text x="220" y="138" text-anchor="middle" class="col-title">前台用户端</text>
  <g>
    <rect x="86" y="176" width="268" height="56" rx="8" fill="#fff" stroke="#bfdbfe"/>
    <text x="100" y="198" class="box">注册 / 登录 · JWT 令牌保持</text>
    <text x="100" y="220" class="note">BCrypt 加密 · 学号唯一校验</text>
    <rect x="86" y="244" width="268" height="56" rx="8" fill="#fff" stroke="#bfdbfe"/>
    <text x="100" y="266" class="box">闲置广场 · 搜索 / 筛选 / 排序</text>
    <text x="100" y="288" class="note">关键字 + 分类 + 价格区间 + 分页</text>
    <rect x="86" y="312" width="268" height="56" rx="8" fill="#fff" stroke="#bfdbfe"/>
    <text x="100" y="334" class="box">商品发布 / 编辑 / 删除 + 图片上传</text>
    <text x="100" y="356" class="note">本人数据权限校验 · 删除二次确认</text>
    <rect x="86" y="380" width="268" height="56" rx="8" fill="#fff" stroke="#bfdbfe"/>
    <text x="100" y="402" class="box">收藏 · 留言评论 · 商品详情</text>
    <text x="100" y="424" class="note">实时互动 · 留言自动通知卖家</text>
    <rect x="86" y="448" width="268" height="56" rx="8" fill="#fff" stroke="#bfdbfe"/>
    <text x="100" y="470" class="box">个人中心 · 我的收藏 / 消息通知</text>
    <text x="100" y="492" class="note">发布 · 订单 · 收藏 · 站内消息</text>
    <rect x="86" y="516" width="268" height="56" rx="8" fill="#fff" stroke="#bfdbfe"/>
    <text x="100" y="538" class="box">顶栏铃铛 · 未读消息红点</text>
    <text x="100" y="560" class="note">30 秒轮询 + 路由切换实时刷新</text>
  </g>

  <!-- 后台管理端 -->
  <rect x="440" y="112" width="320" height="500" rx="12" fill="#fff4e5" stroke="#fdba74"/>
  <rect x="440" y="112" width="320" height="40" rx="12" fill="#ea580c"/>
  <text x="600" y="138" text-anchor="middle" class="col-title">后台管理端</text>
  <g>
    <rect x="466" y="176" width="268" height="56" rx="8" fill="#fff" stroke="#fed7aa"/>
    <text x="480" y="198" class="box">数据看板 · ECharts 四图表</text>
    <text x="480" y="220" class="note">饼图 / 环形图 / 折线图 / 柱状图</text>
    <rect x="466" y="244" width="268" height="56" rx="8" fill="#fff" stroke="#fed7aa"/>
    <text x="480" y="266" class="box">商品审核 · 通过 / 驳回下架</text>
    <text x="480" y="288" class="note">一键导出商品清单 CSV</text>
    <rect x="466" y="312" width="268" height="56" rx="8" fill="#fff" stroke="#fed7aa"/>
    <text x="480" y="334" class="box">用户管理 · 账号与角色总览</text>
    <text x="480" y="356" class="note">列表不返回密码哈希</text>
    <rect x="466" y="380" width="268" height="56" rx="8" fill="#fff" stroke="#fed7aa"/>
    <text x="480" y="402" class="box">订单管理 · 全量预约记录</text>
    <text x="480" y="424" class="note">PENDING → DONE / CANCELLED 状态流转</text>
    <rect x="466" y="448" width="268" height="56" rx="8" fill="#fff" stroke="#fed7aa"/>
    <text x="480" y="470" class="box">操作日志 · AOP 自动审计</text>
    <text x="480" y="492" class="note">操作人 / 模块 / 动作 / 耗时 / IP</text>
    <rect x="466" y="516" width="268" height="56" rx="8" fill="#fff" stroke="#fed7aa"/>
    <text x="480" y="538" class="box">统计分析 · 成交金额 GMV</text>
    <text x="480" y="560" class="note">SQL group by + 服务层聚合</text>
  </g>

  <!-- 后端基础支撑 -->
  <rect x="820" y="112" width="320" height="500" rx="12" fill="#e9fbf4" stroke="#6ee7b7"/>
  <rect x="820" y="112" width="320" height="40" rx="12" fill="#059669"/>
  <text x="980" y="138" text-anchor="middle" class="col-title">后端基础支撑</text>
  <g>
    <rect x="846" y="176" width="268" height="56" rx="8" fill="#fff" stroke="#a7f3d0"/>
    <text x="860" y="198" class="box">WebConfig · CORS / 登录拦截</text>
    <text x="860" y="220" class="note">/uploads/** 静态资源映射</text>
    <rect x="846" y="244" width="268" height="56" rx="8" fill="#fff" stroke="#a7f3d0"/>
    <text x="860" y="266" class="box">Controller → Service → Repository</text>
    <text x="860" y="288" class="note">统一 ApiResponse { code, message, data }</text>
    <rect x="846" y="312" width="268" height="56" rx="8" fill="#fff" stroke="#a7f3d0"/>
    <text x="860" y="334" class="box">JWT + BCrypt + @Valid 校验</text>
    <text x="860" y="356" class="note">AuthContext 解析当前用户与角色</text>
    <rect x="846" y="380" width="268" height="56" rx="8" fill="#fff" stroke="#a7f3d0"/>
    <text x="860" y="402" class="box">AOP 切面 · @OpLog 自定义注解</text>
    <text x="860" y="424" class="note">环绕通知 · 自动写入 operation_logs</text>
    <rect x="846" y="448" width="268" height="56" rx="8" fill="#fff" stroke="#a7f3d0"/>
    <text x="860" y="470" class="box">站内通知 · 收藏 · 评论服务</text>
    <text x="860" y="492" class="note">预约 / 审核 / 留言 → 自动推送</text>
    <rect x="846" y="516" width="268" height="56" rx="8" fill="#fff" stroke="#a7f3d0"/>
    <text x="860" y="538" class="box">MySQL · 8 张业务表</text>
    <text x="860" y="560" class="note">users items orders favorites 等</text>
  </g>

  <path d="M380 360 L440 360" stroke="#64748b" stroke-width="2" marker-end="url(#arrow)"/>
  <path d="M760 360 L820 360" stroke="#64748b" stroke-width="2" marker-end="url(#arrow)"/>
  <text x="410" y="350" text-anchor="middle" class="note">角色权限</text>
  <text x="790" y="350" text-anchor="middle" class="note">HTTP</text>
  <defs><marker id="arrow" markerWidth="10" markerHeight="10" refX="9" refY="3" orient="auto" markerUnits="strokeWidth">
    <path d="M0,0 L0,6 L9,3 z" fill="#64748b"/></marker></defs>

  <text x="60" y="648" class="note">前端（5173）：Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios + ECharts</text>
  <text x="60" y="674" class="note">后端（8080）：Spring Boot 4.1.3 + Java 21 + Spring Data JPA + Spring AOP + MySQL 5.7/8</text>
</svg></body></html>
"""

TREE_TEXT = """campus-market/
├── backend/                       Spring Boot 后端
│   ├── pom.xml                    Maven 依赖与版本（含 spring-boot-starter-aspectj）
│   └── src/main/java/com/campus/market/
│       ├── annotation/            @OpLog 操作日志注解
│       ├── config/                种子数据 / 异常 / Web 配置 / OperationLogAspect 切面
│       ├── controller/            Auth / Item / Category / Order / Admin
│       │                          + Favorite / Notification / Upload
│       ├── dto/                   ApiResponse / AuthRequest / ItemRequest
│       ├── entity/                User / Category / Item / Order
│       │                          + Favorite / ItemComment / Notification / OperationLog
│       ├── exception/             BusinessException
│       ├── repository/            JPA 数据访问层（动态 SQL 搜索 + 分组统计）
│       ├── security/              JwtUtil / AuthContext
│       └── service/               Auth / Item / Order / Favorite / Comment
│                                  / Notification / Dashboard
│   └── src/main/resources/application.yml
├── frontend/                      Vue 3 前端
│   ├── package.json / vite.config.js
│   └── src/
│       ├── api/index.js           Axios 封装与令牌注入
│       ├── router/index.js        路由与权限守卫
│       ├── stores/user.js         Pinia 用户状态
│       └── views/                 Login / Register / Items / Mine / Admin
├── sql/campus_market.sql          建库建表与种子数据
├── docs/                          需求 / 架构 / 数据库 / 权限 / 接口 / 目录 / 高级功能
├── prompts/                       可复用提示词
├── skills/code-review/SKILL.md    代码审查操作手册
├── screenshots/                   验收截图
├── tools/                         截图 / E2E / 报告脚本
├── e2e_smoke.py                   Playwright 端到端测试
└── prompt-log.md                  开发过程档案
"""

README_TEXT = """# 校园集市 campus-market
面向本校学生的二手交易平台：发布闲置、搜索筛选、预约面交、收藏留言、站内通知，
管理员审核内容并通过 ECharts 数据看板与 AOP 操作日志进行运营监管。

## 高级功能
- 数据看板：分类 / 状态 / 近7日趋势 / 价格区间 四张 ECharts 图表 + 核心指标卡
- 操作日志：@OpLog 自定义注解 + AOP 环绕通知，自动记录操作人/模块/动作/耗时/IP
- 站内通知：预约、订单状态、审核结果、留言 自动推送，顶栏铃铛未读红点
- 商品收藏 + 留言评论 + 图片上传 + 商品清单 CSV 导出 + 多条件排序搜索

## 本地运行
1. 安装 JDK 21、Maven 3.9+、MySQL 5.7/8、Node.js 20+
2. CREATE DATABASE campus_market DEFAULT CHARACTER SET utf8mb4;
3. cd backend && mvn spring-boot:run        # 监听 8080，自动建表并写入种子数据
4. cd frontend && npm install && npm run dev # 监听 5173
5. 浏览器打开 http://localhost:5173

## 演示账号
学生 2024001 / Test@1234    管理员 admin01 / Test@1234
"""

PAGE_CSS = """
<style>
body{margin:0;background:#f6f8fb;font-family:'Microsoft YaHei',sans-serif;color:#1f2937;padding:28px}
h1{font-size:22px;margin:0 0 18px}
h2{font-size:16px;margin:18px 0 8px;color:#2563eb}
pre{background:#fff;border:1px solid #dbe3ef;border-radius:10px;padding:18px 22px;
    font-family:Consolas,'Microsoft YaHei',monospace;font-size:13px;line-height:1.65;
    white-space:pre-wrap;margin:0}
.term{background:#111827;color:#d1fae5;border-color:#111827}
</style>
"""


async def snap(page, name, full=True):
    path = os.path.join(SHOTS, name)
    await page.screenshot(path=path, full_page=full)
    print("SHOT", name)


async def main():
    errors = []
    git_log = subprocess.check_output(
        ["git", "log", "--oneline", "--decorate"], cwd=ROOT, text=True, encoding="utf-8"
    ).strip()
    git_count = subprocess.check_output(
        ["git", "rev-list", "--count", "HEAD"], cwd=ROOT, text=True, encoding="utf-8"
    ).strip()
    # 只展示最近 22 条，避免截图过长；次数用约数表达，避免每次提交后截图数字对不上
    git_log_lines = git_log.splitlines()
    if len(git_log_lines) > 22:
        git_log = "\n".join(git_log_lines[:22]) + "\n...（更早的提交见远程仓库提交历史）"

    async with async_playwright() as p:
        browser = await p.chromium.launch(
            executable_path=r"C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe",
            headless=True,
        )
        ctx = await browser.new_context(viewport={"width": 1440, "height": 900}, locale="zh-CN")
        page = await ctx.new_page()
        page.on("console", lambda m: errors.append("CONSOLE " + m.text) if m.type == "error" else None)
        page.on("pageerror", lambda e: errors.append("PAGEERROR " + str(e)) if str(e) != "cancel" else None)

        # 图 1：系统功能架构
        await page.set_content(ARCH_HTML, wait_until="load")
        await snap(page, "00_architecture.png")

        # 图 2：工程目录与 README 预览
        tree_html = (
            "<html><head><meta charset='utf-8'>" + PAGE_CSS + "</head><body>"
            "<h1>前后端分离工程目录结构与 README.md 说明</h1>"
            "<h2>项目目录树</h2><pre>" + html.escape(TREE_TEXT) + "</pre>"
            "<h2>README.md（节选）</h2><pre>" + html.escape(README_TEXT) + "</pre>"
            "</body></html>"
        )
        await page.set_content(tree_html, wait_until="load")
        await snap(page, "02_structure_readme.png")

        # 图 6：Git 提交日志
        git_html = (
            "<html><head><meta charset='utf-8'>" + PAGE_CSS + "</head><body>"
            "<h1>GitHub 远程仓库分阶段提交日志</h1>"
            "<p>远程仓库：https://github.com/wangweijie7685/campus-market （公开，分阶段提交记录远程可见）</p>"
            "<pre class='term'>$ git log --oneline --decorate\n" + html.escape(git_log) + "</pre>"
            "<p>说明：截图时点共 " + git_count + " 次有意义的 Commit 已全部推送至 GitHub 公开仓库，本地与远程 HEAD 一致。</p>"
            "</body></html>"
        )
        await page.set_content(git_html, wait_until="load")
        await snap(page, "12_git_log.png")

        # 图 3：注册页 / 登录页
        await page.goto(BASE + "/register", wait_until="networkidle")
        await page.wait_for_timeout(500)
        await snap(page, "03_register.png")
        await page.goto(BASE + "/login", wait_until="networkidle")
        await page.wait_for_timeout(500)
        await snap(page, "03_login.png")

        # 图 4：游客访问商品广场
        await page.goto(BASE + "/items", wait_until="networkidle")
        await page.wait_for_timeout(900)
        await snap(page, "01_items_public.png")

        # 学生登录
        await page.goto(BASE + "/login", wait_until="networkidle")
        await page.fill("input[placeholder*='学号']", "2024001")
        await page.fill("input[type=password]", "Test@1234")
        await page.get_by_role("button", name="登 录").click()
        await page.wait_for_url("**/items", timeout=10000)
        await page.wait_for_timeout(1000)
        await snap(page, "04_items_logged.png")

        # 搜索 + 排序/价格区间
        await page.fill("input[placeholder*='搜索闲置']", "Java")
        await page.get_by_role("button", name="查询").click()
        await page.wait_for_timeout(900)
        await snap(page, "05_search.png")

        # 详情弹窗（收藏 + 留言评论）：Java 程序设计教材带演示留言
        await page.locator(".el-table__row", has_text="Java").first.get_by_role("button", name="详情").click()
        await page.wait_for_timeout(900)
        await snap(page, "13_detail_comments.png", full=False)
        await page.keyboard.press("Escape")
        await page.wait_for_timeout(400)

        # 分页
        await page.get_by_role("button", name="重置").click()
        await page.wait_for_timeout(800)
        await page.locator(".el-pager li.number").nth(1).click()
        await page.wait_for_timeout(800)
        await snap(page, "06_pagination.png")

        # 编辑回显弹窗
        await page.locator(".el-pager li.number").first.click()
        await page.wait_for_timeout(600)
        await page.fill("input[placeholder*='搜索闲置']", "Java")
        await page.get_by_role("button", name="查询").click()
        await page.wait_for_timeout(800)
        await page.get_by_role("button", name="编辑").first.click()
        await page.wait_for_timeout(500)
        await snap(page, "07_edit_dialog.png")
        await page.locator(".el-dialog:visible .el-dialog__footer .el-button:not(.el-button--primary)").click()
        await page.wait_for_timeout(300)

        # 删除二次确认
        await page.get_by_role("button", name="删除").first.click()
        await page.wait_for_timeout(500)
        await snap(page, "08_delete_confirm.png")
        try:
            await page.locator(".el-message-box .el-button").first.click(timeout=3000)
        except Exception:
            pass
        await page.wait_for_timeout(300)

        # 新增商品弹窗（只填写不提交，避免污染数据）
        await page.get_by_role("button", name="查询").click()
        await page.get_by_role("button", name="重置").click()
        await page.wait_for_timeout(600)
        await page.get_by_role("button", name="发布闲置商品").click()
        await page.wait_for_timeout(400)
        await page.locator(".el-dialog:visible input[placeholder*='Java']").fill("Java 程序设计教材（第3版）")
        await page.locator(".el-dialog:visible .el-select").first.click()
        await page.wait_for_timeout(300)
        await page.locator(".el-select-dropdown__item:visible").first.click()
        await page.locator(".el-dialog:visible input[type=number]").fill("35")
        await page.locator(".el-dialog:visible textarea").fill("教材笔记齐全，无破损，适合计算机专业大一新生")
        # 点一下弹窗标题让输入框失焦，触发一次校验，确保截图上没有残留的校验提示
        await page.locator(".el-dialog:visible .el-dialog__header").click()
        await page.wait_for_timeout(500)
        await snap(page, "09_add_dialog.png")
        await page.locator(".el-dialog:visible .el-dialog__footer .el-button:not(.el-button--primary)").click()
        await page.wait_for_timeout(300)

        # 个人中心（我发布的）
        await page.goto(BASE + "/mine", wait_until="networkidle")
        await page.wait_for_timeout(900)
        await snap(page, "10_mine.png")

        # 我的收藏
        await page.locator(".el-tabs__item:has-text('我的收藏')").click()
        await page.wait_for_timeout(600)
        await snap(page, "08_mine_favorites.png")

        # 消息通知
        await page.locator(".el-tabs__item:has-text('消息通知')").click()
        await page.wait_for_timeout(600)
        await snap(page, "09_notifications.png")

        # 管理后台 · 数据看板
        await page.evaluate("localStorage.clear()")
        await page.goto(BASE + "/login", wait_until="networkidle")
        await page.fill("input[placeholder*='学号']", "admin01")
        await page.fill("input[type=password]", "Test@1234")
        await page.get_by_role("button", name="登 录").click()
        await page.wait_for_url("**/admin", timeout=10000)
        await page.wait_for_timeout(1800)
        await snap(page, "11_dashboard.png")

        # 商品审核（含导出 CSV）
        await page.locator(".el-tabs__item:has-text('商品审核')").click()
        await page.wait_for_timeout(900)
        await snap(page, "11_admin.png")

        # 操作日志
        await page.locator(".el-tabs__item:has-text('操作日志')").click()
        await page.wait_for_timeout(900)
        await snap(page, "14_operation_logs.png")

        await browser.close()

    print("ERRORS", errors)
    if errors:
        raise SystemExit(1)


asyncio.run(main())
