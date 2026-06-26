package com.ruoyi.mining.parser;

/**
 * Wraps parsing failures with clear reason for recording.
 */
public class ParseException extends RuntimeException
{
    private static final long serialVersionUID = 1L;

    public ParseException(String message)
    {
        super(message);
    }

    public ParseException(String message, Throwable cause)
    {
        super(message, cause);
    }
}
