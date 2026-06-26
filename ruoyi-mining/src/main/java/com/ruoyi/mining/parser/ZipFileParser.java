package com.ruoyi.mining.parser;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * ZIP parser: stores metadata only. Does NOT write dataset-structured data.
 * Produces a flat listing of zip entries (name, compressed size, uncompressed size).
 */
@Component
public class ZipFileParser implements FileParser
{
    private static final Logger log = LoggerFactory.getLogger(ZipFileParser.class);

    @Override
    public ParseResult parse(InputStream input, String fileName) throws Exception
    {
        List<String> headers = new ArrayList<>();
        headers.add("entry_name");
        headers.add("compressed_size");
        headers.add("size");

        List<Map<String, Object>> rows = new ArrayList<>();
        long totalRows = 0;

        try (ZipInputStream zis = new ZipInputStream(input))
        {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null)
            {
                if (entry.isDirectory())
                {
                    zis.closeEntry();
                    continue;
                }
                totalRows++;
                Map<String, Object> meta = new LinkedHashMap<>();
                meta.put("entry_name", entry.getName());
                meta.put("compressed_size", entry.getCompressedSize());
                meta.put("size", entry.getSize());
                rows.add(meta);
                zis.closeEntry();
            }
        }

        log.info("ZIP metadata extracted for {}: {} entries", fileName, totalRows);
        return new ParseResult(headers, rows, totalRows, "ZIP");
    }
}
