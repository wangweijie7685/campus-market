# -*- coding: utf-8 -*-
"""第二轮优化：向实验报告补充进阶功能章节、截图、数据表与验收用例（保留原模板格式）。"""
import os
from copy import deepcopy
from docx import Document
from docx.shared import Inches
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.text.paragraph import Paragraph
from docx.table import _Row

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DOC = os.path.join(ROOT, "实验报告_校园二手交易平台.docx")
SHOTS = os.path.join(ROOT, "screenshots")

doc = Document(DOC)


def find_para(prefix, style=None):
    for p in doc.paragraphs:
        if p.text.strip().startswith(prefix) and (style is None or p.style.name == style):
            return p
    raise RuntimeError("paragraph not found: " + prefix)


def set_text(p, text):
    runs = p.runs
    if not runs:
        p.add_run(text)
        return p
    runs[0].text = text
    for r in runs[1:]:
        r._r.getparent().remove(r._r)
    return p


def clone_para(tpl, text, before_el=None):
    new = deepcopy(tpl._p)
    p = Paragraph(new, tpl._parent)
    set_text(p, text)
    if before_el is not None:
        before_el.addprevious(new)
    return p


def add_image(before_el, filename, width_in=6.0):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.add_run().add_picture(os.path.join(SHOTS, filename), width=Inches(width_in))
    before_el.addprevious(p._p)
    return p


def cell_set(cell, text):
    p = cell.paragraphs[0]
    set_text(p, text)


def append_row(table, values):
    tpl_tr = table.rows[-1]._tr
    new_tr = deepcopy(tpl_tr)
    table._tbl.append(new_tr)
    row = _Row(new_tr, table)
    for i, v in enumerate(values):
        cell_set(row.cells[i], v)


# ---------- 1. 文字同步 ----------
set_text(find_para("本项目遵循统一技术栈与工程规范"),
         "本项目遵循统一技术栈与工程规范，前后端独立部署运行并通过 RESTful API 通信。项目源码托管于 GitHub 公开仓库 "
         "wangweijie7685/campus-market （https://github.com/wangweijie7685/campus-market），包含前后端完整源码、"
         "SQL 初始化脚本、README.md 与 20 余次分阶段真实提交记录（基础版本 + 第二轮进阶优化）。核心技术栈如表 1 所示。")

set_text(find_para("数据存储层面，本项目建立 campus_market 数据库"),
         "数据存储层面，本项目建立 campus_market 数据库，通过 8 张业务表（4 张基础表 + 第二轮新增的 4 张进阶表）支撑全部功能，"
         "表间通过用户 ID 与分类 ID 建立清晰关联，核心数据表概览如表 2 所示（完整建表语句见仓库 sql/campus_market.sql）。")

set_text(find_para("开发全过程在本地初始化 Git 仓库"),
         "开发全过程在本地初始化 Git 仓库并通过 .gitignore 忽略 target/、node_modules/、uploads/、日志与临时编译文件。"
         "每完成一个里程碑（初始化项目骨架、导入数据库脚本、完成注册登录、实现商品 CRUD 与前端页面联调、添加 E2E 测试与截图、"
         "第二轮七项进阶优化）均按「类型(范围): 说明」规范提交，共形成 20 余次有意义的 Commit，并全部推送至 GitHub 公开仓库 "
         "wangweijie7685/campus-market，远程仓库可见完整分阶段记录，如图 6 所示。")

# ---------- 2. 表 1、表 2 追加行 ----------
t1, t2 = doc.tables[1], doc.tables[2]
append_row(t1, ("进阶特性（AOP）", "Spring AOP + 自定义 @OpLog 注解",
                "环绕通知自动记录操作人、模块、动作、参数摘要、IP、耗时与结果，形成审计日志"))
append_row(t1, ("数据可视化", "ECharts 6",
                "管理后台渲染分类环形图、状态环形图、近 7 天趋势折线图、价格区间柱状图"))
append_row(t2, ("favorites（收藏表）", "id、用户ID、商品ID、收藏时间",
                "收藏关系表，(user_id, item_id) 联合唯一约束防止重复收藏，支撑“我的收藏”"))
append_row(t2, ("item_comments（留言表）", "id、商品ID、用户ID、昵称、留言内容、时间",
                "商品详情页的留言评论，发表成功后自动给卖家推送站内通知"))
append_row(t2, ("notifications（通知表）", "id、接收人ID、类型、标题、正文、是否已读",
                "预约、订单状态变更、审核结果、留言四类站内消息，顶栏铃铛展示未读数"))
append_row(t2, ("operation_logs（操作日志表）", "id、操作人、模块、动作、参数摘要、IP、耗时、是否成功",
                "由 AOP 切面自动写入的审计日志，支撑后台“操作日志”分页查询"))

# ---------- 3. 新增 3.5 章节 ----------
anchor = find_para("四、实验结果与分析")
body_tpl = find_para("（2）闲置商品列表、模糊搜索与分页页面")
cap_tpl = find_para("图 4 闲置商品广场列表")

