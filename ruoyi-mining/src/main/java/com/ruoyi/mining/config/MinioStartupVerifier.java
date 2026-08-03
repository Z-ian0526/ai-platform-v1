package com.ruoyi.mining.config;

import java.io.IOException;
import java.net.URI;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MinioStartupVerifier
{
    private static final Logger log = LoggerFactory.getLogger(MinioStartupVerifier.class);
    private static final int CONNECT_TIMEOUT_MS = 1500;

    public void verifyAndStartIfNecessary(StorageProperties properties)
    {
        if (!"minio".equalsIgnoreCase(properties.getType()))
        {
            throw new IllegalStateException("Only MinIO storage is supported. Please set platform.storage.type=minio.");
        }
        if (!properties.isMinioAvailable())
        {
            throw new IllegalStateException(
                    "MinIO storage is required. Please configure endpoint, access-key and secret-key.");
        }
        if (isReachable(properties))
        {
            log.info("MinIO is reachable at {}", properties.getEndpoint());
            return;
        }
        if (!properties.isMinioAutoStart())
        {
            throw minioUnavailable(properties, "Automatic startup is disabled.");
        }
        if (!isLocalEndpoint(properties))
        {
            throw minioUnavailable(properties,
                    "Automatic startup only supports localhost endpoints. Please start the remote MinIO service manually.");
        }

        log.warn("MinIO is not reachable at {}, trying to start Docker container {}",
                properties.getEndpoint(), properties.getMinioContainerName());
        startWithDocker(properties);
        waitUntilReachable(properties);
    }

    private void startWithDocker(StorageProperties properties)
    {
        int startCode = runCommand("docker", "start", properties.getMinioContainerName());
        if (startCode == 0)
        {
            log.info("Started existing MinIO container: {}", properties.getMinioContainerName());
            return;
        }

        int runCode = runCommand("docker", "run", "-d",
                "--name", properties.getMinioContainerName(),
                "-p", portMapping(properties, false),
                "-p", portMapping(properties, true),
                "-e", "MINIO_ROOT_USER=" + properties.getAccessKey(),
                "-e", "MINIO_ROOT_PASSWORD=" + properties.getSecretKey(),
                "-v", normalizeVolumePath(properties.getMinioDataDir()) + ":/data",
                "minio/minio", "server", "/data", "--console-address", ":9001");
        if (runCode != 0)
        {
            throw minioUnavailable(properties,
                    "Tried docker start and docker run, but both failed. Please ensure Docker Desktop is running.");
        }
        log.info("Created and started MinIO container: {}", properties.getMinioContainerName());
    }

    private void waitUntilReachable(StorageProperties properties)
    {
        int timeoutSeconds = Math.max(1, properties.getMinioStartTimeoutSeconds());
        Instant deadline = Instant.now().plus(Duration.ofSeconds(timeoutSeconds));
        while (Instant.now().isBefore(deadline))
        {
            if (isReachable(properties))
            {
                log.info("MinIO became reachable at {}", properties.getEndpoint());
                return;
            }
            sleepQuietly(1000);
        }
        throw minioUnavailable(properties, "Timed out waiting for MinIO to become reachable.");
    }

    private boolean isReachable(StorageProperties properties)
    {
        Endpoint endpoint = parseEndpoint(properties.getEndpoint());
        try (Socket socket = new Socket())
        {
            socket.connect(new InetSocketAddress(endpoint.host, endpoint.port), CONNECT_TIMEOUT_MS);
            return true;
        }
        catch (IOException e)
        {
            return false;
        }
    }

    private Endpoint parseEndpoint(String endpoint)
    {
        try
        {
            URI uri = URI.create(endpoint);
            String host = uri.getHost();
            int port = uri.getPort();
            if (host == null || port <= 0)
            {
                throw new IllegalArgumentException("Invalid MinIO endpoint: " + endpoint);
            }
            return new Endpoint(host, port);
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Invalid MinIO endpoint: " + endpoint, e);
        }
    }

    private String portMapping(StorageProperties properties, boolean console)
    {
        int hostPort = console ? properties.getMinioConsolePort() : parseEndpoint(properties.getEndpoint()).port;
        int containerPort = console ? 9001 : 9000;
        return hostPort + ":" + containerPort;
    }

    private boolean isLocalEndpoint(StorageProperties properties)
    {
        String host = parseEndpoint(properties.getEndpoint()).host;
        return "localhost".equalsIgnoreCase(host)
                || "127.0.0.1".equals(host)
                || "0.0.0.0".equals(host)
                || "::1".equals(host);
    }

    private String normalizeVolumePath(String path)
    {
        if (path == null || path.trim().isEmpty())
        {
            return "D:/minio-data";
        }
        return path.replace('\\', '/');
    }

    private int runCommand(String... command)
    {
        try
        {
            List<String> cmd = new ArrayList<>();
            for (String part : command)
            {
                cmd.add(part);
            }
            Process process = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            if (process.waitFor(90, TimeUnit.SECONDS))
            {
                return process.exitValue();
            }
            process.destroyForcibly();
            log.warn("Command timed out: {}", String.join(" ", command));
            return -1;
        }
        catch (IOException e)
        {
            log.warn("Failed to execute command {}: {}", String.join(" ", command), e.getMessage());
            return -1;
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    private void sleepQuietly(long millis)
    {
        try
        {
            Thread.sleep(millis);
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
    }

    private IllegalStateException minioUnavailable(StorageProperties properties, String reason)
    {
        return new IllegalStateException("MinIO is not reachable at " + properties.getEndpoint() + ". " + reason);
    }

    private static class Endpoint
    {
        private final String host;
        private final int port;

        private Endpoint(String host, int port)
        {
            this.host = host;
            this.port = port;
        }
    }
}
