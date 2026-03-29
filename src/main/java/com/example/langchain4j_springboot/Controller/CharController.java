package com.example.langchain4j_springboot.Controller;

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
        return result;
    }
}
