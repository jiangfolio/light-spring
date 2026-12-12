package io.github.jiangbyte.light.infrastructure.web.csv;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Component;

/**
 * CSV 流式导出：统一 UTF-8 BOM + 表头 + 逐行转义。
 */
@Component
public class CsvExporter {

    /**
     * 写出 CSV：headers 为表头，rows 为每行单元格。
     */
    public void write(
            HttpServletResponse response, String filename, List<String> headers, List<List<String>> rows)
            throws IOException {
        // 1. 响应头：CSV + BOM（Excel 兼容中文）
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        Writer writer = response.getWriter();
        writer.write('\ufeff');
        // 2. 表头
        writeLine(writer, headers);
        // 3. 数据行逐行写出（避免一次性构建大字符串）
        for (List<String> row : rows) {
            writeLine(writer, row);
        }
        writer.flush();
    }

    /**
     * 单行写出：RFC4180 转义（引号、换行、逗号）。
     */
    private void writeLine(Writer writer, List<String> cells) throws IOException {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                line.append(',');
            }
            String cell = cells.get(i) == null ? "" : cells.get(i);
            if (cell.contains("\"") || cell.contains(",") || cell.contains("\n") || cell.contains("\r")) {
                line.append('"').append(cell.replace("\"", "\"\"")).append('"');
            } else {
                line.append(cell);
            }
        }
        line.append("\r\n");
        writer.write(line.toString());
    }
}
