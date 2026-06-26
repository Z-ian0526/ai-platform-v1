package com.ruoyi.mining.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.mining.domain.MiningMapFeature;
import com.ruoyi.mining.domain.vo.MapFeatureVo;
import com.ruoyi.mining.domain.vo.MapFeaturesVo;
import com.ruoyi.mining.service.IMiningMapFeatureService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 一张图 Controller。
 * 覆盖 /mining/map/features、/mining/map/feature/{id}
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/mining/map")
public class MiningMapController extends BaseController
{
    @Autowired
    private IMiningMapFeatureService miningMapFeatureService;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * 查询地图图层图元。
     *
     * @param scenes 可选场景筛选（逗号分隔）
     * @param bounds 可选视野范围
     */
    @PreAuthorize("@ss.hasPermi('mining:map:view')")
    @GetMapping("/features")
    public AjaxResult features(
            @RequestParam(required = false) String scenes,
            @RequestParam(required = false) String bounds)
    {
        MiningMapFeature query = new MiningMapFeature();
        if (scenes != null && !scenes.isEmpty()) {
            // 简单处理：取第一个场景作为筛选条件
            query.setSceneCode(scenes.split(",")[0].trim());
        }

        List<MiningMapFeature> list = miningMapFeatureService.selectMiningMapFeatureList(query);

        // 数据库暂无数据时返回 mock 兜底
        if (list == null || list.isEmpty()) {
            return success(mockFeatures());
        }

        List<MapFeatureVo> features = new ArrayList<>();
        for (MiningMapFeature f : list) {
            MapFeatureVo vo = new MapFeatureVo();
            vo.setId(String.valueOf(f.getId()));
            vo.setLayerType(f.getLayerType());

            // 解析 geometry JSON → Object
            try {
                if (f.getGeometryJson() != null) {
                    Object geom = MAPPER.readValue(f.getGeometryJson(), Object.class);
                    vo.setGeometry(geom);
                }
            } catch (Exception ignored) {}

            // 解析 properties JSON → Map
            try {
                if (f.getPropertiesJson() != null) {
                    Map<String, Object> props = MAPPER.readValue(
                        f.getPropertiesJson(), new TypeReference<Map<String, Object>>() {});
                    vo.setProperties(props);
                }
            } catch (Exception ignored) {}

            features.add(vo);
        }

        MapFeaturesVo result = new MapFeaturesVo();
        result.setFeatures(features);
        result.setTotal((long) features.size());
        return success(result);
    }

    /**
     * 查询单个图元详情。
     */
    @PreAuthorize("@ss.hasPermi('mining:map:view')")
    @GetMapping("/feature/{id}")
    public AjaxResult featureDetail(@PathVariable Long id)
    {
        MiningMapFeature f = miningMapFeatureService.selectMiningMapFeatureById(id);
        if (f == null) {
            return error("图元不存在");
        }

        MapFeatureVo vo = new MapFeatureVo();
        vo.setId(String.valueOf(f.getId()));
        vo.setLayerType(f.getLayerType());
        try {
            if (f.getGeometryJson() != null) {
                vo.setGeometry(MAPPER.readValue(f.getGeometryJson(), Object.class));
            }
            if (f.getPropertiesJson() != null) {
                vo.setProperties(MAPPER.readValue(
                    f.getPropertiesJson(), new TypeReference<Map<String, Object>>() {}));
            }
        } catch (Exception ignored) {}

        return success(vo);
    }

