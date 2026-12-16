package com.example.lab3layoutui;

public final class Calculator {
    private Calculator() {}

    public static double parse(String raw) {
        String s = raw.trim();
        if (s.isEmpty()) throw new IllegalArgumentException("Please enter both numbers");
        if (!s.matches("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)"))
            throw new IllegalArgumentException("Invalid number: " + s);
        return Double.parseDouble(s);
    }

    public static double compute(double a, double b, String op) {
        double r;
        switch (op) {
            case "+": r = a + b; break;
            case "−": r = a - b; break;
            case "×": r = a * b; break;
            case "÷":
                if (b == 0) throw new IllegalArgumentException("Cannot divide by zero");
                r = a / b; break;
            default: throw new IllegalArgumentException("Unsupported operation");
        }
        if (Double.isNaN(r) || Double.isInfinite(r))
            throw new IllegalArgumentException("Result is undefined");
        return r;
    }
}
