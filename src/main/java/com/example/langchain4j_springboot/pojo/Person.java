package com.example.langchain4j_springboot.pojo;

import dev.langchain4j.model.output.structured.Description;
import lombok.Data;

/**
 * Person 类的描述信息
 *
 * @author 12427
 * @since 2026/4/17 16:36
 */
@Data
public class Person {
    @Description("姓名") // 系统提示词
    private String name;
    @Description("年龄")
    private int age;
}
