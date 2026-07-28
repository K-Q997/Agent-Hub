# Agent-Hub - 企业级 AI Agent 协作平台

基于 Spring AI 构建的企业级 Multi-Agent 协作平台，支持多 Agent 路由、工具热插拔、RAG 检索增强、对话记忆持久化和流式输出。

## 技术栈

- **后端**：Java 21、Spring Boot 3.3、Spring AI 1.0
- **大模型**：DeepSeek API
- **数据库**：Redis（对话记忆 + 向量检索）
- **前端**：HTML5 + CSS3 + JavaScript（SSE 流式输出）

## 核心功能

- ✅ Multi-Agent 协作：AgentRouter 意图分类 + 多 Agent 路由分发
- ✅ 工具系统：@Tool 注解驱动 + ToolRegistry 热插拔
- ✅ RAG 检索增强：文档切片 → 向量化 → 相似度检索 → LLM 生成
- ✅ 记忆持久化：Redis 存储 + sessionId 多用户隔离
- ✅ 流式输出：SSE 协议逐字推送
- ✅ Web 聊天界面

## 快速启动

### 环境要求

- JDK 21+
- Maven 3.8+
- Redis

### 1. 克隆项目

\`\`\`bash
git clone git@github.com:K-Q997/Agent-Hub.git
cd Agent-Hub
\`\`\`

### 2. 配置 API Key

\`\`\`bash
export DEEPSEEK_API_KEY=你的API-Key
\`\`\`

### 3. 启动 Redis

\`\`\`bash
redis-server --daemonize yes
\`\`\`

### 4. 启动应用

\`\`\`bash
mvn spring-boot:run
\`\`\`

### 5. 访问

浏览器打开 http://localhost:8080

## 项目结构

\`\`\`
com.agenthub/
├── controller/    # HTTP 接口层
├── agent/         # Agent 核心 + 路由
├── tool/          # 工具注册 + 具体工具
├── memory/        # 对话记忆管理
├── rag/           # RAG 检索增强
└── config/        # AI 配置
\`\`\`
