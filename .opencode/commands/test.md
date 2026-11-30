---
description: 为指定类或当前改动补 JUnit 测试
agent: java-dev
---

为 `$ARGUMENTS` 编写测试；如果没有给参数，就针对当前 git 改动（`git diff HEAD --name-only`）里新增或修改的类。

要求：
- 使用 `spring-boot-starter-webmvc-test` 提供的 JUnit 5，需要时用 MockMvc / `@WebMvcTest`
- 测试放在 `src/test/java/com/learn/javacode` 下对应的包，类名 `XxxTest`
- 覆盖正常流程和至少一个异常分支，不要为了测试去改生产代码的接口
- 运行 `.\mvnw.cmd -Dtest=XxxTest test`，修到通过为止
