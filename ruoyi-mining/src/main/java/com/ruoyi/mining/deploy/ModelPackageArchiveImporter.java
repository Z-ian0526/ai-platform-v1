package com.ruoyi.mining.deploy;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.service.IOssService;
import com.ruoyi.mining.service.impl.DockerCommandExecutor;

@Component
public class ModelPackageArchiveImporter
{
    private static final int DEFAULT_PORT = 8000;

    @Value("${mining.model.package.work-dir:${java.io.tmpdir}/mining-model-package}")
    private String packageWorkDir;

    @Value("${mining.model.package.docker-build-timeout-seconds:900}")
    private Integer dockerBuildTimeoutSeconds;

    @Value("${mining.model.package.base-image:python:3.11-slim}")
    private String baseImage;

    @Autowired
    private IOssService ossService;

    @Autowired
    private DockerCommandExecutor dockerCommandExecutor;

    public ImportResult importPackage(Long modelId, Long versionId, MiningFileRecord archive,
            Integer fallbackPort, String fallbackHealthPath, String fallbackPredictPath, String fallbackPredictMethod)
    {
        if (archive == null || StringUtils.isEmpty(archive.getObjectKey()))
        {
            throw new ServiceException("Model package file record is missing");
        }
        Path workDir = null;
        try
        {
            Path parent = Path.of(packageWorkDir).toAbsolutePath().normalize();
            Files.createDirectories(parent);
            workDir = Files.createTempDirectory(parent, "model-" + modelId + "-" + versionId + "-");
            unzip(archive, workDir);

            JSONObject manifest = readManifest(workDir);
            int port = manifestPort(manifest, fallbackPort == null ? DEFAULT_PORT : fallbackPort);
            String healthPath = manifestPath(manifest, "healthCheckPath", fallbackHealthPath, "/health");
            String predictPath = manifestPath(manifest, "predictPath", fallbackPredictPath, "/predict");
            String predictMethod = StringUtils.isEmpty(fallbackPredictMethod) ? "POST" : fallbackPredictMethod;

            boolean hasDockerfile = Files.isRegularFile(workDir.resolve("Dockerfile"));
            if (!hasDockerfile)
            {
                Path modelFile = findModelFile(workDir);
                generateServingFiles(workDir, modelFile, manifest, port, healthPath, predictPath);
            }

            String imageName = "mining-model-package-" + modelId + "-" + versionId;
            String tag = "latest";
            String imageRef = "model-package/" + imageName + ":" + tag;
            DockerCommandExecutor.CommandResult build = dockerCommandExecutor.execute(
                    Math.max(dockerBuildTimeoutSeconds == null ? 900 : dockerBuildTimeoutSeconds, 60),
                    "docker", "build", "-t", imageRef, workDir.toString());
            if (build.getExitCode() != 0)
            {
                throw new ServiceException("Model package image build failed: " + commandError(build));
            }

            DockerCommandExecutor.CommandResult inspect = dockerCommandExecutor.execute(
                    60, "docker", "image", "inspect", "-f", "{{.Id}}", imageRef);
            if (inspect.getExitCode() != 0)
            {
                throw new ServiceException("Built model image inspect failed: " + commandError(inspect));
            }

            ImportResult result = new ImportResult();
            result.setImageRef(imageRef);
            result.setImageId(inspect.getStdout() == null ? "" : inspect.getStdout().trim());
            result.setRegistry("local");
            result.setProject("model-package");
            result.setImageName(imageName);
            result.setTag(tag);
            result.setPort(port);
            result.setHealthCheckPath(healthPath);
            result.setPredictPath(predictPath);
            result.setPredictMethod(predictMethod);
            result.setBuildLog("$ " + build.getCommand() + "\n" + nullToEmpty(build.getStdout())
                    + nullToEmpty(build.getStderr()));
            return result;
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("Model package processing failed: " + e.getMessage());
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
                    throw new ServiceException("Invalid model package entry path: " + entry.getName());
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

    private JSONObject readManifest(Path workDir)
    {
        Path manifest = workDir.resolve("model-manifest.json");
        if (!Files.isRegularFile(manifest))
        {
            return new JSONObject();
        }
        try
        {
            return JSONObject.parseObject(Files.readString(manifest, StandardCharsets.UTF_8));
        }
        catch (Exception e)
        {
            throw new ServiceException("model-manifest.json must be a valid JSON object");
        }
    }

    private Path findModelFile(Path workDir) throws Exception
    {
        List<String> preferred = List.of("best.pt", "best.pth", "model.pt", "model.pth",
                "model.onnx", "model.pkl", "model.keras", "model.h5", "model.pb");
        for (String name : preferred)
        {
            Path file = workDir.resolve(name);
            if (Files.isRegularFile(file))
            {
                return file;
            }
        }
        try (java.util.stream.Stream<Path> stream = Files.walk(workDir))
        {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(path -> isModelFile(path.getFileName().toString()))
                    .findFirst()
                    .orElseThrow(() -> new ServiceException(
                            "Model package must contain a model file, or include Dockerfile with a complete serving app"));
        }
    }

    private boolean isModelFile(String name)
    {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".pt") || lower.endsWith(".pth") || lower.endsWith(".onnx")
                || lower.endsWith(".pkl") || lower.endsWith(".keras")
                || lower.endsWith(".h5") || lower.endsWith(".pb");
    }

    private void generateServingFiles(Path workDir, Path modelFile, JSONObject manifest,
            int port, String healthPath, String predictPath) throws Exception
    {
        if (modelFile == null)
        {
            throw new ServiceException("Model package without Dockerfile must contain a model file");
        }
        String lower = modelFile.getFileName().toString().toLowerCase(Locale.ROOT);
        if (lower.endsWith(".pt") || lower.endsWith(".pth"))
        {
            Files.copy(modelFile, workDir.resolve("model.pt"), StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(workDir.resolve("requirements.txt"), yoloRequirements(), StandardCharsets.UTF_8);
            Files.writeString(workDir.resolve("app.py"), yoloApp(healthPath, predictPath), StandardCharsets.UTF_8);
        }
        else if (lower.endsWith(".onnx"))
        {
            Files.copy(modelFile, workDir.resolve("model.onnx"), StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(workDir.resolve("requirements.txt"), onnxRequirements(), StandardCharsets.UTF_8);
            Files.writeString(workDir.resolve("app.py"), onnxApp(healthPath, predictPath), StandardCharsets.UTF_8);
        }
        else if (lower.endsWith(".pkl"))
        {
            Files.copy(modelFile, workDir.resolve("model.pkl"), StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(workDir.resolve("requirements.txt"), sklearnRequirements(), StandardCharsets.UTF_8);
            Files.writeString(workDir.resolve("app.py"), sklearnApp(healthPath, predictPath), StandardCharsets.UTF_8);
        }
        else
        {
            throw new ServiceException("Unsupported model package format for automatic serving: "
                    + modelFile.getFileName() + ". Please include Dockerfile and app.py.");
        }
        Files.writeString(workDir.resolve("Dockerfile"), generatedDockerfile(port), StandardCharsets.UTF_8);
    }

    private int manifestPort(JSONObject manifest, int fallback)
    {
        JSONObject runtime = manifest.getJSONObject("runtime");
        Integer value = runtime == null ? null : runtime.getInteger("port");
        return value == null || value <= 0 ? fallback : value;
    }

    private String manifestPath(JSONObject manifest, String key, String fallback, String defaultValue)
    {
        JSONObject runtime = manifest.getJSONObject("runtime");
        String value = runtime == null ? null : runtime.getString(key);
        if (StringUtils.isEmpty(value))
        {
            value = fallback;
        }
        if (StringUtils.isEmpty(value))
        {
            value = defaultValue;
        }
        return value.startsWith("/") ? value : "/" + value;
    }

    private String generatedDockerfile(int port)
    {
        String image = StringUtils.isEmpty(baseImage) ? "python:3.11-slim" : baseImage.trim();
        return "FROM " + image + "\n"
                + "WORKDIR /app\n"
                + "COPY requirements.txt /app/requirements.txt\n"
                + "RUN apt-get update && apt-get install -y --no-install-recommends "
                + "libgl1 libglib2.0-0 libxcb1 libxext6 libsm6 libxrender1 "
                + "&& rm -rf /var/lib/apt/lists/*\n"
                + "RUN pip install --no-cache-dir -r /app/requirements.txt\n"
                + "COPY app.py /app/app.py\n"
                + "COPY model.* /app/\n"
                + "EXPOSE " + port + "\n"
                + "CMD [\"uvicorn\", \"app:app\", \"--host\", \"0.0.0.0\", \"--port\", \"" + port + "\"]\n";
    }

    private String yoloRequirements()
    {
        return "--extra-index-url https://download.pytorch.org/whl/cpu\n"
                + "torch==2.4.1+cpu\n"
                + "torchvision==0.19.1+cpu\n"
                + "fastapi\nuvicorn[standard]\nultralytics\nopencv-python-headless\npillow\nnumpy\n";
    }

    private String onnxRequirements()
    {
        return "fastapi\nuvicorn[standard]\nonnxruntime\npillow\nnumpy\n";
    }

    private String sklearnRequirements()
    {
        return "fastapi\nuvicorn[standard]\nscikit-learn\nnumpy\n";
    }

    private String yoloApp(String healthPath, String predictPath)
    {
        return "import base64\nimport io\nfrom fastapi import FastAPI, HTTPException\nfrom pydantic import BaseModel\n"
                + "from PIL import Image\nfrom ultralytics import YOLO\n\napp = FastAPI(title='Mining Model Package YOLO')\n"
                + "model = YOLO('/app/model.pt')\n\nclass PredictRequest(BaseModel):\n"
                + "    imageBase64: str\n    conf: float = 0.25\n\n@app.get('" + healthPath + "')\ndef health():\n"
                + "    return {'status': 'ok'}\n\n@app.get('/schema')\ndef schema():\n"
                + "    input_schema = {'type': 'object', 'required': ['imageBase64'], 'properties': {'imageBase64': {'type': 'string', 'title': 'Image data', 'format': 'base64', 'default': '', 'description': 'Base64 encoded JPEG/PNG image', 'contentMediaType': 'image/*'}, 'conf': {'type': 'number', 'title': 'Confidence threshold', 'default': 0.25, 'minimum': 0, 'maximum': 1}}}\n"
                + "    output_schema = {'type': 'object', 'properties': {'taskType': {'type': 'string'}, 'predictions': {'type': 'array', 'items': {'type': 'object', 'properties': {'label': {'type': 'string'}, 'confidence': {'type': 'number'}, 'bbox': {'type': 'array', 'items': {'type': 'number'}}}}}}}\n"
                + "    return {'taskType': 'object_detection', 'inputSchema': input_schema, 'outputSchema': output_schema}\n\n@app.post('" + predictPath + "')\ndef predict(req: PredictRequest):\n"
                + "    try:\n        raw = req.imageBase64.split(',', 1)[-1]\n"
                + "        image = Image.open(io.BytesIO(base64.b64decode(raw))).convert('RGB')\n"
                + "        results = model.predict(image, conf=req.conf, verbose=False)\n        names = getattr(model, 'names', {}) or {}\n"
                + "        predictions = []\n        for result in results:\n"
                + "            boxes = getattr(result, 'boxes', None)\n            if boxes is None:\n                continue\n"
                + "            for box in boxes:\n                cls_id = int(box.cls[0].item()) if box.cls is not None else -1\n"
                + "                predictions.append({'label': names.get(cls_id, str(cls_id)), 'confidence': float(box.conf[0].item()), 'bbox': [float(v) for v in box.xyxy[0].tolist()]})\n"
                + "        return {'taskType': 'object_detection', 'predictions': predictions}\n"
                + "    except Exception as exc:\n        raise HTTPException(status_code=400, detail=str(exc))\n";
    }

    private String onnxApp(String healthPath, String predictPath)
    {
        return "import base64\nimport io\nimport numpy as np\nimport onnxruntime as ort\nfrom fastapi import FastAPI, HTTPException\n"
                + "from pydantic import BaseModel\nfrom PIL import Image\n\napp = FastAPI(title='Mining Model Package ONNX')\n"
                + "session = ort.InferenceSession('/app/model.onnx', providers=['CPUExecutionProvider'])\n"
                + "input_meta = session.get_inputs()[0]\noutput_names = [o.name for o in session.get_outputs()]\n\n"
                + "class PredictRequest(BaseModel):\n    imageBase64: str\n\n@app.get('" + healthPath + "')\ndef health():\n"
                + "    return {'status': 'ok'}\n\n@app.get('/schema')\ndef schema():\n"
                + "    input_schema = {'type': 'object', 'required': ['imageBase64'], 'properties': {'imageBase64': {'type': 'string', 'title': 'Image data', 'format': 'base64', 'default': '', 'description': 'Base64 encoded image, resized to 640x640', 'contentMediaType': 'image/*'}}}\n"
                + "    output_schema = {'type': 'object', 'properties': {'taskType': {'type': 'string'}, 'outputs': {'type': 'array'}}}\n"
                + "    return {'taskType': 'onnx_image', 'inputSchema': input_schema, 'outputSchema': output_schema}\n\n@app.post('" + predictPath + "')\ndef predict(req: PredictRequest):\n"
                + "    try:\n        raw = req.imageBase64.split(',', 1)[-1]\n"
                + "        image = Image.open(io.BytesIO(base64.b64decode(raw))).convert('RGB').resize((640, 640))\n"
                + "        arr = np.asarray(image).astype('float32') / 255.0\n        arr = np.transpose(arr, (2, 0, 1))[None, ...]\n"
                + "        outputs = session.run(output_names, {input_meta.name: arr})\n"
                + "        return {'taskType': 'onnx', 'outputs': [o.tolist() for o in outputs]}\n"
                + "    except Exception as exc:\n        raise HTTPException(status_code=400, detail=str(exc))\n";
    }

    private String sklearnApp(String healthPath, String predictPath)
    {
        return "import pickle\nimport numpy as np\nfrom fastapi import FastAPI, HTTPException\nfrom pydantic import BaseModel\n\n"
                + "app = FastAPI(title='Mining Model Package sklearn')\nmodel = pickle.load(open('/app/model.pkl', 'rb'))\n\n"
                + "class PredictRequest(BaseModel):\n    features: list\n\n@app.get('" + healthPath + "')\ndef health():\n"
                + "    return {'status': 'ok'}\n\n@app.get('/schema')\ndef schema():\n"
                + "    input_schema = {'type': 'object', 'required': ['features'], 'properties': {'features': {'type': 'array', 'title': 'Feature array', 'items': {'type': 'number'}, 'default': []}}}\n"
                + "    output_schema = {'type': 'object', 'properties': {'taskType': {'type': 'string'}, 'predictions': {'type': 'array'}}}\n"
                + "    return {'taskType': 'tabular', 'inputSchema': input_schema, 'outputSchema': output_schema}\n\n@app.post('" + predictPath + "')\ndef predict(req: PredictRequest):\n"
                + "    try:\n        arr = np.asarray(req.features, dtype='float32')\n"
                + "        if arr.ndim == 1:\n            arr = arr.reshape(1, -1)\n"
                + "        pred = model.predict(arr)\n        return {'taskType': 'tabular', 'predictions': pred.tolist()}\n"
                + "    except Exception as exc:\n        raise HTTPException(status_code=400, detail=str(exc))\n";
    }

    private String commandError(DockerCommandExecutor.CommandResult command)
    {
        String combined = (nullToEmpty(command.getStderr()) + "\n" + nullToEmpty(command.getStdout())).trim();
        return combined.isEmpty() ? "unknown error" : tail(combined, 2000);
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
        if (path == null || !Files.exists(path))
        {
            return;
        }
        try (java.util.stream.Stream<Path> stream = Files.walk(path))
        {
            stream.sorted(Comparator.reverseOrder()).forEach(item -> {
                try { Files.deleteIfExists(item); } catch (Exception ignored) {}
            });
        }
        catch (Exception ignored) {}
    }

    public static class ImportResult
    {
        private String imageRef;
        private String imageId;
        private String registry;
        private String project;
        private String imageName;
        private String tag;
        private Integer port;
        private String healthCheckPath;
        private String predictPath;
        private String predictMethod;
        private String buildLog;

        public String getImageRef() { return imageRef; }
        public void setImageRef(String imageRef) { this.imageRef = imageRef; }
        public String getImageId() { return imageId; }
        public void setImageId(String imageId) { this.imageId = imageId; }
        public String getRegistry() { return registry; }
        public void setRegistry(String registry) { this.registry = registry; }
        public String getProject() { return project; }
        public void setProject(String project) { this.project = project; }
        public String getImageName() { return imageName; }
        public void setImageName(String imageName) { this.imageName = imageName; }
        public String getTag() { return tag; }
        public void setTag(String tag) { this.tag = tag; }
        public Integer getPort() { return port; }
        public void setPort(Integer port) { this.port = port; }
        public String getHealthCheckPath() { return healthCheckPath; }
        public void setHealthCheckPath(String healthCheckPath) { this.healthCheckPath = healthCheckPath; }
        public String getPredictPath() { return predictPath; }
        public void setPredictPath(String predictPath) { this.predictPath = predictPath; }
        public String getPredictMethod() { return predictMethod; }
        public void setPredictMethod(String predictMethod) { this.predictMethod = predictMethod; }
        public String getBuildLog() { return buildLog; }
        public void setBuildLog(String buildLog) { this.buildLog = buildLog; }
    }
}
