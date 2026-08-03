package com.ruoyi.mining.training;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.domain.MiningTrainingAlgorithm;
import com.ruoyi.mining.service.IOssService;
import com.ruoyi.mining.service.impl.DockerCommandExecutor;

@Component
public class TrainingAlgorithmImageBuilder
{
    private static final String MANIFEST_JSON = "training-manifest.json";
    private static final String PROFILE_CV = "CV";
    private static final String PROFILE_NLP = "NLP";
    private static final String PROFILE_TABULAR = "TABULAR";
    private static final String PROFILE_ONNX = "ONNX";
    private static final String PROFILE_SKLEARN = "SKLEARN";
    private static final String PROFILE_AUDIO = "AUDIO";
    private static final String PROFILE_CUSTOM = "CUSTOM";

    @Value("${mining.training.image.work-dir:${java.io.tmpdir}/mining-training-image}")
    private String imageWorkDir;

    @Value("${mining.training.image.base-image:python:3.11-slim}")
    private String baseImage;

    @Value("${mining.training.image.build-timeout-seconds:900}")
    private Integer buildTimeoutSeconds;

    @Value("${mining.training.image.smoke-timeout-seconds:120}")
    private Integer smokeTimeoutSeconds;

    @Autowired
    private IOssService ossService;

    @Autowired
    private DockerCommandExecutor dockerCommandExecutor;

    public BuildResult build(MiningTrainingAlgorithm algorithm, MiningFileRecord archive)
    {
        if (algorithm == null || archive == null || StringUtils.isEmpty(archive.getObjectKey()))
        {
            throw new ServiceException("Training algorithm package is missing");
        }
        Path workDir = null;
        try
        {
            Path parent = Path.of(imageWorkDir).toAbsolutePath().normalize();
            Files.createDirectories(parent);
            workDir = Files.createTempDirectory(parent, "algorithm-" + algorithm.getId() + "-");
            unzip(archive, workDir);

            RuntimeSpec spec = resolveRuntimeSpec(workDir, algorithm);
            boolean hasDockerfile = Files.isRegularFile(workDir.resolve("Dockerfile"));
            if (!hasDockerfile && PROFILE_CUSTOM.equals(spec.runtimeProfile))
            {
                throw new ServiceException("CUSTOM training runtime requires a Dockerfile in the algorithm package");
            }
            if (!hasDockerfile)
            {
                Files.writeString(workDir.resolve("Dockerfile"), generatedDockerfile(spec), StandardCharsets.UTF_8);
            }

            String imageRef = imageRef(algorithm);
            DockerCommandExecutor.CommandResult build = dockerCommandExecutor.execute(
                    Math.max(buildTimeoutSeconds == null ? 900 : buildTimeoutSeconds, 60),
                    "docker", "build", "-t", imageRef, workDir.toString());
            if (build.getExitCode() != 0)
            {
                throw new ServiceException("Training image build failed: " + commandError(build));
            }

            DockerCommandExecutor.CommandResult smoke = runSmokeTest(imageRef, spec);
            if (smoke != null && smoke.getExitCode() != 0)
            {
                throw new ServiceException("Training image smoke test failed: " + commandError(smoke));
            }

            DockerCommandExecutor.CommandResult inspect = dockerCommandExecutor.execute(
                    60, "docker", "image", "inspect", "-f", "{{.Id}}", imageRef);
            if (inspect.getExitCode() != 0)
            {
                throw new ServiceException("Training image inspect failed: " + commandError(inspect));
            }
            BuildResult result = new BuildResult();
            result.setImageRef(imageRef);
            result.setImageId(inspect.getStdout() == null ? "" : inspect.getStdout().trim());
            result.setBuildLog(buildLog(build, smoke, spec, hasDockerfile));
            return result;
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("Training image processing failed: " + e.getMessage());
        }
        finally
        {
            deleteQuietly(workDir);
        }
    }