h35 = clone_para(find_para("3.4 Git 版本管控与远程仓库提交日志", "Heading 2"),
                 "3.5 第二轮进阶优化：七项增强功能的实现", anchor._p)
clone_para(body_tpl,
           "在基础版通过验收后，针对“功能偏简单、缺少亮点”的反馈，在不改变原有分层架构的前提下做了第二轮增量优化：新增 favorites、"
           "item_comments、notifications、operation_logs 四张业务表，落地七项进阶能力——① 管理后台 ECharts 数据看板（分类环形图、"
           "状态环形图、近 7 天发布/预约趋势双折线图、价格区间柱状图共 4 张图表与 9 项指标）；② 基于 Spring AOP 与自定义 @OpLog 注解的"
           "操作日志审计；③ 预约、订单状态变更、审核、留言触发的站内通知与顶栏未读红点；④ 商品收藏与留言评论；⑤ 搜索升级（最低价/"
           "最高价区间、价格升降序、热门搜索词）；⑥ 商品图片上传（UUID 文件名 + 类型/大小校验 + 静态资源映射）；⑦ 商品清单 CSV 导出"
           "（UTF-8 BOM 防乱码）。其中操作日志采用 @Around 环绕通知统一拦截标注了 @OpLog 的方法，自动记录操作人、模块、动作、参数摘要、"
           "IP、耗时与成功状态，日志写入放在 finally 中并吞掉异常，保证审计逻辑不会反过来影响主业务。", anchor._p)

add_image(anchor._p, "11_dashboard.png")
clone_para(cap_tpl, "图 8 管理后台数据看板（ECharts 四图表）运行截图", anchor._p)

clone_para(body_tpl,
           "操作日志与站内通知是本轮“工程感”最强的两块。日志切面通过 RequestContextHolder 从当前请求中取出 JWT 拦截器写入的用户名与"
           "来源 IP（优先 X-Forwarded-For），ItemRequest 重写了 toString() 让日志摘要显示为“商品[Java 程序设计教材（第3版）, 价格=18.0]”，"
           "比默认的对象哈希可读得多；通知则由预约、订单状态变更、商品审核、发表留言四个业务动作触发，并按接收人隔离查询与已读状态，"
           "如图 9 所示。", anchor._p)

add_image(anchor._p, "14_operation_logs.png")
clone_para(cap_tpl, "图 9 基于 Spring AOP 的操作日志审计页面截图", anchor._p)

clone_para(body_tpl,
           "收藏接口设计为 toggle（POST /api/favorites/{itemId} 一次收藏、再调用一次取消），前端进入列表时并行拉取一次 /favorites/ids "
           "缓存为集合，避免逐行请求接口；留言评论嵌套在商品详情弹窗中，提交后即时刷新列表并给卖家推送一条 COMMENT 类型通知，如图 10 所示。",
           anchor._p)

add_image(anchor._p, "13_detail_comments.png")
clone_para(cap_tpl, "图 10 商品详情弹窗中的收藏与留言评论功能截图", anchor._p)

clone_para(body_tpl,
           "个人中心新增“我的收藏”与“消息通知”两个标签页，后者按通知类型（订单/留言/审核/系统）展示未读与已读状态，支持单条点击已读与"
           "“全部标为已读”，顶栏铃铛的未读红点随之实时刷新，如图 11 所示。", anchor._p)

add_image(anchor._p, "09_notifications.png")
clone_para(cap_tpl, "图 11 站内消息通知（预约/审核/系统通知）页面截图", anchor._p)

# ---------- 4. 新增 4.2 进阶功能验收测试（原 4.2 / 4.3 顺延） ----------
old42 = find_para("4.2 AI 协作开发（Vibe Coding）")
old43 = find_para("4.3 实训总结与后续改进方向", "Heading 2")
set_text(old42, "4.3 AI 协作开发（Vibe Coding）调试中遇到的问题与解决")
set_text(old43, "4.4 实训总结与后续改进方向")

h42 = clone_para(find_para("4.1 核心功能页面验收测试", "Heading 2"),
                 "4.2 进阶功能验收测试", old42._p)
clone_para(find_para("在本地 JDK 21 + MySQL 5.7.26 + Node.js 环境下启动前后端工程"),
           "针对第二轮新增的七项功能，另外编写了 Playwright 脚本 tools/e2e_upgrade.py 做端到端验收（热搜标签数量、收藏状态切换、留言条数变化、"
           "我的收藏与通知未读数、看板 canvas 数量、操作日志行数），并结合人工界面操作逐项核对，测试结果如表 4 所示，全程页面控制台无报错。",
           old42._p)
cap4 = clone_para(find_para("表 3 系统核心功能页面验收测试记录表"),
                  "表 4 进阶功能验收测试记录表", old42._p)

# 以表 3 为模板复制出表 4
tbl3 = doc.tables[3]._tbl
new_tbl = deepcopy(tbl3)
cap4._p.addnext(new_tbl)
# 用 python-docx 重新拿到表 4 对象（位于最后一个 tbl 之前，这里按顺序重新读取）
from docx.table import Table
tables = doc.tables
t4 = None
for t in tables:
    if t.rows[0].cells[0].text.strip() == "测试编号" and t is not tables[3]:
        t4 = t
