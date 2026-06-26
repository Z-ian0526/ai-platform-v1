package com.ruoyi.mining.parser;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

/**
 * Parses JSONL (newline-delimited JSON) files.
 * Each line is parsed as a flat JSON object; nested values are serialized back to string.
 */
@Component
public class JsonlFileParser implements FileParser
{
    private static final Logger log = LoggerFactory.getLogger(JsonlFileParser.class);
    private static final int PREVIEW_LIMIT = 1000;

    @Override
    public ParseResult parse(InputStream input, String fileName) throws Exception
    {
        Set<String> headerSet = new LinkedHashSet<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        long totalRows = 0;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8)))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;

                totalRows++;
                try
                {
                    JSONObject obj = JSON.parseObject(trimmed);
                    Map<String, Object> flat = new LinkedHashMap<>();
                    for (Map.Entry<String, Object> entry : obj.entrySet())
                    {
                        Object value = entry.getValue();
                        if (value != null && !(value instanceof String) && !(value instanceof Number) && !(value instanceof Boolean))
                        {
                            value = JSON.toJSONString(value);
                        }
                        headerSet.add(entry.getKey());
                        flat.put(entry.getKey(), value);
                    }
                    if (rows.size() < PREVIEW_LIMIT)
                    {
                        rows.add(flat);
                    }
                }
                catch (Exception e)
                {
                    log.warn("Skipping invalid JSONL line {} in {}: {}", totalRows, fileName, e.getMessage());
                }
            }
        }

        List<String> headers = new ArrayList<>(headerSet);
        log.info("Parsed JSONL {}: {} headers, {} total rows (preview {})",
                fileName, headers.size(), totalRows, rows.size());
        return new ParseResult(headers, rows, totalRows, "JSONL");
    }
}