    private void unzip(MiningFileRecord archive, Path targetDir) throws Exception
    {
        try (InputStream input = ossService.download(archive.getObjectKey());
             ZipInputStream zis = new ZipInputStream(input, StandardCharsets.UTF_8))
        {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null)
            {
                Path target = targetDir.resolve(entry.getName()).normalize();
                if (!target.startsWith(targetDir))
                {
                    throw new ServiceException("Invalid algorithm package entry path: " + entry.getName());
                }
                if (entry.isDirectory())
                {
                    Files.createDirectories(target);
                }
                else
                {
                    Files.createDirectories(target.getParent());
                    Files.copy(zis, target, StandardCopyOption.REPLACE_EXISTING);
                }
                zis.closeEntry();
            }
        }
    }

    private RuntimeSpec resolveRuntimeSpec(Path workDir, MiningTrainingAlgorithm algorithm) throws Exception
    {
        RuntimeSpec spec = RuntimeSpec.defaults(defaultBaseImage(null));
        applyJsonManifest(workDir.resolve(MANIFEST_JSON), spec);
        applyYamlManifest(workDir.resolve("algorithm.yaml"), spec);
        applyYamlManifest(workDir.resolve("algorithm.yml"), spec);

        String requirements = readRequirements(workDir.resolve("requirements.txt"));
        if (StringUtils.isEmpty(spec.runtimeProfile))
        {
            spec.runtimeProfile = inferProfile(requirements, algorithm);
        }
        if (StringUtils.isEmpty(spec.baseImage))
        {
            spec.baseImage = defaultBaseImage(spec.pythonVersion);
        }
        applyProfileDefaults(spec);
        inferSmokeImports(requirements, spec);
        return spec;
    }

    private String defaultBaseImage(String pythonVersion)
    {
        if (!StringUtils.isEmpty(pythonVersion))
        {
            return "python:" + pythonVersion.trim() + "-slim";
        }
        return StringUtils.isEmpty(baseImage) ? "python:3.11-slim" : baseImage.trim();
    }

    private void applyJsonManifest(Path file, RuntimeSpec spec) throws Exception
    {
        if (!Files.isRegularFile(file))
        {
            return;
        }
        JSONObject json = JSONObject.parseObject(Files.readString(file, StandardCharsets.UTF_8));
        spec.runtimeProfile = normalizeProfile(json.getString("runtimeProfile"), spec.runtimeProfile);
        spec.baseImage = firstNonEmpty(json.getString("baseImage"), spec.baseImage);
        spec.pythonVersion = firstNonEmpty(json.getString("pythonVersion"), spec.pythonVersion);
        addArray(spec.systemPackages, json.getJSONArray("systemPackages"));
        addArray(spec.smokeImports, json.getJSONArray("smokeImports"));
    }

    private void applyYamlManifest(Path file, RuntimeSpec spec) throws Exception
    {
        if (!Files.isRegularFile(file))
        {
            return;
        }
        String section = "";
        for (String raw : Files.readString(file, StandardCharsets.UTF_8).split("\\R"))
        {
            String line = raw.stripTrailing();
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#"))
            {
                continue;
            }
            if (!line.startsWith(" ") && trimmed.endsWith(":"))
            {
                section = trimmed.substring(0, trimmed.length() - 1);
                continue;
            }
            if (!line.startsWith(" ") && trimmed.contains(":"))
            {
                int idx = trimmed.indexOf(':');
                String key = trimmed.substring(0, idx).trim();
                String value = unquote(trimmed.substring(idx + 1));
                if ("runtimeProfile".equals(key)) spec.runtimeProfile = normalizeProfile(value, spec.runtimeProfile);
                else if ("baseImage".equals(key)) spec.baseImage = firstNonEmpty(value, spec.baseImage);
                else if ("pythonVersion".equals(key)) spec.pythonVersion = firstNonEmpty(value, spec.pythonVersion);
                section = "";
                continue;
            }
            if (trimmed.startsWith("- "))
            {
                String item = unquote(trimmed.substring(2));
                if ("systemPackages".equals(section)) add(spec.systemPackages, item);
                else if ("smokeImports".equals(section)) add(spec.smokeImports, item);
            }
        }
    }

    private String readRequirements(Path file) throws Exception
    {
        return Files.isRegularFile(file) ? Files.readString(file, StandardCharsets.UTF_8).toLowerCase(Locale.ROOT) : "";
    }

    private String inferProfile(String requirements, MiningTrainingAlgorithm algorithm)
    {
        String combined = (requirements + "\n" + nullToEmpty(algorithm.getFramework()) + "\n"
                + nullToEmpty(algorithm.getAlgorithmType())).toLowerCase(Locale.ROOT);
        if (containsAny(combined, "ultralytics", "opencv", "cv2", "torchvision", "detect", "segmentation", "classification"))
        {
            return PROFILE_CV;
        }
        if (containsAny(combined, "transformers", "tokenizers", "sentence-transformers", "bert", "nlp"))
        {
            return PROFILE_NLP;
        }
        if (containsAny(combined, "onnxruntime", "onnx"))
        {
            return PROFILE_ONNX;
        }
        if (containsAny(combined, "scikit-learn", "sklearn"))
        {
            return PROFILE_SKLEARN;
        }
        if (containsAny(combined, "librosa", "soundfile", "torchaudio", "audio"))
        {
            return PROFILE_AUDIO;
        }
        if (containsAny(combined, "pandas", "xgboost", "lightgbm", "catboost", "tabular"))
        {
            return PROFILE_TABULAR;
        }
        return "PYTHON";
    }

    private void applyProfileDefaults(RuntimeSpec spec)
    {
        String profile = normalizeProfile(spec.runtimeProfile, "PYTHON");
        spec.runtimeProfile = profile;
        switch (profile)
        {
            case PROFILE_CV:
                addAll(spec.systemPackages, "libgl1", "libglib2.0-0", "libxcb1", "libxext6", "libsm6", "libxrender1", "libgomp1");
                add(spec.smokeImports, "cv2");
                break;
            case PROFILE_NLP:
                addAll(spec.systemPackages, "libgomp1");
                break;
            case PROFILE_ONNX:
                addAll(spec.systemPackages, "libgomp1");
                break;
            case PROFILE_SKLEARN:
            case PROFILE_TABULAR:
                addAll(spec.systemPackages, "libgomp1");
                break;
            case PROFILE_AUDIO:
                addAll(spec.systemPackages, "libsndfile1", "ffmpeg", "libgomp1");
                break;
            case PROFILE_CUSTOM:
                break;
            default:
                spec.runtimeProfile = "PYTHON";
                break;
        }
    }

    private void inferSmokeImports(String requirements, RuntimeSpec spec)
    {
        if (containsAny(requirements, "ultralytics")) addAll(spec.smokeImports, "ultralytics", "cv2");
        if (containsAny(requirements, "opencv-python", "opencv-python-headless")) add(spec.smokeImports, "cv2");
        if (containsAny(requirements, "torch", "torchvision", "torchaudio")) add(spec.smokeImports, "torch");
        if (containsAny(requirements, "torchvision")) add(spec.smokeImports, "torchvision");
        if (containsAny(requirements, "scikit-learn", "sklearn")) add(spec.smokeImports, "sklearn");
        if (containsAny(requirements, "onnxruntime")) add(spec.smokeImports, "onnxruntime");
        if (containsAny(requirements, "onnx")) add(spec.smokeImports, "onnx");
        if (containsAny(requirements, "transformers")) add(spec.smokeImports, "transformers");
        if (containsAny(requirements, "datasets")) add(spec.smokeImports, "datasets");
        if (containsAny(requirements, "librosa")) add(spec.smokeImports, "librosa");
        if (containsAny(requirements, "soundfile")) add(spec.smokeImports, "soundfile");
        if (containsAny(requirements, "pandas")) add(spec.smokeImports, "pandas");
        if (containsAny(requirements, "numpy")) add(spec.smokeImports, "numpy");
    }

    private String generatedDockerfile(RuntimeSpec spec)
    {
        StringBuilder dockerfile = new StringBuilder();
        dockerfile.append("FROM ").append(spec.baseImage).append("\n")
                .append("WORKDIR /workspace/algorithm\n")
                .append("COPY . /workspace/algorithm/\n");
        if (!spec.systemPackages.isEmpty())
        {
            dockerfile.append("RUN apt-get update && apt-get install -y --no-install-recommends ")
                    .append(String.join(" ", spec.systemPackages))
                    .append(" && rm -rf /var/lib/apt/lists/*\n");
        }
        dockerfile.append("RUN python -m pip install --no-cache-dir --upgrade pip setuptools wheel\n")
                .append("RUN if [ -f requirements.txt ]; then pip install --no-cache-dir -r requirements.txt; fi\n")
                .append("CMD [\"python\", \"train.py\"]\n");
        return dockerfile.toString();
    }

    private DockerCommandExecutor.CommandResult runSmokeTest(String imageRef, RuntimeSpec spec)
    {
        if (spec.smokeImports.isEmpty())
        {
            return null;
        }
        StringBuilder script = new StringBuilder();
        for (String item : spec.smokeImports)
        {
            script.append("import ").append(item).append("\n");
        }
        script.append("print('TRAINING_IMAGE_SMOKE_OK')");
        return dockerCommandExecutor.execute(Math.max(smokeTimeoutSeconds == null ? 120 : smokeTimeoutSeconds, 30),
                "docker", "run", "--rm", imageRef, "python", "-c", script.toString());
    }

    private String buildLog(DockerCommandExecutor.CommandResult build, DockerCommandExecutor.CommandResult smoke,
            RuntimeSpec spec, boolean customDockerfile)
    {
        StringBuilder log = new StringBuilder();
        log.append("Runtime profile: ").append(spec.runtimeProfile).append("\n")
                .append("Base image: ").append(spec.baseImage).append("\n")
                .append("Dockerfile source: ").append(customDockerfile ? "package" : "generated").append("\n")
                .append("System packages: ").append(spec.systemPackages).append("\n")
                .append("Smoke imports: ").append(spec.smokeImports).append("\n")
                .append("$ ").append(build.getCommand()).append("\n")
                .append(nullToEmpty(build.getStdout())).append(nullToEmpty(build.getStderr()));
        if (smoke != null)
        {
            log.append("\n$ ").append(smoke.getCommand()).append("\n")
                    .append(nullToEmpty(smoke.getStdout())).append(nullToEmpty(smoke.getStderr()));
        }
        return log.toString();
    }

    private String imageRef(MiningTrainingAlgorithm algorithm)
    {
        String code = slug(!StringUtils.isEmpty(algorithm.getAlgorithmCode()) ? algorithm.getAlgorithmCode() : String.valueOf(algorithm.getId()));
        String version = slug(!StringUtils.isEmpty(algorithm.getVersionNo()) ? algorithm.getVersionNo() : "latest");
        return "training-algorithm/" + code + ":" + version;
    }

    private String slug(String value)
    {
        String text = value == null ? "item" : value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]+", "-");
        text = text.replaceAll("^-+", "").replaceAll("-+$", "");
        return text.isEmpty() ? "item" : text;
    }

    private boolean containsAny(String text, String... needles)
    {
        if (text == null)
        {
            return false;
        }
        for (String needle : needles)
        {
            if (text.contains(needle.toLowerCase(Locale.ROOT)))
            {
                return true;
            }
        }
        return false;
    }

    private void addArray(Set<String> target, JSONArray values)
    {
        if (values == null)
        {
            return;
        }
        for (Object value : values)
        {
            add(target, value == null ? null : String.valueOf(value));
        }
    }

    private void addAll(Set<String> target, String... values)
    {
        Arrays.stream(values).forEach(value -> add(target, value));
    }

    private void add(Set<String> target, String value)
    {
        if (!StringUtils.isEmpty(value))
        {
            target.add(value.trim());
        }
    }

    private String firstNonEmpty(String value, String fallback)
    {
        return StringUtils.isEmpty(value) ? fallback : value.trim();
    }

    private String normalizeProfile(String value, String fallback)
    {
        return StringUtils.isEmpty(value) ? fallback : value.trim().toUpperCase(Locale.ROOT).replace('-', '_');
    }

    private String unquote(String value)
    {
        String text = value == null ? "" : value.trim();
        if ((text.startsWith("\"") && text.endsWith("\"")) || (text.startsWith("'") && text.endsWith("'")))
        {
            text = text.substring(1, text.length() - 1);
        }
        return text;
    }

    private String commandError(DockerCommandExecutor.CommandResult command)
    {
        String combined = (nullToEmpty(command.getStderr()) + "\n" + nullToEmpty(command.getStdout())).trim();
        return combined.isEmpty() ? "unknown error" : tail(combined, 4000);
    }

    private String nullToEmpty(String value)
    {
        return value == null ? "" : value;
    }

    private String tail(String value, int max)
    {
        return value.length() <= max ? value : value.substring(value.length() - max);
    }

    private void deleteQuietly(Path path)
    {
        if (path == null || !Files.exists(path)) return;
        try (java.util.stream.Stream<Path> stream = Files.walk(path))
        {
            stream.sorted(Comparator.reverseOrder()).forEach(item -> {
                try { Files.deleteIfExists(item); } catch (Exception ignored) {}
            });
        }
        catch (Exception ignored) {}
    }

    private static class RuntimeSpec
    {
        private String runtimeProfile;
        private String baseImage;
        private String pythonVersion;
        private final Set<String> systemPackages = new LinkedHashSet<>();
        private final Set<String> smokeImports = new LinkedHashSet<>();

        private static RuntimeSpec defaults(String baseImage)
        {
            RuntimeSpec spec = new RuntimeSpec();
            spec.baseImage = baseImage;
            return spec;
        }
    }

    public static class BuildResult
    {
        private String imageRef;
        private String imageId;
        private String buildLog;

        public String getImageRef() { return imageRef; }
        public void setImageRef(String imageRef) { this.imageRef = imageRef; }
        public String getImageId() { return imageId; }
        public void setImageId(String imageId) { this.imageId = imageId; }
        public String getBuildLog() { return buildLog; }
        public void setBuildLog(String buildLog) { this.buildLog = buildLog; }
    }
}
