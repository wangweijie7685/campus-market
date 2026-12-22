# -*- coding: utf-8 -*-
"""把 tools/gen_images/ 下按生成顺序命名的商品原图，裁掉底部水印并压缩为
backend/src/main/resources/static/images/items/item-01.jpg ~ item-18.jpg。

对应关系（按生成时间先后，与 DataInitializer 中 items 数组顺序一致）：
01 Java 程序设计教材   02 数据结构与算法     03 高等数学上下册     04 机械键盘
05 罗技无线鼠标        06 iPad 保护壳套      07 山地自行车         08 折叠电动车
09 LED 护眼台灯        10 收纳箱三件套       11 英语四级真题集     12 蓝牙音箱
13 篮球                14 尤克里里 23 寸     15 Linux 入门         16 27 寸显示器
17 宿舍小书桌          18 民谣吉他

用法：python tools/build_item_images.py
"""
import os
import shutil
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, "gen_images")
DST = os.path.join(ROOT, "..", "backend", "src", "main", "resources", "static", "images", "items")
SIZE = 640          # 输出边长（列表缩略图 48px、详情大图 220px 都够用）
CROP_BOTTOM = 90    # 裁掉底部 90px，去掉右下角平台标识
JPEG_QUALITY = 82


def main():
    os.makedirs(DST, exist_ok=True)
    files = [f for f in os.listdir(SRC) if f.lower().endswith(".png")]
    files.sort(key=lambda f: os.path.getmtime(os.path.join(SRC, f)))
    assert len(files) == 18, f"期望 18 张原图，实际 {len(files)} 张"
    for idx, fn in enumerate(files, start=1):
        im = Image.open(os.path.join(SRC, fn)).convert("RGB")
        w, h = im.size
        # 1) 去掉底部水印条
        im = im.crop((0, 0, w, h - CROP_BOTTOM))
        # 2) 居中裁成正方形
        s = min(im.size)
        left = (im.width - s) // 2
        top = (im.height - s) // 2
        im = im.crop((left, top, left + s, top + s))
        # 3) 缩放到 640 并保存
        im = im.resize((SIZE, SIZE), Image.LANCZOS)
        out = os.path.join(DST, f"item-{idx:02d}.jpg")
        im.save(out, "JPEG", quality=JPEG_QUALITY, optimize=True)
        print(f"item-{idx:02d}.jpg <- {fn} ({os.path.getsize(out)//1024} KB)")


if __name__ == "__main__":
    main()
