package com.backend.backend_system.common.export;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 轻量 CSV 导出：UTF-8 BOM，兼容 Excel 直接打开。
 */
public final class CsvExporter {

    private CsvExporter() {
    }

    public static void write(HttpServletResponse response, String fileName,
                             List<String> headers, List<List<Object>> rows) throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String encoded = URLEncoder.encode(fileName + ".csv", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
        try (Writer writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8)) {
            writer.write('\uFEFF');
            writer.write(line(headers));
            for (List<Object> row : rows) {
                writer.write(line(row));
            }
            writer.flush();
        }
    }

    private static String line(List<?> cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(cell(cells.get(i)));
        }
        return sb.append("\r\n").toString();
    }

    private static String cell(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString().replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ');
        if (text.contains(",") || text.contains("\"") || text.startsWith("=")) {
            // 以 = 开头的内容前置单引号，避免 Excel 当作公式执行
            String prefix = text.startsWith("=") ? "'" : "";
            return prefix + '"' + text.replace("\"", "\"\"") + '"';
        }
        return text;
    }
}
