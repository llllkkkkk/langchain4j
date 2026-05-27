# LangChain4j 项目技术整理

> 基于 LangChain4j 1.0.1-beta6 + Spring Boot 3.5.5，使用阿里通义千问（DashScope）作为 LLM 后端。
> 项目场景：AI 高考志愿填报顾问。

---

## 目录

1. [AI Service 声明式接口](#1-ai-service-声明式接口)
2. [消息注解（SystemMessage / UserMessage）](#2-消息注解)
3. [Tool 工具调用（Function Calling）](#3-tool-工具调用)
4. [Chat Memory 对话记忆](#4-chat-memory-对话记忆)
5. [RAG 检索增强生成](#5-rag-检索增强生成)
6. [Embedding 向量化与存储](#6-embedding-向量化与存储)
7. [结构化提示词（StructuredPrompt）](#7-结构化提示词)
8. [结构化输出（Structured Output）](#8-结构化输出)
9. [流式输出（Streaming）](#9-流式输出)
10. [MCP 协议集成](#10-mcp-协议集成)
11. [编程式 AiServices 构建](#11-编程式-aiservices-构建)

---

## 1. AI Service 声明式接口

LangChain4j 的核心特性，通过定义 Java 接口 + 注解，自动生成 LLM 交互实现，无需手写调用逻辑。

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
    @UserMessage("会话id{memoryId},用户消息{message}")
    Flux<String> chat(@MemoryId String id, @UserMessage String message);
}
```

**关键配置项：**
- `chatModel` / `streamingChatModel`：指定使用的模型 Bean
- `chatMemoryProvider`：注入对话记忆
- `contentRetriever`：注入 RAG 检索器
- `tools`：绑定工具类

项目中共有 5 个 AI Service 接口，分别演示不同场景。

---

## 2. 消息注解

### @SystemMessage

定义系统提示词，支持从资源文件加载：

```java
// 从 classpath 文件加载
@SystemMessage(fromResource = "system.txt")

// 直接写字符串
@SystemMessage("你是一位专业的法律人士，擅长解答法律问题")
```

### @UserMessage

定义用户消息模板，支持变量占位：

```java
@UserMessage("会话id{memoryId},用户消息{message}")
Flux<String> chat(@MemoryId String id, @UserMessage String message);
```

### @V 变量绑定

当参数名与模板变量不一致时，用 `@V` 显式绑定：

```java
@UserMessage("请回答关于法律的问题{{question}}")
String questionStr(@V("question") String question);
```

---

## 3. Tool 工具调用

让 LLM 在对话中主动调用 Java 方法，实现"函数调用"能力。

### 基础工具

```java
@Component
public class CalculatorTool {
    @Tool(name = "sum", value = "加法计算工具")
    double sum(@ToolMemoryId int memoryId,
               @P(value = "第一个加数", required = true) double a,
               @P(value = "第二个加数", required = true) double b) {
        return a + b;
    }
}
```

- `@Tool`：标记方法为可被 LLM 调用的工具
- `@P`：描述参数含义，帮助 LLM 正确填参
- `@ToolMemoryId`：自动注入当前会话 ID

### 业务工具（预约服务）

```java
@Component
public class ReservationTool {
    @Autowired
    private ReservationService reservationService;

    @Tool("志愿填报预约服务")
    public void addReservation(
        @P("考生姓名") String name,
        @P("考生性别") String gender,
        @P("考生手机号") String phone,
        @P("预约时间，格式yyyy-MM-dd'T'HH:mm") String communicationTime,
        @P("省") String province,
        @P("预计分数") Integer estimatedScore
    ) {
        Reservation reservation = new Reservation(null, name, gender, phone,
            LocalDateTime.parse(communicationTime), province, estimatedScore);
        reservationService.insert(reservation);
    }
}
```

LLM 会根据对话内容自动提取参数并调用此方法，写入 MySQL 数据库。

---

## 4. Chat Memory 对话记忆

### 基本配置

```java
@Bean
public ChatMemoryProvider chatMemoryProvider() {
    return memoryId -> MessageWindowChatMemory.builder()
            .maxMessages(20)                          // 保留最近 20 条消息
            .chatMemoryStore(new InMemoryChatMemoryStore())  // 内存存储
            .id(memoryId)
            .build();
}
```

- `ChatMemoryProvider`：按 `memoryId` 为每个用户创建独立记忆
- `MessageWindowChatMemory`：滑动窗口策略，超出上限自动丢弃旧消息
- `@MemoryId` 注解：在 AI Service 方法参数上标记，实现多用户隔离

### Redis 持久化

```java
@Repository
public class RedisChatMemoryStore implements ChatMemoryStore {
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        String json = redisTemplate.opsForValue().get(memoryId);
        return ChatMessageDeserializer.messagesFromJson(json);
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> list) {
        String json = ChatMessageSerializer.messagesToJson(list);
        redisTemplate.opsForValue().set(memoryId.toString(), json, Duration.ofDays(1));
    }

    @Override
    public void deleteMessages(Object memoryId) {
        redisTemplate.delete(memoryId.toString());
    }
}
```

实现 `ChatMemoryStore` 接口即可将对话历史持久化到 Redis，设置 1 天 TTL 自动过期。

---

## 5. RAG 检索增强生成

将外部知识库（PDF 文档）注入 LLM 回答流程，让模型基于私有数据回答问题。

### 文档加载 + 分割 + 向量化 + 存储

```java
public EmbeddingStore store() {
    // 1. 加载 classpath/content/ 下所有 PDF
    List<Document> documents = ClassPathDocumentLoader.loadDocuments("content",
            new ApachePdfBoxDocumentParser());

    // 2. 创建内存向量存储
    InMemoryEmbeddingStore store = new InMemoryEmbeddingStore<>();

    // 3. 递归文本分割：每段 300 字符，重叠 100 字符
    DocumentSplitter splitter = DocumentSplitters.recursive(300, 100);

    // 4. 构建 Ingestor：自动完成 分割 -> 向量化 -> 存储
    EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
            .embeddingStore(store)
            .embeddingModel(embeddingModel)
            .documentSplitter(splitter)
            .build();

    ingestor.ingest(documents);
    return store;
}
```

### 查询时检索

```java
public ContentRetriever contentRetriever(EmbeddingStore store) {
    return EmbeddingStoreContentRetriever.builder()
            .embeddingStore(store)
            .embeddingModel(embeddingModel)
            .minScore(0.5)      // 相似度阈值
            .maxResults(3)      // 返回 Top 3
            .build();
}
```

将 `contentRetriever` 注入 `@AiService` 后，LLM 回答时会自动检索相关文档片段作为上下文。

---

## 6. Embedding 向量化与存储

### 模型配置（application.yaml）

```yaml
langchain4j:
  open-ai:
    embedding-model:
      base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
      model-name: text-embedding-v3
      max-segments-per-batch: 10
```

### 手动向量化与搜索

```java
// 向量化文本并存入内存向量库
InMemoryEmbeddingStore<Object> store = new InMemoryEmbeddingStore<>();
for (String text : rawTexts) {
    Embedding embedding = embeddingModel.embed(text).content();
    store.add(embedding, TextSegment.from(text));
}

// 相似度搜索
EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
        .maxResults(2)
        .minScore(0.7)
        .queryEmbedding(embeddingModel.embed("查询文本").content())
        .build();
EmbeddingSearchResult<Object> result = store.search(request);
```

项目中还预留了 Pinecone 和 Redis 向量数据库的接入代码（当前注释状态）。

---

## 7. 结构化提示词

通过 `@StructuredPrompt` 注解将 POJO 对象转为结构化的 prompt 模板。

```java
@Data
@StructuredPrompt("根据{{name}}法，解答{{ques}}问题" +
        "如果问题与法律无关，请回答：抱歉，只回答法律方面的内容")
public class Question {
    private String name;
    private String ques;
}
```

在 AI Service 中直接作为参数传入：

```java
public interface LegelAdvisor {
    @SystemMessage("你是一位专业的法律人士...")
    String question(Question question);  // 模板变量自动从字段填充
}
```

调用时只需构造 POJO：

```java
Question q = new Question();
q.setName("劳动法");
q.setques("加班不给加班费怎么办");
String answer = legelAdvisor.question(q);
```

---

## 8. 结构化输出

LLM 可以直接返回结构化的 Java 对象，而不仅是纯文本。

### POJO 提取

```java
@Data
public class Person {
    @Description("姓名")
    private String name;
    @Description("年龄")
    private int age;
}
```

```java
public interface PersonService {
    @UserMessage("extract a person for {{it}}")
    Person toIntPerson(String text);
}
```

调用 `toIntPerson("姓名：李四，年龄33")` 会返回一个 `Person{name="李四", age=33}` 对象。

### 多种返回类型

```java
// 返回基本类型
@UserMessage("extract a number for {{it}}")
int toInt(String text);

// 返回布尔值
@UserMessage("这个手机评价怎么样？{{it}}")
boolean isok(String review);

// 返回枚举
enum ThinkList { GOOD, LITTER, BARD }

@UserMessage("分析{{it}}的感受评价")
ThinkList isokApp(String review);
```

---

## 9. 流式输出

通过返回 `Flux<String>` 实现打字机效果的流式输出。

```java
// AI Service 接口
@AiService(...)
public interface ConsultantService {
    Flux<String> chat(@MemoryId String id, @UserMessage String message);
}

// Controller 直接返回 Flux
@RequestMapping(value = "/chat", produces = "text/html;charset=utf-8")
public Flux<String> chat(String memoryId, String message) {
    return consultantService.chat(memoryId, message);
}
```

前端通过 `fetch` + `ReadableStream` 逐字渲染：

```javascript
const reader = response.body.getReader();
const decoder = new TextDecoder();
while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    this.messages[this.messages.length - 1].content += decoder.decode(value);
}
```

需要 `langchain4j-reactor` 和 `spring-boot-starter-webflux` 依赖支持。

---

## 10. MCP 协议集成

通过 Model Context Protocol 连接第三方 MCP Server，动态扩展工具能力。

```java
// 1. 创建传输层（本地进程通信）
StdioMcpTransport transport = new StdioMcpTransport.Builder()
        .command(List.of("cmd", "/c", "npx", "-y", "@baidumap/mcp-server-baidu-map"))
        .environment(Map.of("BAIDU_MAP_API_KEY", "your-api-key"))
        .build();

// 2. 创建 MCP 客户端
McpClient mcpClient = new DefaultMcpClient.Builder()
        .transport(transport)
        .build();

// 3. 创建 MCP 工具提供者
McpToolProvider toolProvider = McpToolProvider.builder()
        .mcpClients(mcpClient)
        .build();

// 4. 编程式构建 AI Service（MCP 客户端运行时创建，不支持注解注入）
McpAiService aiService = AiServices.builder(McpAiService.class)
        .streamingChatModel(openAiStreamingChatModel)
        .toolProvider(toolProvider)
        .build();

// 5. 调用（LLM 自动发现并使用 MCP Server 提供的工具）
aiService.chat("九江市的经纬度分别是多少")
        .doOnNext(System.out::print)
        .blockLast();
```

本项目集成了百度地图 MCP Server，LLM 可以直接查询地理位置信息。

---

## 11. 编程式 AiServices 构建

除了注解方式，还可以通过 `AiServices.builder()` 编程式构建 AI Service：

```java
ConsultantService service = AiServices.builder(ConsultantService.class)
        .chatModel(chatModel)
        .streamingChatModel(streamingChatModel)
        .chatMemoryProvider(chatMemoryProvider)
        .contentRetriever(contentRetriever)
        .tools(new ReservationTool())
        .build();
```

适用于 MCP 客户端等运行时才能确定的场景。

---

## 附录：核心依赖

| 依赖 | 用途 |
|------|------|
| `langchain4j-spring-boot-starter` | `@AiService` 注解支持 |
| `langchain4j-open-ai-spring-boot-starter` | OpenAI 兼容模型自动配置 |
| `langchain4j-reactor` | 流式输出支持（Flux） |
| `langchain4j-easy-rag` | RAG 文档加载与摄入 |
| `langchain4j-document-parser-apache-pdfbox` | PDF 文档解析 |
| `langchain4j-mcp` | MCP 协议客户端 |
| `spring-boot-starter-webflux` | WebFlux 流式端点 |
| `spring-boot-starter-data-redis` | Redis 对话记忆持久化 |
| `mybatis-spring-boot-starter` | MyBatis 数据库操作 |
