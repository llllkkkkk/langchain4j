package com.example.langchain4j_springboot;

import com.example.langchain4j_springboot.aiservice.PersonService;
import com.example.langchain4j_springboot.pojo.OrderType;
import com.example.langchain4j_springboot.pojo.Person;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestExecutionListeners;

/**
 * PersonDP 类的描述信息
 *
 * @author 12427
 * @since 2026/4/17 16:36 测试类
 */
@SpringBootTest
public class PersonDP {
    @Autowired
    private PersonService personService;

    @Test
    void getIntDesc() {
        int numInt = personService.toInt("一共99 元");
        int numIntege = personService.toInt("一共99 元");
        Person person = personService.toIntPerson("姓名：李四 ，年龄33");
        System.out.println(numInt);
        System.out.println(numIntege);
        System.out.println(person);
    }
    /**
     *  测试 emum 的使用情况
     * */
    @Test
    void AboutThink(){
        boolean isok = personService.isok("手机很流畅 界面很优美");
        PersonService.ThinkList app = personService.isokApp("这个app通用下来不错");
        System.out.println(isok);
        System.out.println(app);

    }
    @Test
    void TextEnumText(){ // 枚举类的使用
        OrderType byCode = OrderType.getByCode(1);

        assert byCode != null;
        System.out.println(byCode.getText());
    }
}
