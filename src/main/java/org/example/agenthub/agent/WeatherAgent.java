package org.example.agenthub.agent;

import org.example.agenthub.memory.ConversationMemory;
import org.example.agenthub.tool.ToolRegistry;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class WeatherAgent {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private ConversationMemory conversationMemory;

    @Autowired
    private ToolRegistry toolRegistry;


    public String chat(String message, String sessionId){
        //1、获取历史记录
        List<String> all = conversationMemory.getAll(sessionId);

        //2、拼接上下文
        StringBuilder context = new StringBuilder();
        if (all != null){
            context.append("历史记录：");
            for (String s : all) {
                context.append(s).append("\n");
            }
            context.append("[历史结束]\n");
        }


        //3、拼接当前问题
        String reply = chatClient.prompt()
                .user(context + message)
                .call()
                .content();

        //4、保存当前问题
        conversationMemory.save(sessionId,"用户"+ message);
        conversationMemory.save(sessionId, "AI"+reply);

        return reply;
    }


    /**
     * 流式调用
     */
//    public Flux<String> chatStream(String message, String sessionId){
//        //1、获取历史记录
//        List<String> all = conversationMemory.getAll(sessionId);
//        //2、拼接上下文
//        StringBuilder context = new StringBuilder();
//        if (all != null){
//            context.append("历史记录：");
//            for (String s : all) {
//                context.append(s).append("\n");
//            }
//            context.append("[历史结束]\n");
//        }
//        String prompt = context + message;
//
//        //3、拼接当前问题
//        Flux<String> reply = chatClient.prompt()
//                .user(prompt)
//                .tools(toolRegistry.getAllTools())
//                .stream()
//                .content();
//
////        return Flux.just(reply);
//        StringBuilder fullReply = new StringBuilder();
//        return reply.doOnNext(
//                chunk ->
//                {
//                    System.out.println(chunk);
//                    fullReply.append(chunk);
//                })
//                .doOnComplete(() -> {
//                    System.out.println("\n流式调用完成，完整回复：" + fullReply);
//                    conversationMemory.save(sessionId, "用户：" + message);
//                    conversationMemory.save(sessionId, "助手：" + fullReply.toString());
//                });
//    }
public Flux<String> chatStream(String sessionId, String userMessage) {
    // 先用 call() 拿到完整结果（工具能正常触发）
    String fullReply = chatClient.prompt()
            .user(userMessage)
            .call()
            .content();

    // 保存记忆
    conversationMemory.save(sessionId, "用户：" + userMessage);
    conversationMemory.save(sessionId, "助手：" + fullReply);

    // 把完整结果拆成单字逐个发送，模拟流式效果
    return Flux.fromArray(fullReply.split(""))
            .delayElements(java.time.Duration.ofMillis(30));  // 每字间隔30ms
}

}
