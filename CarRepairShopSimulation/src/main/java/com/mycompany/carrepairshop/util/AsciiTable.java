package com.mycompany.carrepairshop.util;

import java.util.ArrayList;
import java.util.List;

public final class AsciiTable {
    public static String render(List<String> headers, List<String[]> rows) {
        List<int[]> rowLengths = new ArrayList<>();
        int cols = headers.size();
        int[] widths = new int[cols];
        for (int i = 0; i < cols; i++) {
            widths[i] = visibleLen(headers.get(i));
        }
        for (String[] row : rows) {
            int[] lens = new int[cols];
            for (int i = 0; i < cols; i++) {
                String cell = i < row.length ? row[i] : "";
                lens[i] = visibleLen(cell);
                if (lens[i] > widths[i]) widths[i] = lens[i];
            }
            rowLengths.add(lens);
        }
        StringBuilder sb = new StringBuilder();
        String top = border(widths, '┌', '┬', '┐', '─');
        String mid = border(widths, '├', '┼', '┤', '─');
        String bot = border(widths, '└', '┴', '┘', '─');
        sb.append(top).append('\n');
        sb.append(row(headers.toArray(new String[0]), widths)).append('\n');
        sb.append(mid).append('\n');
        for (int r = 0; r < rows.size(); r++) {
            sb.append(row(rows.get(r), widths)).append('\n');
        }
        sb.append(bot);
        return sb.toString();
    }

    private static String border(int[] widths, char left, char mid, char right, char fill) {
        StringBuilder sb = new StringBuilder();
        sb.append(left);
        for (int i = 0; i < widths.length; i++) {
            for (int j = 0; j < widths[i] + 2; j++) sb.append(fill);
            sb.append(i == widths.length - 1 ? right : mid);
        }
        return sb.toString();
    }

    private static String row(String[] cells, int[] widths) {
        StringBuilder sb = new StringBuilder();
        sb.append('│');
        for (int i = 0; i < widths.length; i++) {
            String cell = i < cells.length ? cells[i] : "";
            int pad = widths[i] - visibleLen(cell);
            sb.append(' ').append(cell).append(repeat(' ', pad)).append(' ').append('│');
        }
        return sb.toString();
    }

    // Длина без ANSI цветов
    private static int visibleLen(String s) {
        return s.replaceAll("\\u001B\\[[;\\d]*m", "").length();
    }

    private static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }

    private AsciiTable() {}
}


