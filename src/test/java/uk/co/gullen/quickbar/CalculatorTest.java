package uk.co.gullen.quickbar;

import java.math.BigDecimal;

public class CalculatorTest {
    private static int count;
    public static void main(String[] args) {
        equal("(64*9)/3", "192");
        equal("2 + 3 * 4", "14");
        equal("2^3^2", "512");
        equal("-2^2", "-4");
        equal("(-2)^2", "4");
        equal("2^-3", "0.125");
        equal("2(3+4)", "14");
        equal("(2+3)(4+1)", "25");
        equal("0.1+0.2", "0.3");
        equal("1.5e3+2", "1502");
        equal("64×2÷4", "32");
        equal("= sqrt(81)+ceil(2.2)", "12");
        equal("min(5,2,9)+max(1,3)", "5");
        equal("round(2.5)+abs(-2)", "5");
        equal("10%3", "1");
        equal("ans*4", "40");
        equal("2^0.5", "1.4142135623730951");
        fail("1/0"); fail("1%0"); fail("(2+3"); fail("2+"); fail("2+3abc");
        fail("1e99999999"); fail("sqrt(-1)"); fail("2^99999");
        fail("unknown(3)"); fail("round(1,2)");
        check(Calculator.looksLikeMath("ans*3"));
        check(Calculator.looksLikeMath("sqrt(3)"));
        check(!Calculator.looksLikeMath("andesite alloy"));
        check(!Calculator.looksLikeMath("create:iron_sheet"));
        check(!Calculator.looksLikeMath("?2x item"));
        check(!Calculator.looksLikeMath("64k storage cell"));
        check(!Calculator.looksLikeMath("256k"));
        check(Calculator.looksLikeMath("1e3+2"));
        System.out.println("PASS: " + count + " calculator checks");
    }
    private static void equal(String s, String expected) {
        String actual = Calculator.format(Calculator.evaluate(s, BigDecimal.TEN));
        if (!expected.equals(actual)) throw new AssertionError(s + " expected " + expected + ", got " + actual);
        count++;
    }
    private static void fail(String s) {
        try { Calculator.evaluate(s, null); throw new AssertionError("Accepted " + s); }
        catch (IllegalArgumentException | ArithmeticException expected) { count++; }
    }
    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Mode detection");
        count++;
    }
}
