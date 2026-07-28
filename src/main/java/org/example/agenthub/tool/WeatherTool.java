package org.example.agenthub.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class WeatherTool {

    private static final Map<String, String> WEATHER_DB = Map.of(
            "北京", "晴天，25°C，微风",
            "武汉", "多云转晴，30°C，湿热",
            "上海", "阴天，27°C",
            "深圳", "雷阵雨，28°C"
    );

    @Tool(description = "查询指定城市的天气，输入城市名称返回天气信息")
    public String getWeather(String city) {
        return WEATHER_DB.getOrDefault(city, "暂未查到该城市天气");
    }
}
