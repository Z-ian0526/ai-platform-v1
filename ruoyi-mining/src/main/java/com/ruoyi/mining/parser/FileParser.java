package com.ruoyi.mining.parser;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Unified parser contract for dataset file types.
 */
public interface FileParser
{
    /**
     * @param input  file content stream (not closed by parser)
     * @param fileName  original file name for metadata
     * @return parsed result containing headers and rows
     */
    ParseResult parse(InputStream input, String fileName) throws Exception;

    /**
     * Structured result from a successful parse.
     */
    class ParseResult
    {
        private List<String> headers;
        private List<Map<String, Object>> rows;
        private long totalRows;
        private String fileType;

        public ParseResult() {}

        public ParseResult(List<String> headers, List<Map<String, Object>> rows, long totalRows, String fileType)
        {
            this.headers = headers;
            this.rows = rows;
            this.totalRows = totalRows;
            this.fileType = fileType;
        }

        public List<String> getHeaders() { return headers; }
        public void setHeaders(List<String> headers) { this.headers = headers; }
        public List<Map<String, Object>> getRows() { return rows; }
        public void setRows(List<Map<String, Object>> rows) { this.rows = rows; }
        public long getTotalRows() { return totalRows; }
        public void setTotalRows(long totalRows) { this.totalRows = totalRows; }
        public String getFileType() { return fileType; }
        public void setFileType(String fileType) { this.fileType = fileType; }
    }
}
