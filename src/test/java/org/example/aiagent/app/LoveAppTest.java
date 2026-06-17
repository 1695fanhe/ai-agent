package org.example.aiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
public class LoveAppTest {
    @Resource
    private LoveApp loveApp;
    @Test
    void testchat() {
        String chatId = "1";
        String response = loveApp.dochat("你是谁", chatId);
        System.out.println(response);
        response = loveApp.dochat("您好，我是范赫", chatId);
        System.out.println(response);
        response = loveApp.dochat("我是谁", chatId);
        System.out.println(response);

    }

    @Test
    void dochatWithReport() {
        String chatId = "1";
        String messagee ="你好我是范赫，我想要另一半更爱我，但是我不知道怎么办";
        LoveApp.LoveReport report = loveApp.dochatWithReport(messagee, chatId);
        Assertions.assertNotNull(report);
    }

    @Test
    void doChatWithRag() {
        String chatId = "1";
        String messagee ="我已经结婚了，但是婚后关系不是很亲密，怎么办";
        String report = loveApp.doChatWithRag(messagee, chatId);
        Assertions.assertNotNull(report);
    }

    @Test
    void doChatWithTools() {

        testMessage("周末想带女朋友去上海约会，推荐几个适合情侣的小众打卡地？");


        testMessage("最近和对象吵架了，看看编程导航网站（codefather.cn）的其他情侣是怎么解决矛盾的？");


        testMessage("直接下载一张适合做手机壁纸的星空情侣图片为文件");


        testMessage("执行 Python3 脚本来生成数据分析报告");


        testMessage("保存我的恋爱档案为文件");


        testMessage("生成一份‘七夕约会计划’PDF，包含餐厅预订、活动流程和礼物清单");
    }

    private void testMessage(String message) {
        String chatId = UUID.randomUUID().toString();
        String answer = loveApp.doChatWithTools(message, chatId);
        Assertions.assertNotNull(answer);
    }
    @Test
    void doChatWithMcp() {
        String chatId = UUID.randomUUID().toString();
        String message = """
你必须使用 searchImage 工具来搜索图片。
请搜索5张适合哄女朋友开心的可爱图片，直接返回图片直链。
关键词用英文，例如："cute kitten", "cute puppy", "love heart", "cute bunny", "sweet couple"
""";
        String answer = loveApp.doChatWithMcp(message, chatId);
        System.out.println("AI回复: " + answer);  // ✅ 添加输出，方便查看结果
        Assertions.assertNotNull(answer);
        // ✅ 验证返回了图片链接
        Assertions.assertTrue(answer.contains("http"), "应该包含图片链接");
    }
}
