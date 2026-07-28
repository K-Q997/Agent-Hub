package org.example.agenthub.agent;

import org.example.agenthub.memory.ConversationMemory;
import org.example.agenthub.rag.DocumentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class AgentRouter {

    private static final Logger log = LoggerFactory.getLogger(AgentRouter.class);

    @Autowired
    private  WeatherAgent weatherAgent;

    @Autowired
    private CalculatorAgent calculatorAgent;

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private ConversationMemory conversationMemory;

    @Autowired
    private DocumentService documentService;

//    public AgentRouter(DocumentService documentService){
//        // 预置一篇公司介绍文档用于测试
//        documentService.uploadText(
//                "AgentHub 是一家人工智能公司，成立于 2024 年，总部位于北京。" +
//                        "公司核心产品是企业级 AI Agent 平台，支持多智能体协作、工具热插拔、RAG 检索增强。" +
//                        "公司现有员工 50 人，其中研发团队 30 人，博士学历 5 人。" +
//                        "公司已获得 A 轮融资 5000 万元，投资方包括红杉资本和创新工场。" +
//                        "公司的技术栈包括 Java、Spring AI、Redis、Docker、Kubernetes。" +
//                        "公司的客户包括招商银行、中国移动、国家电网等大型企业。",
//                "公司介绍"
//        );
//        log.info("预置测试文档完成");
//    }

    public String route(String message, String sessionId) {
        //1、获取历史记录
        List<String> all = conversationMemory.getAll(sessionId);

        //2、分类
        String classifyIntent = classifyIntent(all, message);

        //3、拼接上下文
        StringBuilder builder = new StringBuilder();
        if (all != null){
            builder.append("历史记录：");
            for (String s : all) {
                builder.append(s).append("\n");
            }
            builder.append("[历史结束]\n");
        }
        String fullMessage = builder + message;

        //4、根据意图分类调用对应的工具类
        String reply = switch (classifyIntent){
            case "天气" -> weatherAgent.chat(fullMessage, sessionId);
            case "计算" -> calculatorAgent.chat(fullMessage, sessionId);
            case "闲聊" -> chatClient.prompt()
                    .user(fullMessage)
                    .call()
                    .content();
            case "知识库" -> handleRAG(fullMessage);
            default -> weatherAgent.chat(fullMessage, sessionId);
        };

        //5、保存记忆
        conversationMemory.save(sessionId, "用户" + message);
        conversationMemory.save(sessionId, "AI" + reply);

        return reply;


    }

    private String handleRAG(String userMessage) {
        List<String> chunks = documentService.search(userMessage, 3);

        if (chunks.isEmpty()) {
            return "知识库中暂无相关文档。请先上传文档。";
        }

        StringBuilder ragContext = new StringBuilder();
        ragContext.append("【参考文档】\n");
        for (String chunk : chunks) {
            ragContext.append(chunk).append("\n---\n");
        }
        ragContext.append("请根据以上参考文档回答问题。\n\n");
        ragContext.append(userMessage);

        return chatClient.prompt()
                .user(ragContext.toString())
                .call()
                .content();
    }


    /**
     * 让 AI 判断用户意图
     */
    private String classifyIntent(List<String> history , String userMessage){

//        String prompt = """
//                你是一个意图分类器。根据用户消息，判断属于以下哪类，只输出一个字：天气、计算、闲聊。
//
//                规则：
//                - 询问天气、温度、刮风下雨 → 天气
//                - 数学计算、算式、加减乘除 → 计算
//                - 打招呼、聊天、问你是谁 → 闲聊
//                - 无法判断 → 天气
//
//                只输出分类结果，不要解释。
//
//                用户消息：%s
//                """.formatted(userMessage);
        String prompt = """
                判断用户消息属于以下哪类，只输出一个字：天气、计算、知识库、闲聊。
                规则：
                - 询问天气、温度 → 天气
                - 数学计算、算式 → 计算
                - 询问文档内容、公司信息 → 知识库
                - 打招呼、聊天 → 闲聊
                只输出分类结果。
                用户消息：%s
                """.formatted(userMessage);

        String trim = chatClient.prompt()
                .user(prompt)
                .call()
                .content()
                .trim();

        System.out.println("意图分类结果：" + trim);

        return trim;


    }

    // 加一个流式路由方法
    public Flux<String> routeStream(String sessionId, String userMessage) {
        // 获取历史记录
        List<String> history = conversationMemory.getAll(sessionId);
        String intent = classifyIntent(history, userMessage);
        return weatherAgent.chatStream(sessionId, userMessage);
        // 后续可以按 intent 分发到不同 Agent 的流式方法
    }

}
