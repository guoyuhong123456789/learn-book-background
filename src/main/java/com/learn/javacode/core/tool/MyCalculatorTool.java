package com.learn.javacode.core.tool;

import java.util.List;
import java.util.Map;

/**
 * 简单的数学计算工具。
 * <p>
 * 对应 Python 版 {@code my_calculator_tool.py} 中的 {@code my_calculate}：
 * 只支持基本运算 {@code + - * /}、括号、{@code sqrt} 函数和 {@code pi} 常量。
 * 这里用递归下降解析器求值，不使用脚本引擎，因此不会执行任意代码。
 */
public class MyCalculatorTool extends Tool {

    /** 工具名，与 Python 版注册名保持一致。 */
    public static final String NAME = "my_calculator";

    public MyCalculatorTool() {
        super(NAME, "简单的数学计算工具，支持基本运算(+,-,*,/)和sqrt函数");
    }

    /**
     * 创建只包含计算器的工具注册表，对应 Python 版的 {@code create_calculator_registry()}。
     */
    public static ToolRegistry createCalculatorRegistry() {
        ToolRegistry registry = new ToolRegistry();
        registry.register_tool(new MyCalculatorTool());
        return registry;
    }

    @Override
    public String run(Map<String, Object> kwargs) {
        String expression = getExpression(kwargs);
        if (expression.isBlank()) {
            return "计算表达式不能为空";
        }

        try {
            Parser parser = new Parser(expression);
            double value = parser.parse();
            return format(value, parser.isFloating());
        } catch (RuntimeException e) {
            return "计算失败，请检查表达式格式";
        }
    }

    /**
     * 直接以表达式字符串调用，便于接入 {@code Map<String, Function<String, String>>} 形式的工具表。
     */
    public String run(String expression) {
        return run(Map.of("expression", expression == null ? "" : expression));
    }

    @Override
    public List<ToolParameter> get_parameters() {
        return List.of(new ToolParameter("expression",
                "数学表达式，支持基本运算(+,-,*,/)、括号、sqrt 函数和 pi 常量", "string", true));
    }

    /**
     * 兼容 {@code expression} 和 {@code input} 两种参数名。
     */
    private static String getExpression(Map<String, Object> kwargs) {
        if (kwargs == null) {
            return "";
        }
        Object value = kwargs.get("expression");
        if (value == null) {
            value = kwargs.get("input");
        }
        return value == null ? "" : value.toString();
    }

    /**
     * 与 Python 的 {@code str(result)} 尽量保持一致：
     * 纯整数运算输出整数，出现过除法/浮点字面量/sqrt/pi 时输出浮点数。
     */
    private static String format(double value, boolean floating) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new ArithmeticException("结果不是有限数");
        }
        if (!floating && value == Math.rint(value)
                && Math.abs(value) <= 9.007199254740992E15) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }

    /**
     * 递归下降解析器，文法：
     * <pre>
     * expression := term (('+' | '-') term)*
     * term       := unary (('*' | '/') unary)*
     * unary      := ('+' | '-') unary | primary
     * primary    := number | 'pi' | 'sqrt' '(' expression ')' | '(' expression ')'
     * </pre>
     */
    private static final class Parser {

        private final String text;

        private int pos;

        /** 表达式是否产生了浮点语义（小数、科学计数、除法、sqrt、pi）。 */
        private boolean floating;

        private Parser(String text) {
            this.text = text;
        }

        private boolean isFloating() {
            return floating;
        }

        private double parse() {
            double value = expression();
            skipWhitespace();
            if (pos < text.length()) {
                throw error();
            }
            return value;
        }

        private double expression() {
            double value = term();
            while (true) {
                skipWhitespace();
                if (eat('+')) {
                    value += term();
                } else if (eat('-')) {
                    value -= term();
                } else {
                    return value;
                }
            }
        }

        private double term() {
            double value = unary();
            while (true) {
                skipWhitespace();
                if (eat('*')) {
                    value *= unary();
                } else if (eat('/')) {
                    double divisor = unary();
                    if (divisor == 0) {
                        throw error();
                    }
                    floating = true;
                    value /= divisor;
                } else {
                    return value;
                }
            }
        }

        private double unary() {
            skipWhitespace();
            if (eat('+')) {
                return unary();
            }
            if (eat('-')) {
                return -unary();
            }
            return primary();
        }

        private double primary() {
            skipWhitespace();
            if (eat('(')) {
                double value = expression();
                expect(')');
                return value;
            }

            char c = peek();
            if (Character.isDigit(c) || c == '.') {
                return number();
            }
            if (Character.isLetter(c)) {
                return identifier();
            }
            throw error();
        }

        private double identifier() {
            String name = readName();
            skipWhitespace();

            if ("pi".equals(name)) {
                floating = true;
                return Math.PI;
            }
            if ("sqrt".equals(name)) {
                expect('(');
                double argument = expression();
                expect(')');
                if (argument < 0) {
                    throw error();
                }
                floating = true;
                return Math.sqrt(argument);
            }
            throw error();
        }

        private double number() {
            int start = pos;
            boolean dot = false;
            while (pos < text.length()) {
                char c = text.charAt(pos);
                if (Character.isDigit(c)) {
                    pos++;
                } else if (c == '.' && !dot) {
                    dot = true;
                    floating = true;
                    pos++;
                } else {
                    break;
                }
            }

            // 科学计数法：1e3、2.5E-2
            if (pos < text.length() && (text.charAt(pos) == 'e' || text.charAt(pos) == 'E')) {
                int mark = pos;
                pos++;
                if (pos < text.length() && (text.charAt(pos) == '+' || text.charAt(pos) == '-')) {
                    pos++;
                }
                int digitsStart = pos;
                while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
                    pos++;
                }
                if (pos == digitsStart) {
                    pos = mark;
                } else {
                    floating = true;
                }
            }

            if (pos == start) {
                throw error();
            }
            try {
                return Double.parseDouble(text.substring(start, pos));
            } catch (NumberFormatException e) {
                throw error();
            }
        }

        private String readName() {
            int start = pos;
            while (pos < text.length()) {
                char c = text.charAt(pos);
                if (Character.isLetterOrDigit(c) || c == '_') {
                    pos++;
                } else {
                    break;
                }
            }
            return text.substring(start, pos);
        }

        private void expect(char expected) {
            skipWhitespace();
            if (!eat(expected)) {
                throw error();
            }
        }

        private boolean eat(char expected) {
            if (pos < text.length() && text.charAt(pos) == expected) {
                pos++;
                return true;
            }
            return false;
        }

        private char peek() {
            if (pos >= text.length()) {
                throw error();
            }
            return text.charAt(pos);
        }

        private void skipWhitespace() {
            while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
                pos++;
            }
        }

        private IllegalArgumentException error() {
            return new IllegalArgumentException("非法的计算表达式: " + text);
        }
    }
}
