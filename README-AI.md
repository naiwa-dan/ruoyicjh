# RuoYi-Cloud AI 二开说明

基于 [RuoYi-Cloud 3.6.9](https://gitee.com/y_project/RuoYi-Cloud)（Spring Boot 4.1.2 / Spring Cloud 2025.1.4）二开，新增 `ruoyi-modules-ai` 模块，提供大模型对话与 SSE 流式输出。

## 一、二开内容

| 文件 / 目录 | 说明 |
|---|---|
| `pom.xml` | 增加 `spring-ai.version=2.0.4` 与 `spring-ai-bom`（2.0.x 与 Boot 4.1.2 匹配） |
| `ruoyi-modules/pom.xml` | 注册 `ruoyi-ai` 子模块 |
| `ruoyi-modules/ruoyi-ai/` | AI 业务模块（端口 9205，服务名 `ruoyi-ai`） |
| `sql/ry_ai_20261230.sql` | Nacos 增量配置：网关新增 `/ai/**` 路由 + `ruoyi-ai-dev.yml` |

模块核心代码：

- `AiChatController`：`POST /chat/completions`（一次性返回）、`POST /chat/stream`（SSE，事件 `answer` / `done`）
- `AiChatService`：基于 `ChatClient.Builder`，普通调用 `.call().content()`，流式调用 `.stream().content().subscribe(...)` 写入 `SseEmitter`
- `bootstrap.yml`：默认连 Nacos；`optional:nacos:` 前缀保证本地无 Nacos 也能启动
- `application-local.yml`：本地独立运行配置（关闭 Nacos / Sentinel，直连 DashScope OpenAI 兼容接口）

## 二、方式 A：本地独立运行（最快验证）

不需要 Nacos / Redis / MySQL，只需一个通义千问 DashScope API Key。

```bash
# 1. 配置环境变量（Windows PowerShell）
$env:AI_API_KEY = "你的 DashScope API Key"

# 2. 编译并安装若依公共模块（首次）
mvn -DskipTests install

# 3. 启动 AI 模块（local 配置）
mvn -pl ruoyi-modules/ruoyi-ai spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
```

> `AI_API_KEY` 未设置时会自动回退读取 `ALI_API_KEY`。模型地址默认 `https://dashscope.aliyuncs.com/compatible-mode/v1`，模型 `qwen-plus`；也可改为 Ollama 本地地址 `http://localhost:11434/v1`。

测试接口（直接访问 9205，无需登录）：

```bash
curl -X POST http://localhost:9205/chat/completions \
  -H "Content-Type: application/json" \
  -d '{"message":"用一句话介绍若依微服务框架"}'

curl -N -X POST http://localhost:9205/chat/stream \
  -H "Content-Type: application/json" \
  -d '{"message":"用一句话介绍若依微服务框架"}'
```

## 三、方式 B：接入完整若依微服务

1. 启动 Nacos、Redis、MySQL。
2. 导入官方 `sql/ry_20261117.sql`、`sql/ry_config_20260918.sql`。
3. 再导入增量脚本 `sql/ry_ai_20261230.sql`（网关增加 `/ai/**` 路由并新增 `ruoyi-ai-dev.yml` 配置）。
4. 在 AI 模块运行环境变量中设置 `AI_API_KEY`（也可以在 Nacos 的 `ruoyi-ai-dev.yml` 中直接配置 `spring.ai.openai.api-key`）。
5. 按若依启动顺序启动：`ruoyi-gateway` → `ruoyi-auth` → `ruoyi-system` → `ruoyi-ai`。
6. 先调用 `/auth/login` 获取令牌，再带 `Authorization: Bearer <token>` 访问网关：
   - `POST http://localhost:8080/ai/chat/completions`
   - `POST http://localhost:8080/ai/chat/stream`

## 四、后续可扩展

1. 会话持久化：把对话记录落到 `ry-cloud` 的 AI 会话表，接入 RuoYi 用户体系。
2. RAG 知识库：加 `spring-ai-starter-vector-store-milvus` + `spring-ai-starter-model-ollama`，做文档上传与检索问答。
3. Agent 能力：升级到 Spring AI Alibaba 2.1.0.1 + Spring Boot 4.2.x，接入 `ReactAgent`、工具权限、人工审批、结构化输出与事件流。

## 五、发布到自己的 Gitee / GitHub

本仓库克隆自若依官方，**已移除官方 origin**，推送前请先在 Gitee / GitHub 创建空仓库，然后执行：

```bash
git remote add origin https://gitee.com/<你的用户名>/<仓库名>.git
git push -u origin master

# 同时推送到 GitHub（双远程）
git remote add github https://github.com/<你的用户名>/<仓库名>.git
git push -u github master
```

建议同步修改本 README 顶部的仓库说明，并在提交前确认没有把 `AI_API_KEY` 等敏感信息写进配置文件。
