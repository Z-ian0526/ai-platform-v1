package com.ruoyi.mining.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.mining.domain.MiningDatasetVersionFileTree;

public interface MiningDatasetVersionFileTreeMapper
{
    /** 查询某版本下全部文件树节点 */
    public List<MiningDatasetVersionFileTree> selectByVersionId(Long versionId);

    /** 查询某版本下指定 entry_type 的节点（如只查 FILE） */
    public List<MiningDatasetVersionFileTree> selectByVersionIdAndType(
            @Param("versionId") Long versionId,
            @Param("entryType") String entryType);

    /** 按 id 查询单个节点 */
    public MiningDatasetVersionFileTree selectById(Long id);

    /** 查询某目录下的直接子节点，parentId 为空时查询根节点 */
    public List<MiningDatasetVersionFileTree> selectChildren(
            @Param("versionId") Long versionId,
            @Param("parentId") Long parentId,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize);

    public int countChildren(@Param("versionId") Long versionId,
            @Param("parentId") Long parentId);

    public List<Map<String, Object>> selectExtensionStats(Long versionId);

    /** 批量插入 */
    public int batchInsert(@Param("list") List<MiningDatasetVersionFileTree> list);

    public int updateParentId(@Param("id") Long id, @Param("parentId") Long parentId);

    /** 删除某版本的全部文件树节点 */
    public int deleteByVersionId(Long versionId);
}
