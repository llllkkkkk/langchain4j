package com.example.langchain4j_springboot.Controller;

import ai.djl.util.JsonUtils;
import com.example.langchain4j_springboot.aiservice.ConsultantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * CharController 类的描述信息
 *
 * @author 12427
 * @since 2025/9/14 17:23
 */
@RestController
public class CharController {
    //    @Autowired
//    private OpenAiChatModel model;
//
//    @RequestMapping("/chat")
//    public String chan(String message) {
//        String result = model.chat(message);
//        return result;
//    }
    @Autowired
    private ConsultantService consultantService;

    //    @RequestMapping("/chat")
//    public String chat(String message) {
////        普通调用 阻塞式的
//        String result = consultantService.chat(message);
//       return result;
//    }

    @RequestMapping(value = "/chat", produces = "text/html;charset=utf-8") //设置响应编码
    public Flux<String> chat(String memoryId, String message) {
//        流式调用
        Flux<String> result = consultantService.chat(memoryId, message);
        StringBuilder sb = new StringBuilder();
        //通过提示词 大模型输出的是 json格式然后专成string
//        consultantService.chat(memoryId,message).doOnNext(sb::append).blockLast();
//        JsonUtils.formJson(sb,message.class); // 通过hutool 的json 转成为对应的输出对象 格式。
        return result;
    }
}
