package org.example.agenthub.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class CalculatorTool {

    private static final Logger log = LoggerFactory.getLogger(CalculatorTool.class);

    @Tool(description = "执行数学计算，输入数学表达式（如123+456、100*3、50/2），返回计算结果")
    public String calculate(String expression){
        try {
            expression = expression.replaceAll("\\+s","");
            double eval = eval(expression);
            log.info("计算工具被调用：{} = {}",expression,eval);

            return expression + " = " + formatResult(eval);
        } catch (Exception e) {
            log.error("计算工具出错：{}", e.getMessage());
            return "计算失败：" + e.getMessage();
        }
    }


    // 简单的四则运算求值器
    private double eval(String expr) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expr.length()) ? expr.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) { nextChar(); return true; }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expr.length()) throw new RuntimeException("意外的字符: " + (char)ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expr.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("意外的字符: " + (char)ch);
                }
                return x;
            }
        }.parse();
    }

    private String formatResult(double result) {
        if (result == (long) result) return String.valueOf((long) result);
        return String.valueOf(result);
    }
}
