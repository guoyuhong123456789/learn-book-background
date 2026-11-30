# AGENTS.md

## 项目概览
- Spring Boot 4.1.2 + Maven 项目（`pom.xml`），Java 17，坐标 `com.learn:javacode`。
- 定位：笔记（Note）+ 分类（Category）+ 标签（Tag）的后端 REST 服务，只提供 API，前端在 `../` 的另一个仓库。
- 依赖：`spring-boot-starter-webmvc`、`spring-boot-starter-data-jpa`、`mysql-connector-j`（runtime）、`spring-boot-starter-webmvc-test`（test）。
- 入口：`src/main/java/com/learn/javacode/JavacodeApplication.java`。

## 目录结构
```
src/main/java/com/learn/javacode/
├── controller/   # NoteController、CategoryController、TagController、ImportController、HealthController、GlobalExceptionHandler
├── service/      # NoteService、CategoryService、TagService、ImportService、IdService
├── repository/   # JpaRepository 接口（NoteRepository 等）
├── entity/       # JPA 实体（Note、Category、Tag）
├── dto/          # record 形式的 XxxRequest / XxxDto
└── core/         # HelloAgentsLLM
src/main/resources/application.yaml   # 端口、MySQL 连接、JPA 配置
src/test/java/com/learn/javacode/     # JUnit 5 测试
```

## 代码约定
- 分层：Controller 只做参数接收和转调，业务逻辑放 Service，数据访问放 Repository。
- DTO 用 `record`，并提供 `static XxxDto from(Entity)`；写入参数用 `XxxRequest`，Controller 不直接暴露实体。
- 依赖注入用构造器注入 + `private final`，不用 `@Autowired`，不用 Lombok。
- 读写事务：查询 `@Transactional(readOnly = true)`，写操作 `@Transactional`。
- 主键是字符串，新增时用 `IdService.newId("note")` 这类前缀生成。
- 业务异常抛 `ResponseStatusException(HttpStatus.XXX, "中文提示")`，由 `GlobalExceptionHandler` 统一返回 `{"message": "..."}`。
- 实体用 JPA 注解，列名写 `@Column(name = "snake_case")`；需要关联数据时在 Repository 上加 `@EntityGraph`。
- 面向用户的文案、异常信息、注释用中文。

## 命令（Windows）
在仓库根目录使用 Maven wrapper：
- 运行应用：`.\mvnw.cmd spring-boot:run`
- 编译：`.\mvnw.cmd -DskipTests compile`
- 打包：`.\mvnw.cmd package`
- 全部测试：`.\mvnw.cmd test`
- 单个测试类：`.\mvnw.cmd -Dtest=JavacodeApplicationTests test`
- 单个测试方法：`.\mvnw.cmd -Dtest=JavacodeApplicationTests#contextLoads test`
- 清理：`.\mvnw.cmd clean`

Unix shell 用 `mvnw`，Windows 优先 `mvnw.cmd`。

## 运行时配置
- `application.yaml`：`server.port: 8080`；MySQL `jdbc:mysql://localhost:3306/learn_book`（root/123456，时区 Asia/Shanghai）；`ddl-auto: update`；`open-in-view: false`。
- `application.properties`：只设置 `spring.application.name=javacode`。
- 日志用 Log4j2：`log4j2-spring.xml` 控制输出格式和级别（`com.learn.javacode` 为 debug），`spring-boot-starter-logging` 已在 pom 中排除。
- 数据库连接信息不要随意改动，需要变更时先说明原因。
- 没有 CI、lint、格式化或代码生成流程；提交前至少保证 `.\mvnw.cmd -DskipTests compile` 通过。

## OpenCode 配置
- `opencode.json`：项目默认模型 `deepseek/deepseek-flash`，git 危险命令前询问。
- `.opencode/agents/java-dev.md`：本项目代码生成用 primary agent，含技术栈与代码约定。
- `.opencode/commands/`：`/gen-crud`、`/test`、`/review` 三个常用命令。
- 全局 ACP 接入配置在 `~/.jetbrains/acp.json`（IDEA 2025.3+ 的 AI Chat 中显示为 “OpenCode v2 (DeepSeek)”）。

## 参考文件
- 构建：`pom.xml`、`mvnw`、`mvnw.cmd`
- 说明：`README.md`、`HELP.md`（Spring Initializr 生成的通用内容）
