package com.ruoyi.mining.domain.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 问答历史 VO。
 */
public class ChatHistoryVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private List<ChatHistoryItemVo> history;
    private List<String> suggestions;

    public List<ChatHistoryItemVo> getHistory() { return history; }
    public void setHistory(List<ChatHistoryItemVo> history) { this.history = history; }
    public List<String> getSuggestions() { return suggestions; }
    public void setSuggestions(List<String> suggestions) { this.suggestions = suggestions; }
}
