package org.example.agenthub.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
//import java.util.logging.Logger;

@Component
public class TimeTool {

    private static final Logger log = LoggerFactory.getLogger(TimeTool.class);

    @Tool(description = "获取当前日期和时间，返回格式化的时间字符串")
    public String getCurrentTime(){

        try {
            String time = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("uuuu年MM月dd日 HH:mm:ss"));
            log.info("获取当前时间：{}", time);
            return time;
        } catch (Exception e) {
            log.error("获取当前时间出错：{}", e.getMessage());
            return "获取当前时间出错：" + e.getMessage();
        }
    }
}
