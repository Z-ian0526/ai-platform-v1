package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.ResourceCategoryStandard;

public interface IResourceCategoryStandardService
{
    public List<ResourceCategoryStandard> selectResourceCategoryStandardList(ResourceCategoryStandard standard);

    public ResourceCategoryStandard selectResourceCategoryStandardById(Long id);

    public int insertResourceCategoryStandard(ResourceCategoryStandard standard, String username);

    public int updateResourceCategoryStandard(ResourceCategoryStandard standard, String username);

    public int deleteResourceCategoryStandardById(Long id, String categoryType, String username);
}
