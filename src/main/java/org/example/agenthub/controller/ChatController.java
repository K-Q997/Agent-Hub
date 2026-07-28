package org.example.agenthub.controller;

import org.example.agenthub.agent.AgentRouter;
import org.example.agenthub.agent.WeatherAgent;
import org.example.agenthub.rag.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import reactor.core.publisher.Flux;

@Controller
public class ChatController {

//    @Autowired
//    private WeatherAgent weatherAgent;

    @Autowired
    private AgentRouter agentRouter;

    @Autowired
    private DocumentService documentService;

    @GetMapping("/")
    public String index() {
        return "redirect:/index.html";
    }

    @GetMapping("/chat")
    @ResponseBody
    public String chat(@RequestParam String message,
                       @RequestParam(defaultValue = "default") String sessionId) {
        return agentRouter.route(message, sessionId);
    }


    @GetMapping("/test-upload")
    @ResponseBody
    public String testUpload() {
        documentService.uploadText(
                "AgentHub 是一家人工智能公司，成立于 2024 年，总部位于北京。" +
                        "公司核心产品是企业级 AI Agent 平台，支持多智能体协作、工具热插拔、RAG 检索增强。" +
                        "公司现有员工 50 人，其中研发团队 30 人，博士学历 5 人。" +
                        "公司已获得 A 轮融资 5000 万元，投资方包括红杉资本和创新工场。",
                "公司介绍"
        );
        return "测试文档上传成功";
    }


    @GetMapping(value = "/chat/stream", produces = org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam String message,
                                   @RequestParam(defaultValue = "default") String sessionId) {
        return agentRouter.routeStream(sessionId, message)
                .map(chunk -> "data:" + chunk + "\n\n")  // SSE 格式
                .startWith("data: " + "\n\n");  // 连接建立信号
    }
}
