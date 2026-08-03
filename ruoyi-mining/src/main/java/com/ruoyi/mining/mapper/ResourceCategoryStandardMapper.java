package com.ruoyi.mining.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.mining.domain.ResourceCategoryStandard;

public interface ResourceCategoryStandardMapper
{
    public List<ResourceCategoryStandard> selectResourceCategoryStandardList(ResourceCategoryStandard standard);

    public ResourceCategoryStandard selectResourceCategoryStandardById(Long id);

    public ResourceCategoryStandard selectByTypeAndCode(@Param("categoryType") String categoryType,
                                                        @Param("categoryCode") String categoryCode);

    public int insertResourceCategoryStandard(ResourceCategoryStandard standard);

    public int updateResourceCategoryStandard(ResourceCategoryStandard standard);

    public int deleteResourceCategoryStandardById(Long id);
}
