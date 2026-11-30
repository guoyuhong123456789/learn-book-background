---
description: 为一个新资源生成 Entity/Repository/DTO/Service/Controller 全套 CRUD
agent: java-dev
---

在 `com.learn.javacode` 下为资源 `$ARGUMENTS` 生成完整后端代码：Entity、Repository、Request/Dto、Service、Controller，接口前缀 `/api/<资源名复数>`。

要求：
- 严格遵循 AGENTS.md 和 java-dev agent 里的分层、record DTO、构造器注入、中文异常提示约定
- 列表和详情返回 Dto，写接口接收 Request，Controller 不直接暴露实体
- 主键用 `IdService.newId("前缀")` 生成，写操作加 `@Transactional`
- 生成后运行 `.\mvnw.cmd -DskipTests compile` 确认编译通过
- 最后列出新增/修改的文件，并给出每个接口的一句话说明和示例请求
