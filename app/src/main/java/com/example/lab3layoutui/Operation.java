package com.example.lab3layoutui;

/** Ký hiệu, tên, biểu tượng và màu của từng phép toán. */
public enum Operation {
    ADD("+", R.string.name_add, R.drawable.ic_add, R.color.add, R.color.add_light),
    SUBTRACT("−", R.string.name_subtract, R.drawable.ic_subtract, R.color.subtract, R.color.subtract_light),
    MULTIPLY("×", R.string.name_multiply, R.drawable.ic_multiply, R.color.multiply, R.color.multiply_light),
    DIVIDE("÷", R.string.name_divide, R.drawable.ic_divide, R.color.divide, R.color.divide_light);

    public final String symbol;
    public final int nameRes, iconRes, colorRes, lightColorRes;

    Operation(String symbol, int nameRes, int iconRes, int colorRes, int lightColorRes) {
        this.symbol = symbol;
        this.nameRes = nameRes;
        this.iconRes = iconRes;
        this.colorRes = colorRes;
        this.lightColorRes = lightColorRes;
    }

    public static boolean isSupported(String symbol) {
        for (Operation o : values()) {
            if (o.symbol.equals(symbol)) return true;
        }
        return false;
    }

    public static Operation fromSymbol(String symbol) {
        for (Operation o : values()) {
            if (o.symbol.equals(symbol)) return o;
        }
        throw new IllegalArgumentException("Unsupported operation: " + symbol);
    }
}
