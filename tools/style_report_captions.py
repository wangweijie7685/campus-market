"""将实验报告的图题、表题设置为居中。"""
import json
import subprocess

SKILL = r"E:/development/WorkBuddy/resources/app.asar.unpacked/resources/plugins/workbuddy-builtin/skills/workbuddy-local-office-edit"
DOC = r"E:/workbuddy/2026-12-14-12-40-10/campus-market/实验报告_校园二手交易平台.docx"

CAPTIONS = [
    "表 1 校园二手交易平台核心技术栈与工具清单",
    "表 2 MySQL 核心业务数据表概览",
    "表 3 系统核心功能页面验收测试记录表",
    "图 1 校园二手交易平台系统功能模块架构图",
    "图 2 前后端分离工程目录结构与 README.md 文档预览截图",
    "图 3 用户注册页与用户登录页功能实现截图",
    "图 4 闲置商品广场列表、关键字搜索与后端分页功能页面截图",
    "图 5 商品新增表单、编辑回显与删除确认弹窗功能实现截图",
    "图 6 本地 Git 仓库分阶段代码提交日志（Commits）截图",
    "图 7 个人中心与管理员后台验收截图",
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


for text in CAPTIONS:
    found = call("doc_find", {"file_id": DOC, "text": text})
    locs = found.get("locations") or []
    if len(locs) != 1:
        raise RuntimeError(f"caption locate failed: {text} -> {locs}")
    loc = locs[0]
    call("doc_modify_paragraph", {
        "file_id": DOC,
        "ranges": [{"begin": loc["begin"], "end": loc["end"]}],
        "jc": "center",
    })
    print("CENTERED", text)
