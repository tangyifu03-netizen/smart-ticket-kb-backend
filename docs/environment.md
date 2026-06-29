# 本地环境说明

本机没有系统级 Java、Maven、Docker，也没有 Homebrew。已为本项目安装便携版开发环境：

| 工具 | 状态 | 位置 |
| --- | --- | --- |
| Java 17 | 已安装并验证 | `work/tools/jdk-17.0.19+10/Contents/Home` |
| Maven 3.9.16 | 已安装并验证 | `work/tools/apache-maven-3.9.16` |
| ripgrep 15.1.0 | 已安装并验证 | `work/tools/ripgrep-install/rg` |
| Docker Desktop | 未安装成功 | 官方下载地址连接被重置，当前网络下无法拉取安装包 |

## 使用已安装 Java/Maven

在项目根目录执行：

```bash
source ./scripts/dev-env.sh
```

然后可以直接使用：

```bash
mvn test
mvn package
mvn spring-boot:run
```

## 已验证命令

```bash
mvn test
mvn package
```

当前已经生成 Spring Boot 可执行包：

```text
target/smart-ticket-kb-backend-1.0.0.jar
```

## Docker 说明

项目已经提供 `docker-compose.yml`，用于启动 MySQL 和 Redis。当前机器无法直接安装 Docker Desktop，原因是 Docker 官方 arm64 下载地址连接被重置。

如果你之后在有 Docker 的电脑上运行：

```bash
docker compose up -d
source ./scripts/dev-env.sh
mvn spring-boot:run
```

如果只想看代码和打包，Docker 不是必须的；如果要实际联调 MySQL/Redis，则需要 Docker Desktop 或本机手动安装 MySQL 8 与 Redis 7。

## Dify 说明

Dify 是外部 SaaS/API 服务，不需要安装到本机。当前后端已经提供 `DifyWorkflowClient` 和 `app.dify` 配置，配置环境变量后即可从 Spring Boot 调用 Dify Workflow API。

```bash
export DIFY_ENABLED=true
export DIFY_BASE_URL=https://api.dify.ai/v1
export DIFY_API_KEY=<your-dify-app-api-key>
export DIFY_WORKFLOW_ID=<your-workflow-id>
```

没有 Dify API Key 时，项目仍可通过本地规则生成 Agent 建议，便于演示主体后端能力。
