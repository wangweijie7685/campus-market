"""新增高级功能的端到端验证（Playwright + Edge）。
运行前：后端已启动（默认 8081），前端 dev 已启动（5174，VITE_API_TARGET 指向后端）。
"""
import asyncio, os, json
from playwright.async_api import async_playwright

BASE = os.environ.get("CM_BASE", "http://127.0.0.1:5174")
SHOTS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "screenshots")
EDGE = r"C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe"

async def login(page, username):
    await page.goto(BASE + "/login", wait_until="networkidle")
    await page.locator('input[placeholder*="学号"]').fill(username)
    await page.locator('input[placeholder*="密码"]').fill("Test@1234")
    await page.get_by_role("button", name="登 录").click()
    await page.wait_for_function("location.pathname !== '/login'", timeout=8000)
    await page.wait_for_load_state("networkidle")

async def main():
    async with async_playwright() as p:
        b = await p.chromium.launch(executable_path=EDGE, headless=True)
        ctx = await b.new_context(viewport={"width": 1440, "height": 900}, locale="zh-CN")
        page = await ctx.new_page()
        errs = []
        page.on("pageerror", lambda e: errs.append(str(e)))
        page.on("console", lambda m: errs.append("console:" + m.text) if m.type == "error" else None)

        # 1) 学生登录
        await login(page, "2024001")
        await page.wait_for_timeout(800)

        hot = await page.locator(".hot-tag").count()
        fav_btns = await page.locator(".el-table__row button:has-text('收藏')").count()
        print("HOT_TAGS", hot, "| FAV_BTN_ROWS", fav_btns)

        # 2) 收藏一个商品（第 1 行）
        first_fav = page.locator(".el-table__row").first.locator("button:has-text('收藏')")
        await first_fav.click()
        await page.wait_for_timeout(700)
        txt = await page.locator(".el-table__row").first.locator("button:has-text('收藏')").inner_text()
        print("AFTER_FAV_BTN", txt.strip())

        # 3) 打开详情弹窗（第 1 行 详情）
        await page.locator(".el-table__row").first.locator("button:has-text('详情')").click()
        await page.wait_for_timeout(900)
        dlg = page.locator(".el-dialog:visible")
        cnt_before = await dlg.locator(".comment-item").count()
        print("COMMENTS_BEFORE", cnt_before)
        await dlg.locator("textarea").fill("端到端测试留言：请问还能便宜点吗？")
        await dlg.locator("button:has-text('发表留言')").click()
        await page.wait_for_timeout(900)
        cnt_after = await dlg.locator(".comment-item").count()
        print("COMMENTS_AFTER", cnt_after)
        await page.screenshot(path=os.path.join(SHOTS, "13_detail_comments.png"))
        await page.keyboard.press("Escape")
        await page.wait_for_timeout(400)

        # 4) 个人中心：我的收藏 + 消息通知
        await page.goto(BASE + "/mine", wait_until="networkidle")
        await page.wait_for_timeout(800)
        fav_tab = await page.locator(".el-tabs__item:has-text('我的收藏')").inner_text()
        print("MINE_FAV_TAB", fav_tab.strip())
        await page.screenshot(path=os.path.join(SHOTS, "08_mine_favorites.png"))
        await page.locator(".el-tabs__item:has-text('消息通知')").click()
        await page.wait_for_timeout(600)
        n_items = await page.locator(".notify-item").count()
        unread = await page.locator(".notify-item.unread").count()
        print("NOTIFY_ITEMS", n_items, "UNREAD", unread)
        await page.screenshot(path=os.path.join(SHOTS, "09_notifications.png"))

        # 5) 管理员：数据看板 + 操作日志
        await page.evaluate("localStorage.clear()")
        await login(page, "admin01")
        await page.wait_for_timeout(600)
        bell = await page.locator(".bell-badge").count()
        print("BELL_PRESENT", bell)
        await page.goto(BASE + "/admin", wait_until="networkidle")
        await page.wait_for_timeout(1800)
        canvas = await page.locator("canvas").count()
        print("ADMIN_CANVAS", canvas)
        await page.screenshot(path=os.path.join(SHOTS, "11_dashboard.png"), full_page=True)
        stats_txt = await page.locator(".mini-stats").inner_text()
        print("MINI_STATS", " ".join(stats_txt.split())[:100])

        await page.locator(".el-tabs__item:has-text('操作日志')").click()
        await page.wait_for_timeout(900)
        log_rows = await page.locator(".el-table__row").count()
        print("LOG_ROWS", log_rows)
        await page.screenshot(path=os.path.join(SHOTS, "14_operation_logs.png"))

        print("PAGE_ERRORS", errs[:8])
        await b.close()

asyncio.run(main())
