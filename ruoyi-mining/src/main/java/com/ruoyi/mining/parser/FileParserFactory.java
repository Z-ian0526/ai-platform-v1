package com.ruoyi.mining.parser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.mining.enums.FileType;

/**
 * Routes file-type to the correct parser implementation.
 */
@Component
public class FileParserFactory
{
    @Autowired
    private CsvFileParser csvFileParser;

    @Autowired
    private JsonlFileParser jsonlFileParser;

    @Autowired
    private XlsxFileParser xlsxFileParser;

    @Autowired
    private ZipFileParser zipFileParser;

    public FileParser getParser(FileType fileType)
    {
        if (fileType == null) return null;
        switch (fileType)
        {
            case CSV:   return csvFileParser;
            case JSONL: return jsonlFileParser;
            case XLSX:  return xlsxFileParser;
            case ZIP:   return zipFileParser;
            default:    return null;
        }
    }
}
