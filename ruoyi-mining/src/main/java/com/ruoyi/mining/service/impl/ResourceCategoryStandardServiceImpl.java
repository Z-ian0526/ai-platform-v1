package com.ruoyi.mining.service.impl;

import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.ResourceCategoryStandard;
import com.ruoyi.mining.mapper.ResourceCategoryStandardMapper;
import com.ruoyi.mining.service.IResourceCategoryStandardService;

@Service
public class ResourceCategoryStandardServiceImpl implements IResourceCategoryStandardService
{
    private static final String TYPE_SPECIALTY = "SPECIALTY";

    @Autowired
    private ResourceCategoryStandardMapper standardMapper;


    @Override
    public List<ResourceCategoryStandard> selectResourceCategoryStandardList(ResourceCategoryStandard standard)
    {
        standard.setCategoryType(normalizeType(standard.getCategoryType()));
        return standardMapper.selectResourceCategoryStandardList(standard);
    }

    @Override
    public ResourceCategoryStandard selectResourceCategoryStandardById(Long id)
    {
        return standardMapper.selectResourceCategoryStandardById(id);
    }

    @Override
    public int insertResourceCategoryStandard(ResourceCategoryStandard standard, String username)
    {
        validateStandard(standard);
        if (standardMapper.selectByTypeAndCode(standard.getCategoryType(), standard.getCategoryCode()) != null)
        {
            throw new ServiceException("同类型下编码已存在");
        }
        standard.setCreateBy(username);
        return standardMapper.insertResourceCategoryStandard(standard);
    }

    @Override
    public int updateResourceCategoryStandard(ResourceCategoryStandard standard, String username)
    {
        if (standard.getId() == null)
        {
            throw new ServiceException("分类标准ID不能为空");
        }
        validateStandard(standard);
        standard.setUpdateBy(username);
        return standardMapper.updateResourceCategoryStandard(standard);
    }

    @Override
    public int deleteResourceCategoryStandardById(Long id, String categoryType, String username)
    {
        return standardMapper.deleteResourceCategoryStandardById(id);
    }


    private void validateStandard(ResourceCategoryStandard standard)
    {
        standard.setCategoryType(normalizeType(standard.getCategoryType()));
        standard.setCategoryName(trim(standard.getCategoryName()));
        standard.setCategoryCode(trim(standard.getCategoryCode()));
        if (!TYPE_SPECIALTY.equals(standard.getCategoryType())
                && !"SCENE".equals(standard.getCategoryType())
                && !"CATEGORY".equals(standard.getCategoryType()))
        {
            throw new ServiceException("分类类型不正确");
        }
        if (standard.getCategoryName().isEmpty())
        {
            throw new ServiceException("名称不能为空");
        }
        if (standard.getCategoryCode().isEmpty())
        {
            standard.setCategoryCode(defaultCode(standard.getCategoryName()));
        }
    }

    private String normalizeType(String type)
    {
        return trim(type).toUpperCase(Locale.ROOT);
    }

    private String trim(String value)
    {
        return value == null ? "" : value.trim();
    }

    private String defaultCode(String name)
    {
        return name.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "_")
                .replaceAll("^_+|_+$", "");
    }
}
