package com.example.langchain4j_springboot;

import com.example.langchain4j_springboot.aiservice.McpAiService;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.service.AiServices;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

@SpringBootTest
public class Mcp01 {

    @Autowired
    private OpenAiStreamingChatModel openAiStreamingChatModel;

    @Test
    public void McpBaidu() {
        // 1. 创建传输（Windows 已修复）
        StdioMcpTransport transport = new StdioMcpTransport.Builder()
                .command(List.of("cmd", "/c", "npx", "-y", "@baidumap/mcp-server-baidu-map"))
                .environment(Map.of("BAIDU_MAP_API_KEY", "t59MSJ1voas5R9fLPbd1Njyen381Zrxw"))
                .build();

        // 2. 创建 MCP 客户端
        McpClient mcpClient = new DefaultMcpClient.Builder()
                .transport(transport)
                .build();

        // 3. ✅ 修复：必须 build()
        McpToolProvider toolProvider = McpToolProvider.builder()
                .mcpClients(mcpClient)
                .build();

        // 4. 构建 AI 服务
        McpAiService aiService = AiServices.builder(McpAiService.class)
                .streamingChatModel(openAiStreamingChatModel)
                .toolProvider(toolProvider)
                .build();

        // 5. 调用
        StringBuffer buffer = new StringBuffer();
        aiService.chat("九江市的经纬度分别是多少")
                .doOnNext(buffer::append)
                .blockLast();

        System.out.println("结果：" + buffer);
    }
}