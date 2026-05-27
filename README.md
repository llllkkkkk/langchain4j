# LangChain4j + Spring Boot 智能志愿填报助手

基于 LangChain4j 和 Spring Boot 3 的 AI 应用示例，集成 RAG 知识库、工具调用、流式对话、会话记忆等功能，实现智能高考志愿填报咨询。

## 技术栈

- **Java 17** + **Spring Boot 3.5**
- **LangChain4j 1.0.1-beta6** AI 应用框架
- **阿里云百炼（DashScope）** 大模型（qwen-plus）+ 向量模型（text-embedding-v3）
- **Spring WebFlux** 流式响应（SSE）
- **Redis** 会话记忆持久化
- **MyBatis** + **MySQL** 数据持久化
- **Easy RAG** 检索增强生成

## 核心功能

### 1. AI 对话（流式输出）

基于 `@AiService` 注解实现 AI 服务接口，支持 SSE 流式返回：

```java
@AiService(
    wiringMode = AiServiceWiringMode.EXPLICIT,
    chatModel = "openAiChatModel",
    streamingChatModel = "openAiStreamingChatModel",
    chatMemoryProvider = "chatMemoryProvider",
    contentRetriever = "contentRetriever",
    tools = "reservationTool"
)
public interface ConsultantService {
    @SystemMessage(fromResource = "system.txt")
    Flux<String> chat(@MemoryId String id, @UserMessage String message);
}
```

### 2. 会话记忆隔离

通过 `ChatMemoryProvider` + `@MemoryId` 实现多用户会话隔离，每个用户独立的对话历史。

### 3. RAG 知识库

- 加载 PDF/文档 → 文本分割 → 向量化 → 存储到内存向量库
- 用户提问时自动检索相关知识片段，增强大模型回答准确性

### 4. 工具调用（Function Calling）

AI 可自动调用预约工具，完成志愿填报服务预约：

```java
@Tool("志愿填报服务")
void addReservation(
    @P("考生姓名") String name,
    @P("考生手机号") String phone,
    @P("预约时间") String communicationTime,
    // ...
);
```

### 5. MCP 协议支持

集成 Model Context Protocol，支持与外部工具服务通信。

---

## 项目结构

```
com.example.langchain4j_springboot
├── config/
│   └── CommonConfig          # 会话记忆、向量数据库、RAG 配置
├── aiservice/
│   ├── ConsultantService     # 主 AI 服务（流式对话 + RAG + 工具）
│   ├── McpAiService          # MCP 协议 AI 服务
│   ├── ToolService           # 工具调用示例
│   └── PersonService         # 实体提取示例
├── Controller/
│   └── CharController        # 对话接口
├── tools/
│   ├── ReservationTool       # 预约工具（Function Calling）
│   └── CalculatorTool        # 计算器工具
├── repository/
│   └── RedisChatMemoryStore  # Redis 会话记忆存储
├── service/
│   └── ReservationService    # 预约业务逻辑
├── mapper/
│   └── ReservationMapper     # MyBatis Mapper
└── pojo/
    ├── Reservation           # 预约实体
    ├── Person                # 用户实体
    └── OrderType             # 订单类型枚举
```

---

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 7+
- 阿里云百炼 API Key

### 1. 克隆项目

```bash
git clone https://github.com/llllkkkkk/langchain4j.git
cd langchain4j
```

### 2. 配置环境变量

```bash
# Windows
setx API-KEY "your_dashscope_api_key"
setx MYSQL_PWD "your_mysql_password"

# Linux/Mac
export API_KEY=your_dashscope_api_key
export MYSQL_PWD=your_mysql_password
```

或直接编辑 `src/main/resources/application.yaml`。

### 3. 创建数据库

```sql
CREATE DATABASE volunteer DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 4. 启动

```bash
mvn spring-boot:run
```

### 5. 测试对话

```bash
# 普通对话
curl "http://localhost:8080/chat?memoryId=user1&message=你好"

# 带会话记忆的对话
curl "http://localhost:8080/chat?memoryId=user1&message=西北大学怎么样"
curl "http://localhost:8080/chat?memoryId=user1&message=它的录取分数线是多少"
```

---

## 配置说明

`application.yaml` 主要配置项：

```yaml
langchain4j:
  open-ai:
    chat-model:
      base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
      api-key: ${API-KEY}
      model-name: qwen-plus          # 对话模型
    streaming-chat-model:
      model-name: qwen-plus          # 流式模型
    embedding-model:
      model-name: text-embedding-v3  # 向量模型
```

---

## RAG 知识库使用

1. 将文档放入 `src/main/resources/content/` 目录（支持 PDF、TXT、MD）
2. 在 `CommonConfig` 中启用 `store()` 和 `contentRetriever()` Bean
3. 应用启动时自动加载、分割、向量化并存储

```java
// 文档分割策略
DocumentSplitter splitter = DocumentSplitters.recursive(300, 100); // 300字符，100字符重叠
```

---

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /chat?memoryId=xxx&message=xxx | 流式对话（SSE） |

---

## 扩展指南

### 添加新的 AI 服务

1. 创建接口，添加 `@AiService` 注解
2. 指定 chatModel、chatMemory、tools 等配置
3. 定义对话方法，使用 `@SystemMessage`、`@UserMessage` 注解

### 添加新的工具

1. 创建 `@Component` 类
2. 在方法上添加 `@Tool` 注解描述功能
3. 使用 `@P` 注解描述参数
4. 在 `@AiService` 的 tools 中引用

### 切换向量数据库

项目默认使用内存向量存储，可切换为：
- Redis（需引入 `langchain4j-community-redis-spring-boot-starter`）
- Pinecone（需引入 `langchain4j-pinecone`）
