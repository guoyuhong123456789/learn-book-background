package com.learn.javacode.core.tool;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * MyCalculatorTool.java 的单元测试，覆盖正常运算和各种非法表达式。
 */
class MyCalculatorToolTest {

    private static final Logger log = LoggerFactory.getLogger(MyCalculatorToolTest.class);
    private final MyCalculatorTool tool = new MyCalculatorTool();

    @Test
    void test_calculator_tool(){

        String[]  test_cases = { "2 + 3", "10 - 4", "5 * 6", "15 / 3", "sqrt(16)"};
        for (int i = 0; i < test_cases.length; i++) {
            System.out.println("test_cases[" + (i + 1) + "]: " + test_cases[i]);
            System.out.println("第{}次结果：{}\n"  + calculate(test_cases[i]) );

        }
    }

    @Test
    void evaluatesBasicOperators() {
        assertEquals("14", calculate("2+3*4"));
        assertEquals("10", calculate("2+(3-1)*4"));
        assertEquals("2", calculate("-3+5"));
        assertEquals("2.5", calculate("10/4"));
        assertEquals("2.0", calculate("4/2"));
        assertEquals("7", calculate("1 + 2 * 3"));
    }

    @Test
    void evaluatesFunctionsAndConstants() {
        assertEquals("4.0", calculate("sqrt(16)"));
        assertEquals("6.283185307179586", calculate("2*pi"));
        assertEquals("1000.0", calculate("1e3"));
        assertEquals("0.5", calculate(".5"));
    }

    @Test
    void rejectsEmptyExpression() {
        assertEquals("计算表达式不能为空", calculate(""));
        assertEquals("计算表达式不能为空", calculate("   "));
        assertEquals("计算表达式不能为空", tool.run(Map.of()));
        assertEquals("计算表达式不能为空", tool.run((Map<String, Object>) null));
    }

    @Test
    void rejectsUnsupportedExpressions() {
        String failure = "计算失败，请检查表达式格式";
        assertEquals(failure, calculate("1/0"));
        assertEquals(failure, calculate("sqrt(-1)"));
        assertEquals(failure, calculate("2**3"));
        assertEquals(failure, calculate("7//2"));
        assertEquals(failure, calculate("2%3"));
        assertEquals(failure, calculate("(1+2"));
        assertEquals(failure, calculate("2 3"));
        assertEquals(failure, calculate("abc"));
        assertEquals(failure, calculate("__import__('os')"));
    }

    private String calculate(String expression) {
        return tool.run(expression);
    }
}
