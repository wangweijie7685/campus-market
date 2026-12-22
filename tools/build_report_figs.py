# -*- coding: utf-8 -*-
"""把最新单张验收截图拼成报告用的组合图（fig03 / fig04 / fig05 / fig07）。

统一风格：宽 620px 白底，每块顶部一行深灰标题（微软雅黑 18px），下面紧跟等比缩放的整宽截图。
用法：python tools/build_report_figs.py（先运行 tools/capture_final.py 刷新单张截图）
"""
import os
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
SHOTS = os.path.join(HERE, "..", "screenshots")
W = 620
BAR_H = 40          # 标题栏高度
GAP = 6             # 块与块之间的空白

FIGS = {
    "fig03_register_login.png": [
        ("用户注册页", "03_register.png"),
        ("用户登录页", "03_login.png"),
    ],
    "fig04_items_search_page.png": [
        ("商品广场（登录后）", "04_items_logged.png"),
        ("关键字搜索结果", "05_search.png"),
        ("后端分页第 2 页", "06_pagination.png"),
    ],
    "fig05_add_edit_delete.png": [
        ("发布闲置商品弹窗", "09_add_dialog.png"),
        ("编辑商品回显弹窗", "07_edit_dialog.png"),
        ("删除二次确认弹窗", "08_delete_confirm.png"),
    ],
    "fig07_mine_admin.png": [
        ("个人中心", "10_mine.png"),
        ("管理员后台", "11_admin.png"),
    ],
}


def load_font():
    for p in (r"C:/Windows/Fonts/msyh.ttc", r"C:/Windows/Fonts/msyhbd.ttc", r"C:/Windows/Fonts/simhei.ttf"):
        if os.path.exists(p):
            return ImageFont.truetype(p, 18)
    return ImageFont.load_default()


def main():
    font = load_font()
    for out_name, parts in FIGS.items():
        imgs = []
        for label, fn in parts:
            im = Image.open(os.path.join(SHOTS, fn)).convert("RGB")
            h = round(im.height * W / im.width)
            imgs.append((label, im.resize((W, h), Image.LANCZOS)))
        total_h = sum(BAR_H + im.height for _, im in imgs) + GAP * (len(imgs) - 1)
        canvas = Image.new("RGB", (W, total_h), "white")
        dr = ImageDraw.Draw(canvas)
        y = 0
        for label, im in imgs:
            dr.text((6, y + 8), label, fill=(48, 49, 51), font=font)
            y += BAR_H
            canvas.paste(im, (0, y))
            y += im.height + GAP
        canvas.save(os.path.join(SHOTS, out_name), optimize=True)
        print(out_name, canvas.size, f"{os.path.getsize(os.path.join(SHOTS, out_name)) // 1024} KB")


if __name__ == "__main__":
    main()
