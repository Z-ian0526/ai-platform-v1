package com.ruoyi.mining.parser;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Parses XLSX files. Reads the first sheet, treating row 1 as headers.
 */
@Component
public class XlsxFileParser implements FileParser
{
    private static final Logger log = LoggerFactory.getLogger(XlsxFileParser.class);
    private static final int PREVIEW_LIMIT = 1000;

    @Override
    public ParseResult parse(InputStream input, String fileName) throws Exception
    {
        List<String> headers = new ArrayList<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        long totalRows = 0;

        try (Workbook workbook = WorkbookFactory.create(input))
        {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null)
            {
                log.warn("XLSX file {} has no sheets", fileName);
                return new ParseResult(headers, rows, totalRows, "XLSX");
            }

            DataFormatter formatter = new DataFormatter();

            // First row is header
            Row headerRow = sheet.getRow(0);
            if (headerRow == null)
            {
                log.warn("XLSX file {} has no header row", fileName);
                return new ParseResult(headers, rows, totalRows, "XLSX");
            }

            for (int i = 0; i < headerRow.getLastCellNum(); i++)
            {
                Cell cell = headerRow.getCell(i);
                headers.add(cell == null ? "col_" + i : formatter.formatCellValue(cell).trim());
            }

            // Data rows
            for (int i = 1; i <= sheet.getLastRowNum(); i++)
            {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                boolean empty = true;
                Map<String, Object> record = new LinkedHashMap<>();
                for (int j = 0; j < headers.size(); j++)
                {
                    Cell cell = row.getCell(j);
                    String val = "";
                    if (cell != null)
                    {
                        val = formatter.formatCellValue(cell).trim();
                        if (!val.isEmpty()) empty = false;
                    }
                    record.put(headers.get(j), val);
                }

                if (!empty)
                {
                    totalRows++;
                    if (rows.size() < PREVIEW_LIMIT)
                    {
                        rows.add(record);
                    }
                }
            }
        }

        log.info("Parsed XLSX {}: {} headers, {} total rows (preview {})",
                fileName, headers.size(), totalRows, rows.size());
        return new ParseResult(headers, rows, totalRows, "XLSX");
    }
}