    /**
     * 构造 mock 图元数据，与前端 mockMapFeatures 数据结构一致。
     */
    private MapFeaturesVo mockFeatures()
    {
        List<MapFeatureVo> features = new ArrayList<>();

        // ── 找矿靶区 (PROSPECTING) ──
        features.add(makePointFeature("f001", "PROSPECTING",
            new double[]{106.55, 29.56},
            mapOf("name", "渝北找矿靶区A3", "mineralType", "铜矿", "probability", 0.87, "reserves", "120万吨", "area", "3.2km²")));

        features.add(makePointFeature("f002", "PROSPECTING",
            new double[]{106.62, 29.48},
            mapOf("name", "巴南找矿靶区B1", "mineralType", "锂矿", "probability", 0.72, "reserves", "85万吨", "area", "2.1km²")));

        features.add(makePointFeature("f003", "PROSPECTING",
            new double[]{106.38, 29.71},
            mapOf("name", "合川找矿靶区C2", "mineralType", "铁矿", "probability", 0.65, "reserves", "200万吨", "area", "4.5km²")));

        features.add(makePointFeature("f010", "PROSPECTING",
            new double[]{106.45, 29.62},
            mapOf("name", "长寿找矿靶区D5", "mineralType", "锰矿", "probability", 0.58, "reserves", "60万吨", "area", "1.8km²")));

        // ── 采矿权 (MINING_RIGHT) ──
        features.add(makePolygonFeature("f004", "MINING_RIGHT",
            new double[][][]{{{106.48, 29.52}, {106.52, 29.52}, {106.52, 29.57}, {106.48, 29.57}, {106.48, 29.52}}},
            mapOf("name", "南川采矿权K-12", "mineralType", "铝土矿", "area", "5.8km²", "status", "active", "company", "重庆矿业集团")));

        features.add(makePolygonFeature("f009", "MINING_RIGHT",
            new double[][][]{{{106.35, 29.68}, {106.39, 29.68}, {106.39, 29.73}, {106.35, 29.73}, {106.35, 29.68}}},
            mapOf("name", "合川采矿权H-03", "mineralType", "煤炭", "area", "7.2km²", "status", "suspended", "company", "重庆能源集团")));

        // ── 变化图斑 (MINING_PATCH) ──
        features.add(makePolygonFeature("f005", "MINING_PATCH",
            new double[][][]{{{106.55, 29.55}, {106.57, 29.55}, {106.57, 29.58}, {106.55, 29.58}, {106.55, 29.55}}},
            mapOf("name", "渝北变化图斑P-07", "changeType", "植被减少", "area", "0.8km²", "detectedAt", "2026-06-20", "confidence", 0.93)));

        features.add(makePolygonFeature("f006", "MINING_PATCH",
            new double[][][]{{{106.60, 29.49}, {106.62, 29.49}, {106.62, 29.51}, {106.60, 29.51}, {106.60, 29.49}}},
            mapOf("name", "巴南变化图斑P-12", "changeType", "建筑扩展", "area", "1.2km²", "detectedAt", "2026-06-18", "confidence", 0.88)));

        // ── 微震事件 (SEISMIC_EVENT) ──
        features.add(makePointFeature("f007", "SEISMIC_EVENT",
            new double[]{106.70, 29.42},
            mapOf("name", "微震事件#2026-089", "magnitude", 1.2, "depth", "3.5km", "time", "2026-06-25 14:30:00", "station", "3号站点")));

        features.add(makePointFeature("f008", "SEISMIC_EVENT",
            new double[]{106.68, 29.40},
            mapOf("name", "微震事件#2026-088", "magnitude", 0.8, "depth", "2.8km", "time", "2026-06-25 10:15:00", "station", "5号站点")));

        MapFeaturesVo result = new MapFeaturesVo();
        result.setFeatures(features);
        result.setTotal((long) features.size());
        return result;
    }

    // ── helper methods ──

    private MapFeatureVo makePointFeature(String id, String layerType, double[] coords, Map<String, Object> props)
    {
        MapFeatureVo vo = new MapFeatureVo();
        vo.setId(id);
        vo.setLayerType(layerType);
        Map<String, Object> geom = new HashMap<>();
        geom.put("type", "Point");
        geom.put("coordinates", coords);
        vo.setGeometry(geom);
        vo.setProperties(props);
        return vo;
    }

    private MapFeatureVo makePolygonFeature(String id, String layerType, double[][][] coords, Map<String, Object> props)
    {
        MapFeatureVo vo = new MapFeatureVo();
        vo.setId(id);
        vo.setLayerType(layerType);
        Map<String, Object> geom = new HashMap<>();
        geom.put("type", "Polygon");
        geom.put("coordinates", coords);
        vo.setGeometry(geom);
        vo.setProperties(props);
        return vo;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> mapOf(Object... keyVals)
    {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            m.put((String) keyVals[i], keyVals[i + 1]);
        }
        return m;
    }
}