if t4 is None:
    raise RuntimeError("table 4 not found")
# 只保留表头 + 第 1 行作为行模板
while len(t4.rows) > 2:
    t4._tbl.remove(t4.rows[-1]._tr)
rows4 = [
    ("TC-07", "管理后台数据看板", "admin01 登录后默认进入“数据看板”", "4 张 ECharts 图表（分类/状态/近 7 天趋势/价格区间）与 9 项指标正常渲染，canvas 数量=4", "通过"),
    ("TC-08", "AOP 操作日志", "发布、编辑、审核商品并导出 CSV 后查看“操作日志”", "自动记录 10 条以上日志：操作人、模块、动作、参数摘要（如“商品[Java 程序设计教材（第3版）, 价格=18.0]”）、IP、耗时（ms）、结果", "通过"),
    ("TC-09", "站内通知", "2024002 预约商品后取消，查看卖家通知；通知页点“全部标为已读”", "卖家收到“新预约提醒”“订单状态更新”两条通知；未读数随已读实时减少", "通过"),
    ("TC-10", "收藏与留言", "登录 2024001 打开商品详情，点击收藏、发表留言", "按钮在“☆ 收藏 / ★ 已收藏”间切换；留言数 0→1 且卖家收到“新留言提醒”", "通过"),
    ("TC-11", "搜索升级", "排序选“价格从低到高”、填写最低价 20 最高价 60，点击热门搜索词“教材”", "结果按价格升序且全部落在 20~60 区间；热门词点击自动填入搜索框并查询", "通过"),
    ("TC-12", "图片上传与 CSV 导出", "发布弹窗上传图片并预览；管理员点击“导出商品清单 CSV”", "返回 /uploads/xxx 地址并可访问；CSV 含 UTF-8 BOM，Excel 打开中文正常，导出动作同时写入操作日志", "通过"),
]
# 第 1 行数据作为模板，改写成 TC-07，再追加其余 5 行
proto_tr = deepcopy(t4.rows[1]._tr)
for i, v in enumerate(rows4[0]):
    cell_set(t4.rows[1].cells[i], v)
for vals in rows4[1:]:
    new_tr = deepcopy(proto_tr)
    t4._tbl.append(new_tr)
    row = _Row(new_tr, t4)
    for i, v in enumerate(vals):
        cell_set(row.cells[i], v)

# ---------- 5. 4.3 问题清单追加 3 条（原 4.2） ----------
# 找到 (6) 那一段，在它后面逐条插入
p6 = find_para("（6）favicon 404 与 E2E 脚本语法错误")
items = [
    "（7）Spring Boot 4 的 AOP 依赖更名：按经验引入 spring-boot-starter-aop 时 Maven 解析不到 4.x 版本，核查后发现 Spring Boot 4 中该 starter 已更名为 spring-boot-starter-aspectj，替换依赖后 @Aspect 切面正常生效，操作日志随之写入数据库。",
    "（8）种子数据循环中 lambda 引用循环变量编译失败：DataInitializer 在 for 循环里用 lambda 引用循环变量 j，触发 “local variables referenced from a lambda expression must be final or effectively final”，在循环体内定义 final long targetId = ids[j] 后编译通过。",
    "（9）截图脚本选择器冲突：商品详情弹窗关闭后仍保留在 DOM 中，.el-dialog textarea 同时匹配到发布表单与留言输入框两个元素，Playwright 报 strict mode violation，将选择器限定为 .el-dialog:visible 作用域后恢复正常。",
]
cursor = p6._p
for txt in items:
    new_p = clone_para(p6, txt)
    cursor.addnext(new_p._p)
    cursor = new_p._p

# ---------- 6. 4.4 总结与后续改进 ----------
p_sum = find_para("通过本次《JavaEE 企业级开发》课程项目实践")
set_text(p_sum,
         "通过本次《JavaEE 企业级开发》课程项目实践，完整体验了从需求梳理、前后端分离工程搭建、页面交互验收、README 文档编写到 Git "
         "提交留痕的现代企业级开发闭环。系统界面清晰美观，核心增删改查、搜索分页、预约订单与后台审核功能运行稳定；在此之上又完成了"
         "ECharts 数据看板、AOP 操作日志、站内通知、收藏留言、搜索升级、图片上传与 CSV 导出七项进阶优化，使项目从“能跑通的课程作业”"
         "升级为结构完整、具备工程亮点的小型全栈应用，也显著增强了借助 AI 工具高效落地复杂系统的工程掌控力。")

p_next = find_para("目前系统仍可在以下方面持续完善")
set_text(p_next,
         "目前系统仍可在以下方面持续完善：一是在本地图片上传的基础上接入对象存储（OSS/MinIO）并增加图片压缩，便于多机部署与异地访问；"
         "二是为交易补充评价与信用积分体系，进一步完善校园二手交易闭环；三是将前后端与 MySQL 通过 Docker Compose 容器化部署至云服务器，"
         "提供公网在线访问地址与 HTTPS 支持。")

doc.save(DOC)
print("SAVED")
