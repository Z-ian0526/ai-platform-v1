package com.ruoyi.mining.mapper;

import java.util.List;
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

    /** 批量插入 */
    public int batchInsert(@Param("list") List<MiningDatasetVersionFileTree> list);

    public int updateParentId(@Param("id") Long id, @Param("parentId") Long parentId);

    /** 删除某版本的全部文件树节点 */
    public int deleteByVersionId(Long versionId);
}
