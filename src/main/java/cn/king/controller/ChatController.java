package cn.king.controller;

import cn.king.repository.ChatHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RequiredArgsConstructor
@RestController
@RequestMapping("/ai")
public class ChatController {

    // @RequiredArgsConstructor 表示生成有参构造器
    // 此处直接通过构造器注入, 无需 @Resource 或 @Autowired
    private final ChatClient chatClient;

    private final ChatHistoryRepository chatHistoryRepository;

    // http://localhost:8081/ai/chat?prompt=你好&chatId=u1
    // 阻塞式输出 .call()
    @RequestMapping("/chat")
    public String chat(String prompt) {

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    // 流式输出 .stream() + produces = "text/html; charset=utf-8"
    @RequestMapping(value = "/chat2", produces = "text/html; charset=utf-8")
    public Flux<String> chat2(String prompt, String chatId) {
        String conversationId = StringUtils.hasText(chatId) ? chatId : ChatMemory.DEFAULT_CONVERSATION_ID;
        // 保存会话 id
        chatHistoryRepository.save("chat", conversationId);
        // 请求模型
        return chatClient.prompt()
                .user(prompt)
                // 添加会话 id 到 advisor 会话上下文中
                // 同一轮会话,前端传同一个会话 id
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content();
    }

}
