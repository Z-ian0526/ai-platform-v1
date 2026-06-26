package com.ruoyi.mining.enums;

/**
 * Logical file type for dataset parsing.
 */
public enum FileType
{
    CSV("csv"),
    JSONL("jsonl"),
    XLSX("xlsx"),
    ZIP("zip");

    private final String extension;

    FileType(String extension)
    {
        this.extension = extension;
    }

    public String getExtension()
    {
        return extension;
    }

    /**
     * Resolve file extension to logical FileType.
     * Returns null for unrecognised extensions.
     */
    public static FileType fromExtension(String ext)
    {
        if (ext == null || ext.isEmpty()) return null;
        String lower = ext.toLowerCase();
        for (FileType ft : values())
        {
            if (ft.extension.equals(lower)) return ft;
        }
        return null;
    }
}
