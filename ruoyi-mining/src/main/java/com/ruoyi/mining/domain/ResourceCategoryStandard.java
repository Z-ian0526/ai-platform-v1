package com.ruoyi.mining.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class ResourceCategoryStandard extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private String categoryType;
    private String categoryName;
    private String categoryCode;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCategoryType() { return categoryType; }
    public void setCategoryType(String categoryType) { this.categoryType = categoryType; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
}
