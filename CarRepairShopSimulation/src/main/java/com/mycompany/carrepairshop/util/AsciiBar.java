package com.mycompany.carrepairshop.util;

public final class AsciiBar {
    public static String bar(int value, int max, int width) {
        if (max <= 0) max = 1;
        if (width <= 0) width = 10;
        double ratio = Math.min(1.0, value / (double) max);
        int filled = (int) Math.round(ratio * width);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < filled; i++) sb.append('█');
        for (int i = filled; i < width; i++) sb.append('░');
        return sb.toString();
    }

    private AsciiBar() {}
}


