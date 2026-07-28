package org.example.agenthub.config;

import org.example.agenthub.tool.ToolRegistry;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 ToolRegistry toolRegistry){


        return builder.defaultTools(toolRegistry.getAllTools()).build();
    }
//
//    @Bean
//    public ChatClient chatClient(ChatClient.Builder builder) {
//        return builder.build();  // 不带工具，给路由用
//    }
}
