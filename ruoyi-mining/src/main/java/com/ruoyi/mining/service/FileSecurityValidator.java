package com.ruoyi.mining.service;

import java.util.Set;
import org.springframework.stereotype.Component;
import com.ruoyi.common.exception.ServiceException;

/**
 * 上传文件安全校验 — 拦截可执行文件/脚本等危险后缀。
 */
@Component
public class FileSecurityValidator
{
    private static final Set<String> BLOCKED = Set.of(
        "exe", "sh", "bat", "cmd", "com", "msi",
        "dll", "so", "dylib", "vbs", "ps1",
        "jar", "class", "pyc", "pyd", "wsf"
    );

    /**
     * @throws ServiceException 如果文件后缀命中黑名单
     */
    public void validate(String filename)
    {
        if (filename == null) return;
        int dot = filename.lastIndexOf('.');
        if (dot < 0) return;
        String ext = filename.substring(dot + 1).toLowerCase();
        if (BLOCKED.contains(ext))
        {
            throw new ServiceException("安全限制：不支持上传 ." + ext + " 类型文件");
        }
    }
}
