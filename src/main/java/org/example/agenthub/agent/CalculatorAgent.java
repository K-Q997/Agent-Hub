package org.example.agenthub.agent;

import org.example.agenthub.tool.CalculatorTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CalculatorAgent {

    @Autowired
    private ChatClient chatClient;


    public CalculatorAgent(ChatClient.Builder builder, CalculatorTool calculatorTool){
        this.chatClient = builder
                .defaultTools(calculatorTool)
                .build();

    }

    public String chat(String message, String sessionId){
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }


}
