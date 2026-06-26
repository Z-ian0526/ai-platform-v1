package com.ruoyi.mining.parser;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Parses CSV files with header row.
 * Handles comma-separated values; quoting left to the caller to pre-process if needed.
 */
@Component
public class CsvFileParser implements FileParser
{
    private static final Logger log = LoggerFactory.getLogger(CsvFileParser.class);
    private static final int PREVIEW_LIMIT = 1000;

    @Override
    public ParseResult parse(InputStream input, String fileName) throws Exception
    {
        List<String> headers = new ArrayList<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        long totalRows = 0;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8)))
        {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.trim().isEmpty())
            {
                log.warn("CSV file {} has no header line", fileName);
                return new ParseResult(headers, rows, totalRows, "CSV");
            }

            String[] headerParts = headerLine.split(",", -1);
            for (String h : headerParts)
            {
                headers.add(h.trim());
            }

            String line;
            while ((line = reader.readLine()) != null)
            {
                totalRows++;
                if (rows.size() < PREVIEW_LIMIT)
                {
                    String[] parts = line.split(",", -1);
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 0; i < headers.size(); i++)
                    {
                        String val = (i < parts.length) ? parts[i].trim() : "";
                        row.put(headers.get(i), val);
                    }
                    rows.add(row);
                }
            }
        }

       log.info("Parsed CSV {}: {} headers, {} total rows (preview {})",
                fileName, headers.size(), totalRows, rows.size());
        return new ParseResult(headers, rows, totalRows, "CSV");
    }
}
