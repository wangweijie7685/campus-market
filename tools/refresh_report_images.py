# -*- coding: utf-8 -*-
"""刷新实验报告内嵌的 11 张配图：按图题定位，替换为新版 screenshots/*.png，
并按新图宽高比修正显示高度（宽度保持不变，防止变形/溢出）。
备份到 backups/实验报告_before_refresh.docx。
用法：python tools/refresh_report_images.py
"""
import io
import os
import shutil
import docx
from PIL import Image
from docx.oxml.ns import qn
from docx.shared import Emu

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
DOC = os.path.join(ROOT, "实验报告_校园二手交易平台.docx")
SHOTS = os.path.join(ROOT, "screenshots")
BAK = os.path.join(ROOT, "backups")

# 图题序号 -> 截图文件
MAP = {
    "1": "00_architecture.png",
    "2": "02_structure_readme.png",
    "3": "fig03_register_login.png",
    "4": "fig04_items_search_page.png",
    "5": "fig05_add_edit_delete.png",
    "6": "12_git_log.png",
    "7": "fig07_mine_admin.png",
    "8": "11_dashboard.png",
    "9": "14_operation_logs.png",
    "10": "13_detail_comments.png",
    "11": "09_notifications.png",
}


def main():
    os.makedirs(BAK, exist_ok=True)
    bak = os.path.join(BAK, "实验报告_before_refresh.docx")
    if not os.path.exists(bak):
        shutil.copyfile(DOC, bak)
    d = docx.Document(DOC)
    paras = d.paragraphs
    done = []
    for i, p in enumerate(paras):
        if "graphicData" not in p._p.xml:
            continue
        cap = paras[i + 1].text.strip() if i + 1 < len(paras) else ""
        # 图题形如 "图 8 管理后台数据看板..."
        num = cap.replace("图", " ").split()[0] if cap.startswith("图") else ""
        if num not in MAP:
            raise RuntimeError(f"无法识别图题序号: {cap!r}")
        img_path = os.path.join(SHOTS, MAP[num])
        with open(img_path, "rb") as f:
            blob = f.read()
        w, h = Image.open(img_path).size

        # 替换图片二进制
        rid = p._p.xpath(".//a:blip/@r:embed")[0]
        part = d.part.related_parts[rid]
        part._blob = blob

        # 按新宽高比修正显示高度
        inline = p._p.xpath(".//wp:inline")[0]
        extent = inline.find(qn("wp:extent"))
        cx = int(extent.get("cx"))
        cy = int(round(cx * h / w))
        extent.set("cy", str(cy))
        ext = inline.xpath(".//a:ext")[0]
        ext.set("cx", str(cx))
        ext.set("cy", str(cy))
        done.append((f"图 {num}", MAP[num], f"{w}x{h}", cx, cy))

    d.save(DOC)
    for row in done:
        print("REFRESHED", row)
    print("total", len(done))


if __name__ == "__main__":
    main()
