# 新增 Spring Boot 后端接口

## 适用场景

接口已在 `docs/05-接口清单.md` 中定义，需要实现。

## 模板

```text
请使用 api-development 技能，实现接口：【方法 路径】。
依据：docs/05-接口清单.md、docs/04-权限.md。
完成后告诉我改了哪些文件，并帮我运行对应的 MockMvc 测试验证。
```

## 真实用过的版本

```text
请使用 api-development 技能，实现接口：GET /api/items。
依据：docs/05-接口清单.md、docs/04-权限.md。
keyword/categoryId/status 为可选条件，page 从 0 开始，size 默认 8。
必须返回 total/pages，列表项不得包含用户密码字段。
```

## 效果记录

初版漏写 `sellerId` 条件，个人中心无法按卖家过滤；在提示词中补充可选参数列表后一次通过。
