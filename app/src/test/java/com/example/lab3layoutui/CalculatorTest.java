package com.example.lab3layoutui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class CalculatorTest {
    private static String run(String a, String op, String b) {
        return Calculation.format(Calculator.compute(Calculator.parse(a), Calculator.parse(b), op));
    }

    private static void assertInvalid(String a, String op, String b) {
        assertThrows(IllegalArgumentException.class, () -> run(a, op, b));
    }

    @Test
    public void validCalculations() {
        assertEquals("15", run("10", "+", "5"));    // TC01
        assertEquals("5", run("10", "−", "5"));     // TC02
        assertEquals("50", run("10", "×", "5"));    // TC03
        assertEquals("2.5", run("10", "÷", "4"));   // TC04
        assertEquals("-1", run("-3", "+", "2"));    // TC08
        assertEquals("0.3", run("0.1", "+", "0.2"));
    }

    @Test
    public void invalidInputs() {
        assertInvalid("10", "÷", "0");              // TC05
        assertInvalid("", "+", "1");                // TC06
        assertInvalid("-", "+", "1");               // TC07
        assertInvalid("1.2.3", "+", "1");
        assertInvalid("5f", "+", "1");
    }
}
