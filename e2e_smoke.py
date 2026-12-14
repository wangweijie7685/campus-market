import asyncio, json, os
from playwright.async_api import async_playwright

BASE = "http://127.0.0.1:5173"
SHOTS = r"E:/workbuddy/2026-12-14-12-40-10/campus-market/screenshots"
os.makedirs(SHOTS, exist_ok=True)

async def main():
    errors = []
    async with async_playwright() as p:
        browser = await p.chromium.launch(
            executable_path=r"C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe",
            headless=True)
        ctx = await browser.new_context(viewport={"width": 1440, "height": 900}, locale="zh-CN")
        page = await ctx.new_page()
        page.on("console", lambda m: errors.append("CONSOLE " + m.type + ": " + m.text) if m.type == "error" and "favicon" not in m.text else None)
        page.on("pageerror", lambda e: errors.append("PAGEERROR: " + str(e)) if str(e) not in ("cancel",) else None)

        # 1) 商品广场（公开）
        await page.goto(BASE + "/items", wait_until="networkidle")
        await page.wait_for_timeout(1200)
        rows = await page.locator(".el-table__row").count()
        print("STATS_CARDS", await page.locator(".stat-num").all_inner_texts())
        print("ITEM_ROWS", rows)
        assert rows > 0, "商品列表为空"
        await page.screenshot(path=SHOTS + "/temp_items.png", full_page=True)

        # 2) 注册页截图
        await page.goto(BASE + "/register", wait_until="networkidle")
        await page.wait_for_timeout(500)
        await page.screenshot(path=SHOTS + "/03_register_raw.png", full_page=True)

        # 3) 登录页截图
        await page.goto(BASE + "/login", wait_until="networkidle")
        await page.wait_for_timeout(500)
        await page.screenshot(path=SHOTS + "/03_login_raw.png", full_page=True)

        # 4) 登录学生
        await page.fill("input[placeholder*='学号']", "2024001")
        await page.fill("input[type=password]", "Test@1234")
        await page.get_by_role("button", name="登 录").click()
        await page.wait_for_url("**/items", timeout=10000)
        await page.wait_for_timeout(1200)
        print("LOGIN_OK", await page.locator(".user-name").inner_text())

        # 5) 搜索 Java
        await page.fill("input[placeholder*='搜索闲置']", "Java")
        await page.get_by_role("button", name="查询").click()
        await page.wait_for_timeout(1000)
        print("SEARCH_ROWS", await page.locator(".el-table__row").count())
        await page.screenshot(path=SHOTS + "/04_search.png", full_page=True)
        # reset
        await page.get_by_role("button", name="重置").click()
        await page.wait_for_timeout(800)

        # 6) 发布商品弹窗
        await page.get_by_role("button", name="发布闲置商品").click()
        await page.wait_for_timeout(500)
        await page.screenshot(path=SHOTS + "/05_add_dialog.png", full_page=True)
        # fill and submit
        await page.locator(".el-dialog input[placeholder*='Java']").fill("E2E测试商品-高等数学辅导书")
        await page.locator(".el-dialog .el-select").first.click()
        await page.wait_for_timeout(400)
        await page.locator(".el-select-dropdown__item:visible").first.click()
        await page.locator(".el-dialog input[type=number]").fill("33")
        await page.locator(".el-dialog textarea").fill("端到端自动化测试发布的商品")
        await page.locator(".el-dialog__footer .el-button--primary").click()
        await page.wait_for_timeout(1500)
        print("AFTER_ADD_ROWS", await page.locator(".el-table__row").count())

        # 7) 编辑弹窗（本人的商品）
        edit_btns = page.get_by_role("button", name="编辑")
        if await edit_btns.count() > 0:
            await edit_btns.first.click()
            await page.wait_for_timeout(500)
            await page.screenshot(path=SHOTS + "/05_edit_dialog.png", full_page=True)
            await page.locator(".el-dialog__footer .el-button:not(.el-button--primary)").click()
            await page.wait_for_timeout(300)

        # 8) 删除确认弹窗
        del_btns = page.get_by_role("button", name="删除")
        if await del_btns.count() > 0:
            await del_btns.first.click()
            await page.wait_for_timeout(500)
            await page.screenshot(path=SHOTS + "/05_delete_confirm.png", full_page=True)
            try:
                await page.locator(".el-message-box .el-button").first.click(timeout=3000)
            except Exception:
                pass
            await page.wait_for_timeout(500)

        # 9) 个人中心
        await page.goto(BASE + "/mine", wait_until="networkidle")
        await page.wait_for_timeout(1000)
        print("MINE_ROWS", await page.locator(".el-table__row").count())
        await page.screenshot(path=SHOTS + "/temp_mine.png", full_page=True)

        # 10) 管理员后台
        await page.evaluate("localStorage.clear()")
        await page.goto(BASE + "/login", wait_until="networkidle")
        await page.fill("input[placeholder*='学号']", "admin01")
        await page.fill("input[type=password]", "Test@1234")
        await page.get_by_role("button", name="登 录").click()
        await page.wait_for_url("**/admin", timeout=10000)
        await page.wait_for_timeout(1500)
        print("ADMIN_PENDING_ROWS", await page.locator(".el-table__row").count())
        await page.screenshot(path=SHOTS + "/temp_admin.png", full_page=True)

        await browser.close()

    print("ERRORS", json.dumps(errors, ensure_ascii=False))
    if errors:
        raise SystemExit(1)

asyncio.run(main())
