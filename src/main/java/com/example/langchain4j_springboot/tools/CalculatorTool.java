package com.example.langchain4j_springboot.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolMemoryId;
import org.springframework.stereotype.Component;

/**
 * CalculatorTool 类的描述信息
 *
 * @author 12427
 * @since 2026/4/17 23:00
 * <p>
 * tool 工具类 llm
 */
@Component
public class CalculatorTool {
    @Tool(name = "sum", value = "工具描述")
        //没设置名称就是方法名
//    @P(value = "参数1",required = true)用来描述参数， 第二个默认true 必填
    double sun(@ToolMemoryId int memoryId, // 大模型参数id
               @P(value = "参数1", required = true) double a,
               @P(value = "参数1", required = true) double b) {
        System.out.println(memoryId);
        return a + b;
    }
}
