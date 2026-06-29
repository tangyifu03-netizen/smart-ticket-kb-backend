# API 调用示例

## 1. 登录

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

## 2. 创建工单

```bash
curl -X POST http://localhost:8080/api/tickets \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "title": "无法登录后台系统",
    "content": "输入账号密码后页面提示服务异常，需要处理人排查。",
    "category": "系统问题",
    "priority": "HIGH"
  }'
```

## 3. 指派工单

```bash
curl -X PUT http://localhost:8080/api/tickets/1/assign/2 \
  -H "Authorization: Bearer <token>"
```

## 4. 状态流转

```bash
curl -X PUT http://localhost:8080/api/tickets/1/status \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"status":"RESOLVED","solution":"已排查为缓存数据异常，清理 Redis 后恢复。"}'
```

## 5. 创建知识库文章

```bash
curl -X POST http://localhost:8080/api/knowledge \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "title": "Spring Boot 接口 500 问题排查清单",
    "content": "按请求参数、业务异常、SQL、Redis、日志顺序排查。",
    "category": "后端开发",
    "tags": "Spring Boot,接口,日志",
    "published": 1
  }'
```

## 6. 查看操作日志

```bash
curl "http://localhost:8080/api/logs?page=1&size=10&module=TICKET" \
  -H "Authorization: Bearer <token>"
```

## 7. 查看统计看板

```bash
curl "http://localhost:8080/api/dashboard/summary" \
  -H "Authorization: Bearer <token>"
```

## 8. 生成 Agent 辅助建议

接口会优先调用 Dify 工作流。未配置 `DIFY_ENABLED=true`、`DIFY_API_KEY` 和 `DIFY_WORKFLOW_ID` 时，返回本地规则生成的兜底建议。

```bash
curl "http://localhost:8080/api/agent/tickets/1/suggestion" \
  -H "Authorization: Bearer <token>"
```

响应中的 `source` 用于判断建议来源：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "summary": "围绕工单进行后端排查...",
    "possibleCauses": ["JWT 失效或权限不足"],
    "suggestedSteps": ["在 Knife4j 中复现接口请求"],
    "testCases": ["无 Token 请求受保护接口时返回 401"],
    "knowledgeDraft": "问题：...",
    "source": "DIFY_WORKFLOW",
    "workflowRunId": "run-id-from-dify"
  }
}
```
