package com.ruoyi.mining.constants;

public class MiningConstants
{
    public static final String SCENE_AI_PROSPECTING = "AI_PROSPECTING";
    public static final String SCENE_MINING_MONITOR = "MINING_MONITOR";
    public static final String SCENE_SHALE_GAS_WARNING = "SHALE_GAS_WARNING";

    // Task types
    public static final String TASK_DATASET_PARSE = "DATASET_PARSE";
    public static final String TASK_MODEL_PACKAGE_PARSE = "MODEL_PACKAGE_PARSE";
    public static final String TASK_IMAGE_VALIDATE = "IMAGE_VALIDATE";
    public static final String TASK_IMAGE_BUILD = "IMAGE_BUILD";
    public static final String TASK_MODEL_DEPLOY = "MODEL_DEPLOY";
    public static final String TASK_MODEL_UNDEPLOY = "MODEL_UNDEPLOY";
    public static final String TASK_MODEL_REDEPLOY = "MODEL_REDEPLOY";
    public static final String TASK_MODEL_REALTIME_INFER = "MODEL_REALTIME_INFER";
    public static final String TASK_MODEL_BATCH_INFER = "MODEL_BATCH_INFER";

    // Task status
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_QUEUED = "QUEUED";
    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_TIMEOUT = "TIMEOUT";
    public static final String STATUS_CANCELLED = "CANCELLED";

    // Redis Stream config
    public static final String STREAM_KEY = "mining:task:stream";
    public static final String STREAM_GROUP = "mining-worker-group";
    public static final String STREAM_CONSUMER_PREFIX = "worker-";

    // Entity status
   public static final String DATASET_STATUS_PENDING_PARSE = "PENDING_PARSE";
    public static final String FILE_PARSE_SUCCESS = "PARSE_SUCCESS";
    public static final String FILE_PARSE_FAILED = "PARSE_FAILED";
    public static final String MODEL_STATUS_PENDING_PARSE = "PENDING_PARSE";
    public static final String MODEL_STATUS_PENDING_IMAGE_VALIDATE = "PENDING_IMAGE_VALIDATE";
    public static final String MODEL_STATUS_PENDING_DEPLOY = "PENDING_DEPLOY";
    public static final String MODEL_STATUS_UPLOADED = "UPLOADED";
    public static final String MODEL_STATUS_IMAGE_BUILDING = "IMAGE_BUILDING";
    public static final String MODEL_STATUS_IMAGE_READY = "IMAGE_READY";
    public static final String MODEL_STATUS_BUILD_FAILED = "BUILD_FAILED";
    public static final String MODEL_STATUS_RUNNING = "RUNNING";
    public static final String MODEL_STATUS_DEPLOYING = "DEPLOYING";
    public static final String MODEL_STATUS_DEPLOY_FAILED = "DEPLOY_FAILED";
    public static final String MODEL_STATUS_STOPPED = "STOPPED";
    public static final String MODEL_STATUS_DELETED = "DELETED";

    // Image status
    public static final String IMAGE_STATUS_BUILDING = "BUILDING";
    public static final String IMAGE_STATUS_IMAGE_READY = "IMAGE_READY";
    public static final String IMAGE_STATUS_BUILD_FAILED = "BUILD_FAILED";

    // Build task status
    public static final String BUILD_TASK_STATUS_PENDING = "PENDING";
    public static final String BUILD_TASK_STATUS_BUILDING = "BUILDING";
    public static final String BUILD_TASK_STATUS_SUCCESS = "SUCCESS";
    public static final String BUILD_TASK_STATUS_FAILED = "FAILED";

    private MiningConstants() {}
}
