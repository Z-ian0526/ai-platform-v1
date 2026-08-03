package com.ruoyi.mining.training;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class TrainingProcessRegistry
{
    private final Map<Long, TrainingProcessHandle> handles = new ConcurrentHashMap<>();

    public void registerWorkDir(Long jobId, Path workDir)
    {
        handles.compute(jobId, (key, handle) -> {
            TrainingProcessHandle next = handle == null ? new TrainingProcessHandle() : handle;
            next.workDir = workDir;
            return next;
        });
    }

    public void registerContainerName(Long jobId, String containerName)
    {
        handles.compute(jobId, (key, handle) -> {
            TrainingProcessHandle next = handle == null ? new TrainingProcessHandle() : handle;
            next.containerName = containerName;
            return next;
        });
    }

    public String getContainerName(Long jobId)
    {
        TrainingProcessHandle handle = handles.get(jobId);
        return handle == null ? null : handle.containerName;
    }

    public void unregisterContainerName(Long jobId, String containerName)
    {
        handles.computeIfPresent(jobId, (key, handle) -> {
            if (containerName != null && containerName.equals(handle.containerName))
            {
                handle.containerName = null;
            }
            return handle.workDir == null && handle.process == null ? null : handle;
        });
    }

    public void registerProcess(Long jobId, Process process)
    {
        handles.compute(jobId, (key, handle) -> {
            TrainingProcessHandle next = handle == null ? new TrainingProcessHandle() : handle;
            next.process = process;
            return next;
        });
    }

    public Path getWorkDir(Long jobId)
    {
        TrainingProcessHandle handle = handles.get(jobId);
        return handle == null ? null : handle.workDir;
    }

    public boolean cancel(Long jobId)
    {
        TrainingProcessHandle handle = handles.get(jobId);
        if (handle == null || handle.process == null || !handle.process.isAlive())
        {
            return false;
        }
        handle.process.destroy();
        try
        {
            if (!handle.process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS))
            {
                handle.process.destroyForcibly();
            }
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            handle.process.destroyForcibly();
        }
        return true;
    }

    public void unregisterProcess(Long jobId, Process process)
    {
        handles.computeIfPresent(jobId, (key, handle) -> {
            if (handle.process == process)
            {
                handle.process = null;
            }
            return handle.workDir == null && handle.containerName == null ? null : handle;
        });
    }

    public boolean cleanup(Long jobId) throws IOException
    {
        return cleanup(jobId, getWorkDir(jobId));
    }

    public boolean cleanup(Long jobId, Path workDir) throws IOException
    {
        if (workDir == null || !Files.exists(workDir))
        {
            return false;
        }
        try (java.util.stream.Stream<Path> stream = Files.walk(workDir))
        {
            stream.sorted(Comparator.reverseOrder()).forEach(path -> {
                try
                {
                    Files.deleteIfExists(path);
                }
                catch (IOException e)
                {
                    throw new RuntimeException(e);
                }
            });
        }
        handles.remove(jobId);
        return true;
    }

    private static class TrainingProcessHandle
    {
        private Process process;
        private Path workDir;
        private String containerName;
    }
}
