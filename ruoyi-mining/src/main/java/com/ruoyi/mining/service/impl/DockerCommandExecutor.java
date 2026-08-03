package com.ruoyi.mining.service.impl;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DockerCommandExecutor
{
    @Value("${mining.deploy.docker.config-dir:}")
    private String dockerConfigDir;

    public CommandResult execute(int timeoutSeconds, String... command)
    {
        return execute(timeoutSeconds, null, command);
    }

    public CommandResult execute(int timeoutSeconds, Consumer<String> lineConsumer, String... command)
    {
        CommandResult result = new CommandResult();
        result.setCommand(String.join(" ", command));
        Process process = null;
        try
        {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.environment().put("DOCKER_CONFIG", dockerConfigPath().toString());
            process = builder.start();
            Process runningProcess = process;
            CompletableFuture<String> stdoutFuture = CompletableFuture.supplyAsync(
                    () -> readQuietly(runningProcess.getInputStream(), lineConsumer));
            CompletableFuture<String> stderrFuture = CompletableFuture.supplyAsync(
                    () -> readQuietly(runningProcess.getErrorStream(), lineConsumer));
            boolean exited = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            if (!exited)
            {
                process.destroyForcibly();
                result.setExitCode(-1);
                result.setStderr("Command timed out after " + timeoutSeconds + " seconds");
            }
            else
            {
                result.setExitCode(process.exitValue());
                result.setStderr(stderrFuture.get(5, TimeUnit.SECONDS));
            }
            result.setStdout(stdoutFuture.get(5, TimeUnit.SECONDS));
        }
        catch (Exception e)
        {
            if (e instanceof InterruptedException)
            {
                Thread.currentThread().interrupt();
            }
            if (process != null && process.isAlive())
            {
                process.destroyForcibly();
            }
            result.setExitCode(-1);
            result.setStderr(e instanceof InterruptedException ? "Command interrupted" : e.getMessage());
        }
        return result;
    }

    public Path dockerConfigPath() throws java.io.IOException
    {
        String configured = dockerConfigDir;
        if (configured == null || configured.trim().isEmpty())
        {
            configured = Paths.get(System.getProperty("java.io.tmpdir"), "mining-docker-config").toString();
        }
        Path path = Paths.get(configured).toAbsolutePath().normalize();
        Files.createDirectories(path);
        return path;
    }

    private String read(java.io.InputStream stream, Consumer<String> lineConsumer) throws java.io.IOException
    {
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8)))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                text.append(line).append('\n');
                if (lineConsumer != null && !line.isBlank())
                {
                    lineConsumer.accept(line);
                }
            }
        }
        return text.toString();
    }

    private String readQuietly(java.io.InputStream stream)
    {
        return readQuietly(stream, null);
    }

    private String readQuietly(java.io.InputStream stream, Consumer<String> lineConsumer)
    {
        try
        {
            return read(stream, lineConsumer);
        }
        catch (Exception e)
        {
            return e.getMessage();
        }
    }

    public static class CommandResult
    {
        private String command;
        private int exitCode;
        private String stdout;
        private String stderr;

        public String getCommand() { return command; }
        public void setCommand(String command) { this.command = command; }
        public int getExitCode() { return exitCode; }
        public void setExitCode(int exitCode) { this.exitCode = exitCode; }
        public String getStdout() { return stdout; }
        public void setStdout(String stdout) { this.stdout = stdout; }
        public String getStderr() { return stderr; }
        public void setStderr(String stderr) { this.stderr = stderr; }
    }
}
