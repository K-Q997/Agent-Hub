package org.example.agenthub.tool;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 工具注册中心
 * 自动收集带有@Tool注解的类
 * 加新工具类，只需要写一个新类
 */
@Component
public class ToolRegistry {

    public  final List<Object> tools  = new ArrayList<>();


    public ToolRegistry (WeatherTool weatherTool, TimeTool timeTool , CalculatorTool calculatorTool){
        tools.add(weatherTool);
        tools.add(timeTool);
        tools.add(calculatorTool);
    }

    public Object[] getAllTools(){
        return tools.toArray();
    }



}
