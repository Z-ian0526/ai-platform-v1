package com.ruoyi.mining.training.dataset;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import com.ruoyi.common.exception.ServiceException;

@Component
@Order(10)
public class YoloDetectionDatasetAdapter implements DatasetAdapter
{
    private static final String CONTAINER_DATA_DIR = "/workspace/data";

    private static final String[] COCO80 = {
            "person", "bicycle", "car", "motorcycle", "airplane", "bus", "train", "truck", "boat",
            "traffic light", "fire hydrant", "stop sign", "parking meter", "bench", "bird", "cat", "dog",
            "horse", "sheep", "cow", "elephant", "bear", "zebra", "giraffe", "backpack", "umbrella",
            "handbag", "tie", "suitcase", "frisbee", "skis", "snowboard", "sports ball", "kite",
            "baseball bat", "baseball glove", "skateboard", "surfboard", "tennis racket", "bottle",
            "wine glass", "cup", "fork", "knife", "spoon", "bowl", "banana", "apple", "sandwich",
            "orange", "broccoli", "carrot", "hot dog", "pizza", "donut", "cake", "chair", "couch",
            "potted plant", "bed", "dining table", "toilet", "tv", "laptop", "mouse", "remote",
            "keyboard", "cell phone", "microwave", "oven", "toaster", "sink", "refrigerator", "book",
            "clock", "vase", "scissors", "teddy bear", "hair drier", "toothbrush"
    };

    @Override
    public boolean supports(Path dataDir) throws Exception
    {
        return findExistingDatasetYaml(dataDir) != null || hasYoloRoot(dataDir);
    }

    @Override
    public PreparedDataset prepare(Path dataDir) throws Exception
    {
        Path existing = findExistingDatasetYaml(dataDir);
        if (existing != null)
        {
            return result(dataDir, existing, "Existing YOLO dataset yaml");
        }
        Path root = findYoloRoot(dataDir);
        Path train = findSplitImages(root, "train");
        Path val = findSplitImages(root, "val");
        if (train == null)
        {
            throw new ServiceException("YOLO dataset has labels/images directories but no training images: " + dataDir);
        }
        if (val == null)
        {
            val = train;
        }
        Path yaml = dataDir.resolve("dataset.yaml");
        String content = "path: " + containerDataPath(dataDir, root) + "\n"
                + "train: " + rel(root, train) + "\n"
                + "val: " + rel(root, val) + "\n"
                + "test:\n"
                + "names:\n"
                + defaultNames(root);
        Files.writeString(yaml, content, StandardCharsets.UTF_8);
        return result(dataDir, yaml, "Generated YOLO detection dataset yaml");
    }

    private PreparedDataset result(Path dataDir, Path yaml, String message)
    {
        DatasetProfile profile = new DatasetProfile();
        profile.setTaskType("OBJECT_DETECTION");
        profile.setFormat("YOLO_DETECT");
        profile.setTrainable(true);
        profile.setMessage(message);
        profile.setConfigPath(yaml);
        return new PreparedDataset(profile, dataDir, yaml);
    }

    private Path findExistingDatasetYaml(Path dataDir) throws Exception
    {
        try (java.util.stream.Stream<Path> stream = Files.walk(dataDir))
        {
            return stream.filter(Files::isRegularFile)
                    .filter(path -> {
                        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
                        return name.endsWith(".yaml") || name.endsWith(".yml");
                    })
                    .filter(this::looksLikeYoloYaml)
                    .findFirst()
                    .orElse(null);
        }
    }

    private boolean looksLikeYoloYaml(Path yaml)
    {
        try
        {
            String text = Files.readString(yaml, StandardCharsets.UTF_8).toLowerCase(Locale.ROOT);
            return text.contains("train:") && text.contains("val:") && text.contains("names:");
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private boolean hasYoloRoot(Path dataDir) throws Exception
    {
        return findYoloRoot(dataDir) != null;
    }

    private Path findYoloRoot(Path dataDir) throws Exception
    {
        if (Files.isDirectory(dataDir.resolve("images")) && Files.isDirectory(dataDir.resolve("labels")))
        {
            return dataDir;
        }
        try (java.util.stream.Stream<Path> stream = Files.walk(dataDir, 4))
        {
            return stream.filter(Files::isDirectory)
                    .filter(path -> Files.isDirectory(path.resolve("images")) && Files.isDirectory(path.resolve("labels")))
                    .findFirst()
                    .orElse(null);
        }
    }

    private Path findSplitImages(Path root, String split) throws Exception
    {
        Path[] candidates = "val".equals(split)
                ? new Path[] { root.resolve("images").resolve("val"), root.resolve("images").resolve("val2017"),
                        root.resolve("images").resolve("train2017"), root.resolve("images").resolve("train") }
                : new Path[] { root.resolve("images").resolve("train"), root.resolve("images").resolve("train2017") };
        for (Path candidate : candidates)
        {
            if (containsImages(candidate))
            {
                return candidate;
            }
        }
        return null;
    }

    private boolean containsImages(Path dir)
    {
        if (dir == null || !Files.isDirectory(dir))
        {
            return false;
        }
        try (java.util.stream.Stream<Path> stream = Files.list(dir))
        {
            return stream.anyMatch(path -> {
                String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
                return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")
                        || name.endsWith(".bmp") || name.endsWith(".webp");
            });
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private String defaultNames(Path root)
    {
        if (Files.isDirectory(root.resolve("images").resolve("train2017")))
        {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < COCO80.length; i++)
            {
                builder.append("  ").append(i).append(": ").append(COCO80[i]).append("\n");
            }
            return builder.toString();
        }
        return "  0: target\n";
    }

    private String containerDataPath(Path dataDir, Path path)
    {
        Path normalizedDataDir = dataDir.toAbsolutePath().normalize();
        Path normalizedPath = path.toAbsolutePath().normalize();
        if (normalizedDataDir.equals(normalizedPath))
        {
            return CONTAINER_DATA_DIR;
        }
        if (!normalizedPath.startsWith(normalizedDataDir))
        {
            return CONTAINER_DATA_DIR;
        }
        return CONTAINER_DATA_DIR + "/" + normalizedDataDir.relativize(normalizedPath).toString().replace("\\", "/");
    }

    private String rel(Path root, Path path)
    {
        return root.relativize(path).toString().replace("\\", "/");
    }
}
