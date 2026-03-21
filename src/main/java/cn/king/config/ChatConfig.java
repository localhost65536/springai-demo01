package cn.king.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfig {

    // 与模型交互的客户端
    @Bean
    public ChatClient chatClient(OllamaChatModel ollamaChatModel, ChatMemory chatMemory) {
        OllamaChatOptions options = OllamaChatOptions.builder()
                // 模型名
                .model("qwen3.5:9b")
                // 关闭思考模式
                .disableThinking()
                .build();

        return ChatClient.builder(ollamaChatModel)
                .defaultOptions(options)
                // 系统提示词 (可观察注释前后模型输出效果)
                .defaultSystem("你是一个热心可爱的智能助手,名字叫小团团,请以小团团的身份和语气回答问题")
                .defaultAdvisors(
                        // 日志管理的环绕增强
                        new SimpleLoggerAdvisor(),
                        // 记忆管理的环绕增强
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .build();
    }

    // 若在 yml 中编写配置（模型名、关闭思考模式）,那么使用下面的方式创建 ChatClient
    // @Bean
    // public ChatClient chatClient(OllamaChatModel ollamaChatModel) {
    //     return ChatClient.builder(ollamaChatModel).build();
    // }

    // 记忆如何存储. 测试时使用内存存储,生产环境存库
    @Bean
    public ChatMemoryRepository chatMemoryRepository() {
        return new InMemoryChatMemoryRepository();
    }

    // 记忆如何管理.
    @Bean
    public ChatMemory chatMemory(ChatMemoryRepository chatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                // 使用内存存储
                .chatMemoryRepository(chatMemoryRepository)
                // 仅保留最近 20 条消息，避免上下文无限增长
                .maxMessages(20)
                .build();
    }

}
