"""把验收配图插入实验报告对应图题之前。"""
import json
import subprocess

SKILL = r"E:/development/WorkBuddy/resources/app.asar.unpacked/resources/plugins/workbuddy-builtin/skills/workbuddy-local-office-edit"
DOC = r"E:/workbuddy/2026-12-14-12-40-10/campus-market/实验报告_校园二手交易平台.docx"
SHOTS = r"E:/workbuddy/2026-12-14-12-40-10/campus-market/screenshots"

ITEMS = [
    ("图 1 校园二手交易平台系统功能模块架构图", "00_architecture.png", 620, 388),
    ("图 2 前后端分离工程目录结构与 README.md 文档预览截图", "02_structure_readme.png", 620, 470),
    ("图 3 用户注册页与用户登录页功能实现截图", "fig03_register_login.png", 620, 894),
    ("图 4 闲置商品广场列表、关键字搜索与后端分页功能页面截图", "fig04_items_search_page.png", 620, 1447),
    ("图 5 商品新增表单、编辑回显与删除确认弹窗功能实现截图", "fig05_add_edit_delete.png", 620, 1406),
    ("图 6 本地 Git 仓库分阶段代码提交日志（Commits）截图", "12_git_log.png", 620, 388),
    ("图 7 个人中心与管理员后台验收截图", "fig07_mine_admin.png", 620, 904),
]


def call(tool, args):
    proc = subprocess.run(
        ["python", "edsdk.py", "call", tool, "--json", json.dumps(args, ensure_ascii=False)],
        cwd=SKILL, capture_output=True, text=True, encoding="utf-8"
    )
    out = proc.stdout
    start, end = out.find("{"), out.rfind("}")
    if start < 0 or end < 0:
        raise RuntimeError(f"{tool} failed: {out}\n{proc.stderr}")
    data = json.loads(out[start:end + 1])
    if proc.returncode != 0 or data.get("ok") is False:
        raise RuntimeError(f"{tool} failed: {data}")
    return data


for caption, filename, w, h in ITEMS:
    found = call("doc_find", {"file_id": DOC, "text": caption})
    locs = found.get("locations") or []
    if len(locs) != 1:
        raise RuntimeError(f"caption locate failed: {caption} -> {locs}")
    idx = locs[0]["begin"]
    result = call("doc_insert_paragraph_with_text", {
        "file_id": DOC,
        "idx": idx,
        "runs": [{
            "type": "image",
            "image_path": f"{SHOTS}/{filename}",
            "w": w,
            "h": h,
        }],
        "paragraph_property": {"jc": "center"},
    })
    print("INSERTED", filename, "at", idx, "->", result.get("next_index"))
