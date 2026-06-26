package com.ruoyi.mining.service;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.mining.domain.MiningDatasetVersionFileTree;

public interface IDatasetArchiveService
{
    /**
     * 处理 ZIP/压缩包上传：解压 → 安全扫描 → 逐文件存入 OSS → 批量建文件树。
     *
     * @return Map 包含: archiveFileId, fileCount, totalSize, dataType, fileTree
     */
    Map<String, Object> processArchive(MultipartFile zipFile,
            Long versionId, String createBy) throws Exception;

    /**
     * 使用已上传的压缩包文件记录重建版本文件树，适用于初始版本和历史数据补偿。
     */
    Map<String, Object> rebuildArchiveFromFileRecord(Long fileRecordId,
            Long versionId, String updateBy) throws Exception;

    /**
     * 获取版本的文件树（已按 sort_order 排序）。
     */
    List<MiningDatasetVersionFileTree> getFileTree(Long versionId);

    /**
     * 根据文件树结构推荐数据类型（IMAGE/TEXT/TABLE/AUDIO/OTHER）。
     */
    String suggestDataType(List<MiningDatasetVersionFileTree> tree);

    /**
     * 下载原始压缩包流（如果版本有关联的 archiveFileId）。
     */
    InputStream downloadArchive(Long versionId);

    /**
     * 实时打包版本文件树为 ZIP 并返回流（用于文件夹上传场景）。
     */
    InputStream packVersion(Long versionId);
}
