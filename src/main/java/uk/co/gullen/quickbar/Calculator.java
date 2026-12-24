package uk.co.gullen.quickbar;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** A bounded arithmetic parser. Input is data, never executable Java or commands. */
final class Calculator {
    private static final MathContext MC = new MathContext(24, RoundingMode.HALF_UP);
    private static final BigDecimal PI = new BigDecimal("3.14159265358979323846264");
    private static final BigDecimal E = new BigDecimal("2.71828182845904523536029");
    static final int LIMIT = 256;

    private final String input;
    private final BigDecimal ans;
    private int pos;

    private Calculator(String input, BigDecimal ans) {
        this.input = input.replace('×', '*').replace('÷', '/').replace('−', '-');
        this.ans = ans;
    }

    static BigDecimal evaluate(String expression, BigDecimal ans) {
        String s = expression.strip();
        if (s.startsWith("=")) s = s.substring(1).strip();
        if (s.isEmpty()) throw new IllegalArgumentException("Enter a calculation");
        if (s.length() > LIMIT) throw new IllegalArgumentException("Calculation is too long");
        Calculator p = new Calculator(s, ans);
        BigDecimal n = p.sum();
        p.space();
        if (p.pos != p.input.length()) throw p.error("Unexpected character");
        return bounded(n);
    }

    static boolean looksLikeMath(String text) {
        String s = text.strip().toLowerCase(Locale.ROOT);
        if (s.isEmpty() || s.startsWith("?")) return false;
        // AE2-style numeric item names (e.g. "64k storage cell") are searches.
        if (s.matches("(?s)[0-9]+[kmgt](?:\\s+.*)?")) return false;
        char first = s.charAt(0);
        if ("=0123456789.+-(".indexOf(first) >= 0 || first == '−') return true;
        return s.matches("(?s)(ans|pi|e)(\\s*|\\s*[+*/^%()×÷−-].*)")
                || s.matches("(?s)(sqrt|abs|ceil|floor|round|min|max)\\s*\\(.*");
    }

    static String format(BigDecimal value) {
        BigDecimal n = value.stripTrailingZeros();
        if (n.signum() == 0) return "0";
        int exponent = n.precision() - n.scale() - 1;
        if (exponent > 20 || exponent < -9) return n.toString();
        return n.toPlainString();
    }

    private BigDecimal sum() {
        BigDecimal v = product();
        while (true) {
            if (eat('+')) v = bounded(v.add(product(), MC));
            else if (eat('-')) v = bounded(v.subtract(product(), MC));
            else return v;
        }
    }

    private BigDecimal product() {
        BigDecimal v = unary();
        while (true) {
            if (eat('*')) v = bounded(v.multiply(unary(), MC));
            else if (eat('/')) {
                BigDecimal d = unary();
                if (d.signum() == 0) throw error("Division by zero");
                v = bounded(v.divide(d, MC));
            } else if (eat('%')) {
                BigDecimal d = unary();
                if (d.signum() == 0) throw error("Modulo by zero");
                v = bounded(v.remainder(d));
            } else if (peek('(')) v = bounded(v.multiply(unary(), MC));
            else return v;
        }
    }

    private BigDecimal unary() {
        if (eat('+')) return unary();
        if (eat('-')) return unary().negate(MC);
        return power();
    }

    private BigDecimal power() {
        BigDecimal v = primary();
        if (eat('^')) {
            BigDecimal exp = unary();
            if (exp.abs().compareTo(BigDecimal.valueOf(1000)) > 0) throw error("Exponent outside supported range");
            if (exp.stripTrailingZeros().scale() <= 0) {
                int e = exp.intValueExact();
                if (e < 0 && v.signum() == 0) throw error("Division by zero");
                v = v.pow(e, MC);
            } else {
                double d = Math.pow(v.doubleValue(), exp.doubleValue());
                if (!Double.isFinite(d)) throw error("Undefined or out of range");
                v = BigDecimal.valueOf(d);
            }
        }
        return bounded(v);
    }

    private BigDecimal primary() {
        if (eat('(')) {
            BigDecimal v = sum();
            if (!eat(')')) throw error("Missing closing bracket");
            return v;
        }
        space();
        if (pos >= input.length()) throw error("Expected a number");
        char c = input.charAt(pos);
        if (Character.isLetter(c)) {
            int start = pos++;
            while (pos < input.length() && Character.isLetter(input.charAt(pos))) pos++;
            String name = input.substring(start, pos).toLowerCase(Locale.ROOT);
            if (name.equals("ans")) {
                if (ans == null) throw error("No previous answer");
                return ans;
            }
            if (name.equals("pi")) return PI;
            if (name.equals("e")) return E;
            if (!eat('(')) throw error("Unknown name: " + name);
            List<BigDecimal> args = new ArrayList<>();
            args.add(sum());
            while (eat(',')) args.add(sum());
            if (!eat(')')) throw error("Missing closing bracket");
            return function(name, args);
        }
        int start = pos;
        while (pos < input.length() && (digit(input.charAt(pos)) || input.charAt(pos) == '.')) pos++;
        if (pos == start) throw error("Expected a number");
        if (pos < input.length() && (input.charAt(pos) == 'e' || input.charAt(pos) == 'E')) {
            pos++;
            if (pos < input.length() && (input.charAt(pos) == '+' || input.charAt(pos) == '-')) pos++;
            while (pos < input.length() && digit(input.charAt(pos))) pos++;
        }
        try {
            return bounded(new BigDecimal(input.substring(start, pos), MC));
        } catch (NumberFormatException ex) {
            throw error("Invalid number");
        }
    }

    private BigDecimal function(String name, List<BigDecimal> args) {
        BigDecimal v = args.getFirst();
        if (name.equals("min")) return args.stream().min(BigDecimal::compareTo).orElseThrow();
        if (name.equals("max")) return args.stream().max(BigDecimal::compareTo).orElseThrow();
        if (args.size() != 1) throw error("Expected one argument");
        return switch (name) {
            case "sqrt" -> {
                if (v.signum() < 0) throw error("Square root of a negative number");
                yield v.sqrt(MC);
            }
            case "abs" -> v.abs(MC);
            case "ceil" -> v.setScale(0, RoundingMode.CEILING);
            case "floor" -> v.setScale(0, RoundingMode.FLOOR);
            case "round" -> v.setScale(0, RoundingMode.HALF_UP);
            default -> throw error("Unknown function: " + name);
        };
    }

    private static BigDecimal bounded(BigDecimal v) {
        // Bounds protect the frame rate, including huge scientific-notation literals.
        if (Math.abs((long) v.scale()) > 4096L
                || Math.abs((long) v.precision() - v.scale()) > 4096L)
            throw new IllegalArgumentException("Number outside supported range");
        return v.round(MC);
    }

    private static boolean digit(char c) { return c >= '0' && c <= '9'; }
    private void space() { while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) pos++; }
    private boolean peek(char c) { space(); return pos < input.length() && input.charAt(pos) == c; }
    private boolean eat(char c) { if (!peek(c)) return false; pos++; return true; }
    private IllegalArgumentException error(String message) { return new IllegalArgumentException(message); }
}
