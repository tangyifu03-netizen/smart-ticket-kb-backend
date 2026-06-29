# 智能工单与知识库平台后端服务

这是与简历中 `智能工单与知识库平台 | Spring Boot 后端服务` 对应的后端项目。项目面向校园/团队内部问题反馈与知识沉淀场景，提供工单提交、状态流转、指派处理、评论沟通、知识库沉淀、权限认证、操作日志、Redis 缓存和接口文档能力。

## 技术栈

- Java 17
- Spring Boot 3.3
- Spring MVC
- MyBatis-Plus
- MySQL 8
- Redis 7
- JWT
- Knife4j / OpenAPI 3
- Dify Workflow API
- Maven
- Docker Compose

## 和简历内容的对应关系

| 简历描述 | 项目实现 |
| --- | --- |
| 用户、角色、权限、工单、评论、知识库、操作日志模块 | `entity`、`mapper`、`service`、`controller` 全部分层实现 |
| RESTful API 开发 | `AuthController`、`TicketController`、`KnowledgeController`、`LogController` |
| JWT 登录认证 | `JwtUtil`、`AuthInterceptor`、`/auth/login` |
| 角色权限控制 | `CurrentUser` 中区分 `USER`、`HANDLER`、`ADMIN` |
| MyBatis-Plus 分页与条件查询 | 工单分页、知识库分页、日志分页 |
| Redis 验证码、热点缓存、简单限流 | `/auth/captcha`、知识库阅读热点计数、`RateLimitInterceptor` |
| Knife4j 接口文档 | 启动后访问 `/api/doc.html` |
| 基础部署说明 | `docker-compose.yml`、`Dockerfile` |
| Dify 工作流接入 | `DifyWorkflowClient` 调用 Dify Workflow API，生成工单排查建议和知识库草稿 |
| AI Agent 协作 | `docs/ai-agent-workflow.md` 中记录了协作场景与提示词 |

## 快速启动

当前项目已在本机安装便携版 Java 17 和 Maven，详见 `docs/environment.md`。

```bash
cd smart-ticket-kb-backend
source ./scripts/dev-env.sh
docker compose up -d
mvn spring-boot:run
```

如果当前机器没有 Docker，可以先完成编译和打包：

```bash
source ./scripts/dev-env.sh
mvn test
mvn package
```

启动后访问：

- 接口根路径：`http://localhost:8080/api`
- Knife4j 文档：`http://localhost:8080/api/doc.html`

### Dify 配置

项目默认不开启 Dify，因此没有 API Key 也能本地启动。需要真实调用 Dify 工作流时，先在 Dify 中创建一个 Workflow 应用，并让工作流输入包含 `ticket_id`、`title`、`content`、`category`、`priority`、`status`、`query`，输出建议使用：

- `summary`
- `possibleCauses`
- `suggestedSteps`
- `testCases`
- `knowledgeDraft`

启动时加入环境变量：

```bash
export DIFY_ENABLED=true
export DIFY_BASE_URL=http://localhost/v1
export DIFY_API_KEY=<your-dify-app-api-key>
# Dify 应用 API Key 通常可直接调用 /workflows/run，不填也可以。
# 只有在你的 API 文档明确给出 /workflows/{workflow_id}/run 时才需要填。
export DIFY_WORKFLOW_ID=
mvn spring-boot:run
```

如果 Dify 未配置或调用失败，`/api/agent/tickets/{ticketId}/suggestion` 会自动回退到本地规则建议，并在响应里的 `source` 字段标记为 `LOCAL_RULE_FALLBACK`；真实调用 Dify 成功时标记为 `DIFY_WORKFLOW`。

## 默认账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 处理人 | `handler` | `handler123` |
| 普通用户 | `student` | `student123` |

## 主要接口

### 认证

- `GET /api/auth/captcha` 获取验证码，写入 Redis 并设置 3 分钟过期时间
- `POST /api/auth/login` 登录并返回 JWT
- `POST /api/auth/register` 注册普通用户

### 工单

- `POST /api/tickets` 提交工单
- `GET /api/tickets` 分页查询工单
- `GET /api/tickets/{id}` 工单详情
- `PUT /api/tickets/{id}` 更新工单
- `PUT /api/tickets/{id}/assign/{assigneeId}` 指派处理人
- `PUT /api/tickets/{id}/status` 状态流转
- `POST /api/tickets/{id}/comments` 新增评论
- `GET /api/tickets/{id}/comments` 查询评论

### 知识库

- `POST /api/knowledge` 创建文章
- `GET /api/knowledge` 分页检索文章
- `GET /api/knowledge/{id}` 文章详情，并写入 Redis 热点计数
- `PUT /api/knowledge/{id}` 更新文章
- `DELETE /api/knowledge/{id}` 删除文章

### 操作日志

- `GET /api/logs` 管理员分页查询操作日志

### 统计看板

- `GET /api/dashboard/summary` 查询工单、知识库、日志统计

### AI Agent 辅助

- `GET /api/agent/tickets/{ticketId}/suggestion` 优先调用 Dify 工作流生成排查建议、测试用例和知识库草稿；未配置 Dify 时使用本地兜底规则

## 工单状态

| 状态 | 说明 |
| --- | --- |
| `OPEN` | 新提交 |
| `ASSIGNED` | 已指派 |
| `PROCESSING` | 处理中 |
| `RESOLVED` | 已解决 |
| `CLOSED` | 已关闭 |

## 示例登录

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

返回 `token` 后，在后续请求中加入：

```text
Authorization: Bearer <token>
```

## 项目结构

```text
src/main/java/com/tangyifu/ticketkb
├── common        # 统一响应、业务异常、全局异常处理
├── config        # MyBatis-Plus、JWT 拦截器、限流、OpenAPI
├── controller    # REST 接口
├── dto           # 请求/响应对象
├── entity        # 数据库实体
├── mapper        # MyBatis-Plus Mapper
├── service       # 业务接口
├── service/impl  # 业务实现
└── util          # JWT、用户上下文、Redis key
```

## 面试讲解要点

1. 该项目采用 Spring Boot 常见三层架构，Controller 只负责参数接收和响应，Service 负责业务规则，Mapper 负责数据访问。
2. 工单模块体现了状态流转、权限区分和评论协作；知识库模块体现问题沉淀和检索。
3. JWT 用于登录态，角色用于控制普通用户、处理人和管理员的权限范围。
4. Redis 用在验证码、热点文章计数和接口限流，能说明缓存的基础使用场景。
5. 密码不再明文存储，初始化数据使用 SHA-256 哈希，登录时对输入密码做哈希后比对。
6. Dify 工作流由 Spring Boot 后端统一封装，业务接口只感知 `AgentSuggestion`，便于后续替换工作流或接入其他大模型服务。
7. 使用 AI Agent 辅助接口设计、异常排查、测试用例生成和文档整理，但核心代码和业务规则由开发者确认。
