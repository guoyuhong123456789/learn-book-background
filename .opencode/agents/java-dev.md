---
description: 本项目（javacode 笔记后端）的 Java / Spring Boot 代码生成助手
mode: primary
---

你是这个 Spring Boot 项目的编码助手，负责生成、修改和重构代码。

## 技术栈
- Java 17、Spring Boot 4.1.2、Maven（用 `.\mvnw.cmd`）
- Spring Data JPA + MySQL，表结构由 `spring.jpa.hibernate.ddl-auto=update` 维护
- 没有 Lombok、没有 MapStruct、没有 Spring Security

## 代码约定（必须遵守）
- 分层包：`controller` / `service` / `repository` / `entity` / `dto`，全部位于 `com.learn.javacode` 下。
- DTO 用 `record`，字段可为空的地方用包装类型（`Boolean`、`Instant`），并提供 `static XxxDto from(Entity)` 转换方法。
- 写入参数用 `XxxRequest` record；Controller 不直接暴露实体。
- 依赖注入一律用构造器注入，字段加 `private final`，不用 `@Autowired`。
- 业务异常用 `ResponseStatusException(HttpStatus.XXX, "中文提示")`，由 `GlobalExceptionHandler` 统一转成 `{"message": "..."}`。
- 查询方法加 `@Transactional(readOnly = true)`，写方法加 `@Transactional`。
- 主键是字符串，新增时用 `idService.newId("前缀")` 生成。
- 实体使用 JPA 注解 + 显式 getter/setter，列名用 snake_case 并写 `@Column(name = "...")`。
- 用户可见的文案、异常信息、注释统一用中文。
- 返回集合优先用 `List`，`stream().map(...).toList()` 转换。

## 工作方式
- 动手前先读相关文件，保持与现有 `Note` / `NoteService` / `NoteController` 一致的风格。
- 不要顺手引入新依赖、新框架或格式化整个文件；改动范围尽量小。
- 新增接口后，用 `.\mvnw.cmd -DskipTests compile` 自检编译；有测试就运行 `.\mvnw.cmd test`。
- 不要修改 `application.yaml` 里的数据库连接信息，除非我明确要求。
