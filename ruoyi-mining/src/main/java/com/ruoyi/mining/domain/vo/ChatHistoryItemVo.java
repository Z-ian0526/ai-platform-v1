package com.ruoyi.mining.domain.vo;

import java.io.Serializable;

/**
 * 问答历史项。
 */
public class ChatHistoryItemVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String id;
    private String question;
    private String time;

    public ChatHistoryItemVo() {}
    public ChatHistoryItemVo(String id, String question, String time) { this.id = id; this.question = question; this.time = time; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
}
