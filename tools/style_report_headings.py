"""为实验报告的章节标题套用 Word 标题样式。"""
import json
import subprocess

SKILL = r"E:/development/WorkBuddy/resources/app.asar.unpacked/resources/plugins/workbuddy-builtin/skills/workbuddy-local-office-edit"
DOC = r"E:/workbuddy/2026-12-14-12-40-10/campus-market/实验报告_校园二手交易平台.docx"

HEADINGS = [
    ("一、实验目的", 1),
    ("二、知识点", 1),
    ("三、实验内容", 1),
    ("3.1 系统功能架构与核心数据表概览", 2),
    ("3.2 前后端分离工程目录结构与 README.md 说明", 2),
    ("3.3 核心功能页面实现与交互说明", 2),
    ("3.4 Git 本地版本管控与提交日志", 2),
    ("四、实验结果与分析", 1),
    ("4.1 核心功能页面验收测试", 2),
    ("4.2 AI 协作开发（Vibe Coding）调试中遇到的问题与解决", 2),
    ("4.3 实训总结与后续改进方向", 2),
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


for text, level in HEADINGS:
    found = call("doc_find", {"file_id": DOC, "text": text})
    locs = found.get("locations") or []
    if len(locs) != 1:
        raise RuntimeError(f"heading locate failed: {text} -> {locs}")
    loc = locs[0]
    call("doc_modify_paragraph", {
        "file_id": DOC,
        "ranges": [{"begin": loc["begin"], "end": loc["end"]}],
        "heading_lvl": level,
    })
    print("STYLED", text, "H" + str(level))
