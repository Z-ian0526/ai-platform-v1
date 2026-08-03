package com.ruoyi.mining.training.dataset;

import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

@Component
@Order(20)
public class CocoDetectionDatasetAdapter implements DatasetAdapter
{
    @Override
    public boolean supports(Path dataDir) throws Exception
    {
        return findCocoJson(dataDir) != null;
    }

    @Override
    public PreparedDataset prepare(Path dataDir) throws Exception
    {
        Path cocoJson = findCocoJson(dataDir);
        if (cocoJson == null)
        {
            throw new ServiceException("COCO dataset json not found: " + dataDir);
        }
        JSONObject root = JSON.parseObject(Files.readString(cocoJson, StandardCharsets.UTF_8));
        JSONArray images = root.getJSONArray("images");
        JSONArray categories = root.getJSONArray("categories");
        JSONArray annotations = root.getJSONArray("annotations");
        if (images == null || images.isEmpty() || categories == null || categories.isEmpty())
        {
            throw new ServiceException("Invalid COCO dataset. Required arrays: images, categories.");
        }
        if (annotations == null || annotations.isEmpty())
        {
            throw new ServiceException("COCO dataset is missing annotations/bbox. It has images/categories only and cannot train object detection.");
        }

        Path imageOutputDir = dataDir.resolve("images").resolve("train");
        Path labelOutputDir = dataDir.resolve("labels").resolve("train");
        Files.createDirectories(imageOutputDir);
        Files.createDirectories(labelOutputDir);

        Map<Integer, String> imageIdToName = new HashMap<>();
        Map<Integer, Path> imageIdToOutput = new HashMap<>();
        for (int i = 0; i < images.size(); i++)
        {
            JSONObject image = images.getJSONObject(i);
            Integer id = image.getInteger("id");
            String fileName = image.getString("file_name");
            if (id == null || StringUtils.isEmpty(fileName))
            {
                continue;
            }
            Path source = findImageFile(dataDir, fileName);
            if (source == null)
            {
                continue;
            }
            Path target = imageOutputDir.resolve(source.getFileName().toString());
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            imageIdToName.put(id, stripExtension(target.getFileName().toString()));
            imageIdToOutput.put(id, target);
        }

        Map<Integer, Integer> categoryIdToIndex = new LinkedHashMap<>();
        Map<Integer, String> names = new LinkedHashMap<>();
        for (int i = 0; i < categories.size(); i++)
        {
            JSONObject category = categories.getJSONObject(i);
            Integer id = category.getInteger("id");
            String name = category.getString("name");
            if (id == null || StringUtils.isEmpty(name))
            {
                continue;
            }
            int index = categoryIdToIndex.size();
            categoryIdToIndex.put(id, index);
            names.put(index, name);
        }

        Map<Integer, List<String>> labelRows = new HashMap<>();
        for (int i = 0; i < annotations.size(); i++)
        {
            JSONObject annotation = annotations.getJSONObject(i);
            Integer imageId = annotation.getInteger("image_id");
            Integer categoryId = annotation.getInteger("category_id");
            JSONArray bbox = annotation.getJSONArray("bbox");
            if (imageId == null || categoryId == null || bbox == null || bbox.size() < 4)
            {
                continue;
            }
            Path imagePath = imageIdToOutput.get(imageId);
            Integer classIndex = categoryIdToIndex.get(categoryId);
            if (imagePath == null || classIndex == null)
            {
                continue;
            }
            String row = toYoloLabelRow(classIndex, bbox, imagePath);
            if (row != null)
            {
                labelRows.computeIfAbsent(imageId, key -> new ArrayList<>()).add(row);
            }
        }
        if (labelRows.isEmpty())
        {
            throw new ServiceException("COCO dataset annotations do not contain usable bbox labels.");
        }
        for (Map.Entry<Integer, List<String>> entry : labelRows.entrySet())
        {
            String baseName = imageIdToName.get(entry.getKey());
            if (baseName != null)
            {
                Files.write(labelOutputDir.resolve(baseName + ".txt"), entry.getValue(), StandardCharsets.UTF_8);
            }
        }

        Path yaml = dataDir.resolve("dataset.yaml");
        StringBuilder content = new StringBuilder();
        content.append("path: /workspace/data\n");
        content.append("train: images/train\n");
        content.append("val: images/train\n");
        content.append("test:\n");
        content.append("names:\n");
        for (Map.Entry<Integer, String> entry : names.entrySet())
        {
            content.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        Files.writeString(yaml, content.toString(), StandardCharsets.UTF_8);

        DatasetProfile profile = new DatasetProfile();
        profile.setTaskType("OBJECT_DETECTION");
        profile.setFormat("COCO_DETECT");
        profile.setTrainable(true);
        profile.setMessage("Converted COCO bbox annotations to YOLO labels");
        profile.setConfigPath(yaml);
        return new PreparedDataset(profile, dataDir, yaml);
    }

    private Path findCocoJson(Path dataDir) throws Exception
    {
        try (java.util.stream.Stream<Path> stream = Files.walk(dataDir))
        {
            return stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                    .filter(this::looksLikeCocoJson)
                    .findFirst()
                    .orElse(null);
        }
    }

    private boolean looksLikeCocoJson(Path json)
    {
        try
        {
            JSONObject root = JSON.parseObject(Files.readString(json, StandardCharsets.UTF_8));
            return root.getJSONArray("images") != null && root.getJSONArray("categories") != null;
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private Path findImageFile(Path dataDir, String fileName) throws Exception
    {
        Path direct = dataDir.resolve(fileName).normalize();
        if (direct.startsWith(dataDir) && Files.isRegularFile(direct))
        {
            return direct;
        }
        String expected = Path.of(fileName).getFileName().toString();
        try (java.util.stream.Stream<Path> stream = Files.walk(dataDir))
        {
            return stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().equals(expected))
                    .findFirst()
                    .orElse(null);
        }
    }

    private String toYoloLabelRow(int classIndex, JSONArray bbox, Path imagePath)
    {
        try
        {
            BufferedImage image = ImageIO.read(imagePath.toFile());
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0)
            {
                return null;
            }
            double x = bbox.getDoubleValue(0);
            double y = bbox.getDoubleValue(1);
            double w = bbox.getDoubleValue(2);
            double h = bbox.getDoubleValue(3);
            if (w <= 0 || h <= 0)
            {
                return null;
            }
            return String.format(Locale.ROOT, "%d %.6f %.6f %.6f %.6f",
                    classIndex, (x + w / 2.0) / image.getWidth(), (y + h / 2.0) / image.getHeight(),
                    w / image.getWidth(), h / image.getHeight());
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private String stripExtension(String filename)
    {
        int dot = filename.lastIndexOf('.');
        return dot > 0 ? filename.substring(0, dot) : filename;
    }

}
