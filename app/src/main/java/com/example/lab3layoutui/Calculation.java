package com.example.lab3layoutui;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Calculation {
    public final long id;
    public final double numberA, numberB, result;
    public final String operation;
    public final long time;

    public Calculation(long id, double a, double b, String op, double result, long time) {
        this.id = id; this.numberA = a; this.numberB = b;
        this.operation = op; this.result = result; this.time = time;
    }

    public static String format(double v) {
        return new DecimalFormat("0.##########", DecimalFormatSymbols.getInstance(Locale.US))
                .format(v == 0 ? 0.0 : v);
    }

    public String getExpression() {
        return format(numberA) + " " + operation + " " + format(numberB);
    }

    public String getTimeText() {
        return new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date(time));
    }

    @Override
    public String toString() { return getExpression() + " = " + format(result); }
}
