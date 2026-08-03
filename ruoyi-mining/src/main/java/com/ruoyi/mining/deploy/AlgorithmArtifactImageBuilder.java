package com.ruoyi.mining.deploy;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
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
import com.ruoyi.mining.domain.MiningTrainingAlgorithm;
import com.ruoyi.mining.domain.MiningTrainingJob;
import com.ruoyi.mining.service.IOssService;
import com.ruoyi.mining.service.impl.DockerCommandExecutor;

@Component
public class AlgorithmArtifactImageBuilder
{
    private static final int DEFAULT_PORT = 8000;

    @Value("${mining.algorithm-artifact.work-dir:${java.io.tmpdir}/mining-algorithm-artifact}")
    private String artifactWorkDir;

    @Value("${mining.algorithm-artifact.docker-build-timeout-seconds:900}")
    private Integer dockerBuildTimeoutSeconds;

    @Autowired
    private IOssService ossService;

    @Autowired
    private DockerCommandExecutor dockerCommandExecutor;

    public ImportResult build(Long modelId, Long versionId, MiningTrainingAlgorithm algorithm, MiningTrainingJob job,
            MiningFileRecord algorithmPackage, MiningFileRecord artifact, Integer fallbackPort,
            String fallbackHealthPath, String fallbackPredictPath, String fallbackPredictMethod)
    {
        if (algorithm == null || job == null || artifact == null || StringUtils.isEmpty(artifact.getObjectKey()))
        {
            throw new ServiceException("Algorithm artifact deployment requires a successful training artifact");
        }
        if (StringUtils.isEmpty(algorithm.getTrainingImageRef()))
        {
            throw new ServiceException("Training algorithm image is not ready");
        }
        Path workDir = null;
        try
        {
            Path parent = Path.of(artifactWorkDir).toAbsolutePath().normalize();
            Files.createDirectories(parent);
            workDir = Files.createTempDirectory(parent, "model-" + modelId + "-" + versionId + "-");
            Path algorithmDir = workDir.resolve("algorithm");
            Path artifactDir = workDir.resolve("artifact");
            Files.createDirectories(algorithmDir);
            Files.createDirectories(artifactDir);
            if (algorithmPackage != null && !StringUtils.isEmpty(algorithmPackage.getObjectKey()))
            {
                unzip(algorithmPackage, algorithmDir);
            }
            unzip(artifact, artifactDir);
            validateInferenceResources(algorithmDir, artifactDir);

            int port = fallbackPort == null || fallbackPort <= 0 ? DEFAULT_PORT : fallbackPort;
            String healthPath = normalizePath(fallbackHealthPath, "/health");
            String predictPath = normalizePath(fallbackPredictPath, "/predict");
            String predictMethod = StringUtils.isEmpty(fallbackPredictMethod) ? "POST" : fallbackPredictMethod;
            Files.writeString(workDir.resolve("adapter-config.json"), adapterConfig(algorithm), StandardCharsets.UTF_8);
            Files.writeString(workDir.resolve("app.py"), generatedApp(healthPath, predictPath), StandardCharsets.UTF_8);
            Files.writeString(workDir.resolve("Dockerfile"), generatedDockerfile(algorithm.getTrainingImageRef(), port), StandardCharsets.UTF_8);

            String imageName = "algorithm-artifact-" + modelId + "-" + versionId;
            String imageRef = "algorithm-artifact/" + imageName + ":latest";
            DockerCommandExecutor.CommandResult build = dockerCommandExecutor.execute(
                    Math.max(dockerBuildTimeoutSeconds == null ? 900 : dockerBuildTimeoutSeconds, 60),
                    "docker", "build", "-t", imageRef, workDir.toString());
            if (build.getExitCode() != 0)
            {
                throw new ServiceException("Algorithm artifact image build failed: " + commandError(build));
            }
            DockerCommandExecutor.CommandResult inspect = dockerCommandExecutor.execute(
                    60, "docker", "image", "inspect", "-f", "{{.Id}}", imageRef);
            if (inspect.getExitCode() != 0)
            {
                throw new ServiceException("Algorithm artifact image inspect failed: " + commandError(inspect));
            }

            ImportResult result = new ImportResult();
            result.setImageRef(imageRef);
            result.setImageId(inspect.getStdout() == null ? "" : inspect.getStdout().trim());
            result.setRegistry("local");
            result.setProject("algorithm-artifact");
            result.setImageName(imageName);
            result.setTag("latest");
            result.setPort(port);
            result.setHealthCheckPath(healthPath);
            result.setPredictPath(predictPath);
            result.setPredictMethod(predictMethod);
            result.setBuildLog("$ " + build.getCommand() + "\n" + nullToEmpty(build.getStdout()) + nullToEmpty(build.getStderr()));
            return result;
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("Algorithm artifact processing failed: " + e.getMessage());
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
                    throw new ServiceException("Invalid artifact entry path: " + entry.getName());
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

    private void validateInferenceResources(Path algorithmDir, Path artifactDir) throws Exception
    {
        if (findPredictFile(algorithmDir) != null || findPredictFile(artifactDir) != null
                || findModelFile(artifactDir) != null || findModelFile(algorithmDir) != null)
        {
            return;
        }
        throw new ServiceException("Algorithm package or training artifact must contain predict.py or a supported model file");
    }

    private Path findPredictFile(Path root) throws Exception
    {
        if (root == null || !Files.exists(root)) return null;
        Path direct = root.resolve("predict.py");
        if (Files.isRegularFile(direct)) return direct;
        try (java.util.stream.Stream<Path> stream = Files.walk(root))
        {
            return stream.filter(Files::isRegularFile)
                    .filter(path -> "predict.py".equals(path.getFileName().toString()))
                    .findFirst()
                    .orElse(null);
        }
    }

    private Path findModelFile(Path root) throws Exception
    {
        if (root == null || !Files.exists(root)) return null;
        try (java.util.stream.Stream<Path> stream = Files.walk(root))
        {
            return stream.filter(Files::isRegularFile)
                    .filter(path -> isSupportedModelFile(path.getFileName().toString()))
                    .findFirst()
                    .orElse(null);
        }
    }

    private boolean isSupportedModelFile(String name)
    {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".pt") || lower.endsWith(".pth") || lower.endsWith(".onnx")
                || lower.endsWith(".pkl") || lower.endsWith(".joblib")
                || lower.endsWith(".keras") || lower.endsWith(".h5") || lower.endsWith(".pb");
    }

    private String adapterConfig(MiningTrainingAlgorithm algorithm)
    {
        JSONObject config = new JSONObject();
        config.put("algorithmType", algorithm == null ? null : algorithm.getAlgorithmType());
        config.put("framework", algorithm == null ? null : algorithm.getFramework());
        config.put("entrypoint", algorithm == null ? null : algorithm.getEntrypoint());
        if (algorithm != null && !StringUtils.isEmpty(algorithm.getDefaultParamsJson()))
        {
            try
            {
                JSONObject defaults = JSONObject.parseObject(algorithm.getDefaultParamsJson());
                config.put("defaults", defaults);
                JSONObject inference = defaults.getJSONObject("inference");
                if (inference != null)
                {
                    config.put("inference", inference);
                }
            }
            catch (Exception ignored)
            {
                config.put("defaultsRaw", algorithm.getDefaultParamsJson());
            }
        }
        return config.toJSONString();
    }

    private String generatedDockerfile(String baseImage, int port)
    {
        return "FROM " + baseImage + "\n"
                + "WORKDIR /workspace\n"
                + "COPY algorithm /workspace/algorithm\n"
                + "COPY artifact /workspace/artifact\n"
                + "COPY app.py /workspace/app.py\n"
                + "COPY adapter-config.json /workspace/adapter-config.json\n"
                + "RUN python -m pip install --no-cache-dir fastapi uvicorn[standard] pydantic\n"
                + "EXPOSE " + port + "\n"
                + "CMD [\"uvicorn\", \"app:app\", \"--host\", \"0.0.0.0\", \"--port\", \"" + port + "\"]\n";
    }

    private String generatedApp(String healthPath, String predictPath)
    {
        return """
import base64
import importlib.util
import inspect
import io
import json
import os
import subprocess
import sys
import tempfile
from pathlib import Path

from fastapi import Body, FastAPI, HTTPException

app = FastAPI(title='Mining Algorithm Artifact')
ALGORITHM_DIR = Path('/workspace/algorithm')
ARTIFACT_DIR = Path('/workspace/artifact')
CONFIG_FILE = Path('/workspace/adapter-config.json')
CONFIG = json.loads(CONFIG_FILE.read_text(encoding='utf-8')) if CONFIG_FILE.exists() else {}
INFERENCE = CONFIG.get('inference') or {}
PREDICT_FILE = None
_module = None
_yolo_model = None
_sklearn_model = None
_onnx_session = None

DEFAULT_MODEL_PATTERNS = [
    'best.pt', 'model.pt', 'weights/best.pt', 'runs/**/weights/best.pt',
    '*.pt', '*.pth', '*.onnx', '*.pkl', '*.joblib', '*.keras', '*.h5', '*.pb'
]

def _norm(value):
    return str(value or '').strip().lower().replace('-', '_')

def _as_list(value):
    if value is None:
        return []
    return value if isinstance(value, list) else [value]

def _configured_patterns():
    artifact_cfg = INFERENCE.get('artifact') if isinstance(INFERENCE.get('artifact'), dict) else {}
    patterns = []
    patterns.extend(_as_list(artifact_cfg.get('weightsPatterns')))
    defaults = CONFIG.get('defaults') if isinstance(CONFIG.get('defaults'), dict) else {}
    patterns.extend(_as_list(defaults.get('modelPatterns')))
    patterns.extend(DEFAULT_MODEL_PATTERNS)
    return [str(item) for item in patterns if item]

def _find_first_file(root, names):
    for name in names:
        direct = root / name
        if direct.is_file():
            return direct
    for name in names:
        matches = sorted(root.rglob(name))
        for item in matches:
            if item.is_file():
                return item
    return None

def _find_predict_file():
    entrypoint = INFERENCE.get('entrypoint') or CONFIG.get('entrypoint') or 'predict.py'
    candidates = []
    for root in [ALGORITHM_DIR, ARTIFACT_DIR]:
        value = str(entrypoint).strip()
        if value:
            parts = value.split()
            script = next((p for p in parts if p.endswith('.py')), value)
            candidates.append(root / script)
        candidates.append(root / 'predict.py')
    for candidate in candidates:
        if candidate.is_file():
            return candidate
    return _find_first_file(ALGORITHM_DIR, ['predict.py']) or _find_first_file(ARTIFACT_DIR, ['predict.py'])

def _find_model_file(exts=None):
    for root in [ARTIFACT_DIR, ALGORITHM_DIR]:
        for pattern in _configured_patterns():
            for item in sorted(root.rglob(pattern)):
                if item.is_file() and (not exts or item.suffix.lower() in exts):
                    return item
    return None

def _image_value(payload):
    input_cfg = INFERENCE.get('input') if isinstance(INFERENCE.get('input'), dict) else {}
    keys = [input_cfg.get('imageField'), 'image', 'imageBase64', 'image_base64', 'data', 'file']
    for key in keys:
        if key and payload.get(key):
            return payload.get(key)
    raise ValueError('Image payload is missing. Expected field image or imageBase64.')

def _threshold(payload):
    input_cfg = INFERENCE.get('input') if isinstance(INFERENCE.get('input'), dict) else {}
    keys = [input_cfg.get('thresholdField'), 'threshold', 'conf', 'confidence']
    for key in keys:
        if key and payload.get(key) is not None:
            try:
                return float(payload.get(key))
            except Exception:
                pass
    return 0.25

def _decode_image_bytes(payload):
    value = _image_value(payload)
    if isinstance(value, dict):
        value = value.get('base64') or value.get('data') or value.get('url')
    if not isinstance(value, str):
        raise ValueError('Image field must be a base64 string.')
    raw = value.split(',', 1)[-1]
    return base64.b64decode(raw)

def _write_temp_image(payload):
    suffix = '.jpg'
    value = _image_value(payload)
    if isinstance(value, str) and value.startswith('data:image/png'):
        suffix = '.png'
    fd, name = tempfile.mkstemp(prefix='mining-predict-', suffix=suffix)
    with os.fdopen(fd, 'wb') as out:
        out.write(_decode_image_bytes(payload))
    return Path(name)

def _load_predict_module():
    global _module, PREDICT_FILE
    if _module is not None:
        return _module
    PREDICT_FILE = PREDICT_FILE or _find_predict_file()
    if PREDICT_FILE is None:
        return None
    sys.path.insert(0, str(PREDICT_FILE.parent))
    spec = importlib.util.spec_from_file_location('mining_predict_module', PREDICT_FILE)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    _module = module
    return module

def _has_function_predict():
    try:
        module = _load_predict_module()
        return module is not None and callable(getattr(module, 'predict', None))
    except BaseException:
        return False

def _select_adapter():
    explicit = _norm(INFERENCE.get('mode'))
    if explicit:
        return explicit
    framework = _norm(CONFIG.get('framework'))
    task_type = _norm(CONFIG.get('algorithmType'))
    if _has_function_predict():
        return 'function'
    if 'yolo' in framework or 'ultralytics' in framework or task_type == 'object_detection':
        if _find_model_file({'.pt', '.pth'}):
            return 'ultralytics_api'
        if _find_predict_file():
            return 'yolo_cli'
    if _find_model_file({'.onnx'}):
        return 'onnx'
    if _find_model_file({'.pkl', '.joblib'}):
        return 'sklearn'
    return 'generic_cli' if _find_predict_file() else 'unsupported'

def _context():
    return {
        'algorithmDir': str(ALGORITHM_DIR),
        'artifactDir': str(ARTIFACT_DIR),
        'modelFile': str(_find_model_file() or ''),
        'predictFile': str(_find_predict_file() or ''),
        'config': CONFIG,
    }

def _call_function(payload):
    module = _load_predict_module()
    fn = getattr(module, 'predict')
    params = inspect.signature(fn).parameters
    return fn(payload, _context()) if len(params) >= 2 else fn(payload)

def _normalize_detection(cls_id, label, score, bbox):
    return {
        'label': str(label),
        'score': float(score),
        'confidence': float(score),
        'bbox': [float(v) for v in bbox],
        'class_id': int(cls_id) if cls_id is not None else -1,
    }

def _call_ultralytics(payload):
    global _yolo_model
    try:
        from PIL import Image
        from ultralytics import YOLO
    except Exception as exc:
        raise RuntimeError('Ultralytics adapter requires ultralytics and pillow in the algorithm image: %s' % exc)
    weights = _find_model_file({'.pt', '.pth'})
    if weights is None:
        raise RuntimeError('Training artifact does not contain YOLO weights. Expected best.pt or runs/**/weights/best.pt.')
    if _yolo_model is None:
        _yolo_model = YOLO(str(weights))
    image = Image.open(io.BytesIO(_decode_image_bytes(payload))).convert('RGB')
    results = _yolo_model.predict(image, conf=_threshold(payload), verbose=False)
    names = getattr(_yolo_model, 'names', {}) or {}
    detections = []
    for result in results:
        boxes = getattr(result, 'boxes', None)
        if boxes is None:
            continue
        for box in boxes:
            cls_id = int(box.cls[0].item()) if getattr(box, 'cls', None) is not None else -1
            label = names.get(cls_id, str(cls_id)) if isinstance(names, dict) else str(cls_id)
            score = float(box.conf[0].item()) if getattr(box, 'conf', None) is not None else 0.0
            bbox = box.xyxy[0].tolist()
            detections.append(_normalize_detection(cls_id, label, score, bbox))
    return {'taskType': 'object_detection', 'count': len(detections), 'detections': detections, 'predictions': detections}

def _call_yolo_cli(payload):
    predict_file = _find_predict_file()
    weights = _find_model_file({'.pt', '.pth'})
    if predict_file is None:
        raise RuntimeError('YOLO CLI adapter requires predict.py in the algorithm package or artifact.')
    if weights is None:
        raise RuntimeError('Training artifact does not contain YOLO weights. Expected best.pt or runs/**/weights/best.pt.')
    source = _write_temp_image(payload)
    try:
        cmd = [sys.executable, str(predict_file), '--weights', str(weights), '--source', str(source), '--conf', str(_threshold(payload))]
        proc = _run_command(cmd, predict_file.parent, payload)
        text = proc.stdout.strip()
        if text:
            try:
                return json.loads(text)
            except Exception:
                return {'taskType': 'object_detection', 'count': 0, 'detections': [], 'stdout': text}
        return {'taskType': 'object_detection', 'count': 0, 'detections': []}
    finally:
        try:
            source.unlink(missing_ok=True)
        except Exception:
            pass

def _call_onnx(payload):
    global _onnx_session
    try:
        import numpy as np
        import onnxruntime as ort
        from PIL import Image
    except Exception as exc:
        raise RuntimeError('ONNX adapter requires onnxruntime, pillow and numpy in the algorithm image: %s' % exc)
    model_file = _find_model_file({'.onnx'})
    if model_file is None:
        raise RuntimeError('Training artifact does not contain an ONNX model file.')
    if _onnx_session is None:
        _onnx_session = ort.InferenceSession(str(model_file), providers=['CPUExecutionProvider'])
    input_meta = _onnx_session.get_inputs()[0]
    output_names = [item.name for item in _onnx_session.get_outputs()]
    image = Image.open(io.BytesIO(_decode_image_bytes(payload))).convert('RGB').resize((640, 640))
    arr = np.asarray(image).astype('float32') / 255.0
    arr = np.transpose(arr, (2, 0, 1))[None, ...]
    outputs = _onnx_session.run(output_names, {input_meta.name: arr})
    return {'taskType': 'onnx_image', 'outputs': [out.tolist() for out in outputs]}

def _call_sklearn(payload):
    global _sklearn_model
    try:
        import joblib
        import numpy as np
    except Exception as exc:
        raise RuntimeError('sklearn adapter requires joblib and numpy in the algorithm image: %s' % exc)
    model_file = _find_model_file({'.pkl', '.joblib'})
    if model_file is None:
        raise RuntimeError('Training artifact does not contain a .pkl or .joblib model file.')
    if _sklearn_model is None:
        _sklearn_model = joblib.load(str(model_file))
    features = payload.get('features')
    if features is None:
        raise ValueError('Tabular prediction payload is missing features.')
    arr = np.asarray(features, dtype='float32')
    if arr.ndim == 1:
        arr = arr.reshape(1, -1)
    pred = _sklearn_model.predict(arr)
    return {'taskType': 'tabular', 'predictions': pred.tolist()}

def _run_command(cmd, cwd, payload):
    env = os.environ.copy()
    env['MINING_ARTIFACT_DIR'] = str(ARTIFACT_DIR)
    env['MODEL_DIR'] = str(ARTIFACT_DIR)
    env['ARTIFACT_DIR'] = str(ARTIFACT_DIR)
    env['MINING_MODEL_FILE'] = str(_find_model_file() or '')
    proc = subprocess.run(cmd, input=json.dumps(payload), text=True, capture_output=True, cwd=str(cwd), env=env, timeout=120)
    if proc.returncode != 0:
        err = proc.stderr.strip() or proc.stdout.strip() or ('predict script exited with code %s' % proc.returncode)
        if '--weights' in err and '--source' in err:
            err = 'Predict script is CLI-style but was not declared or inferred correctly. Add inference.mode=yolo_cli, or provide a predict(payload) function.'
        raise RuntimeError(err)
    return proc

def _call_generic_cli(payload):
    predict_file = _find_predict_file()
    if predict_file is None:
        raise RuntimeError('No predict.py found for generic CLI adapter.')
    proc = _run_command([sys.executable, str(predict_file)], predict_file.parent, payload)
    text = proc.stdout.strip()
    return json.loads(text) if text else {}

@app.get('__HEALTH_PATH__')
def health():
    return {
        'status': 'ok',
        'adapter': _select_adapter(),
        'predictFile': str(_find_predict_file() or ''),
        'modelFile': str(_find_model_file() or ''),
    }

@app.get('/schema')
def schema():
    adapter = _select_adapter()
    if adapter in ('ultralytics_api', 'yolo_cli'):
        input_schema = {'type': 'object', 'required': ['image'], 'properties': {'image': {'type': 'string', 'format': 'base64'}, 'threshold': {'type': 'number', 'default': 0.25, 'minimum': 0, 'maximum': 1}}}
        output_schema = {'type': 'object', 'properties': {'count': {'type': 'integer'}, 'detections': {'type': 'array'}}}
        return {'taskType': 'object_detection', 'adapter': adapter, 'inputSchema': input_schema, 'outputSchema': output_schema}
    return {'taskType': 'algorithm_artifact', 'adapter': adapter, 'inputSchema': {'type': 'object', 'additionalProperties': True}, 'outputSchema': {'type': 'object', 'additionalProperties': True}}

@app.post('__PREDICT_PATH__')
def predict(payload: dict = Body(default_factory=dict)):
    try:
        adapter = _select_adapter()
        if adapter == 'function':
            return _call_function(payload)
        if adapter in ('ultralytics_api', 'yolo_api'):
            return _call_ultralytics(payload)
        if adapter == 'yolo_cli':
            return _call_yolo_cli(payload)
        if adapter == 'onnx':
            return _call_onnx(payload)
        if adapter == 'sklearn':
            return _call_sklearn(payload)
        if adapter in ('generic_cli', 'script_cli'):
            return _call_generic_cli(payload)
        raise RuntimeError('No supported inference adapter found. Provide predict.py, a supported model file, or inference config.')
    except Exception as exc:
        raise HTTPException(status_code=400, detail=str(exc))
""".replace("__HEALTH_PATH__", healthPath).replace("__PREDICT_PATH__", predictPath);
    }

    private String normalizePath(String value, String fallback)
    {
        String path = StringUtils.isEmpty(value) ? fallback : value.trim();
        return path.startsWith("/") ? path : "/" + path;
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
        if (path == null || !Files.exists(path)) return;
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
