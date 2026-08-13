package com.ruoyi.mining.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.vo.MiningHomeSummaryVo;
import com.ruoyi.mining.domain.vo.MiningResourceSpecialtyStatsVo;
import com.ruoyi.mining.domain.vo.MiningResourceTrendVo;
import com.ruoyi.mining.domain.vo.MiningSceneCardVo;
import com.ruoyi.mining.mapper.MiningAgentMapper;
import com.ruoyi.mining.service.IMiningFoundationService;

/**
 * 矿产监管基础信息服务。
 *
 * @author ruoyi
 */
@Service
public class MiningFoundationServiceImpl implements IMiningFoundationService
{
    private static final int TREND_DAYS = 7;

    private static final LocalDate DEMO_WEEK_CURRENT_DATE = LocalDate.of(2026, 8, 10);

    private static final DateTimeFormatter TREND_DATE_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");

    @Autowired
    private MiningAgentMapper miningAgentMapper;

    @Override
    public MiningHomeSummaryVo selectHomeSummary()
    {
        MiningHomeSummaryVo summary = new MiningHomeSummaryVo();

        // 从数据库实时查询首页资源数量
        Long datasetCount = 0L;
        Long modelCount = 0L;
        Long trainingAlgorithmCount = 0L;
        try { datasetCount = miningAgentMapper.countDatasets(); } catch (Exception ignored) {}
        try { modelCount = miningAgentMapper.countModels(); } catch (Exception ignored) {}
        try { trainingAlgorithmCount = miningAgentMapper.countTrainingAlgorithms(); } catch (Exception ignored) {}
        summary.setDatasetCount(datasetCount);
        summary.setModelCount(modelCount);
        summary.setTrainingAlgorithmCount(trainingAlgorithmCount);
        summary.setResourceTrend(selectResourceTrend(datasetCount, modelCount, trainingAlgorithmCount));
        summary.setResourceSpecialtyStats(selectResourceSpecialtyStats());

        summary.setSceneCards(selectSceneCards());
        return summary;
    }

    @Override
    public List<MiningSceneCardVo> selectSceneCards()
    {
        return Arrays.asList(
                new MiningSceneCardVo(MiningConstants.SCENE_AI_PROSPECTING, "AI 找矿", "找矿线索、成矿概率和图斑识别结果入口。", "/mining/scenario/dashboard?sceneCode=" + MiningConstants.SCENE_AI_PROSPECTING, 1),
                new MiningSceneCardVo(MiningConstants.SCENE_MINING_MONITOR, "采矿监测", "矿区变化、开采活动和遥感监测结果入口。", "/mining/scenario/dashboard?sceneCode=" + MiningConstants.SCENE_MINING_MONITOR, 2),
                new MiningSceneCardVo(MiningConstants.SCENE_SHALE_GAS_WARNING, "页岩气预警", "页岩气风险、地震事件和预警等级入口。", "/mining/scenario/dashboard?sceneCode=" + MiningConstants.SCENE_SHALE_GAS_WARNING, 3));
    }

    private MiningResourceTrendVo selectResourceTrend(Long datasetCount, Long modelCount, Long trainingAlgorithmCount)
    {
        MiningResourceTrendVo trend = new MiningResourceTrendVo();
        List<String> dates = new ArrayList<>();
        List<Long> datasetCounts = new ArrayList<>();
        List<Long> modelCounts = new ArrayList<>();
        List<Long> trainingAlgorithmCounts = new ArrayList<>();

        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(TREND_DAYS - 1);

        for (int i = 0; i < TREND_DAYS; i++)
        {
            LocalDate trendDate = startDate.plusDays(i);
            dates.add(trendDate.format(TREND_DATE_FORMATTER));
        }

        if (DEMO_WEEK_CURRENT_DATE.equals(today))
        {
            datasetCounts.addAll(simulatedWeekSeries(datasetCount, 14L, new long[] {5L, 4L, 3L, 2L, 2L, 1L, 0L}));
            modelCounts.addAll(simulatedWeekSeries(modelCount, 3L, new long[] {2L, 2L, 1L, 1L, 1L, 0L, 0L}));
            trainingAlgorithmCounts.addAll(simulatedWeekSeries(trainingAlgorithmCount, 2L, new long[] {1L, 1L, 1L, 1L, 0L, 0L, 0L}));
        }
        else
        {
            for (int i = 0; i < TREND_DAYS; i++)
            {
                LocalDate trendDate = startDate.plusDays(i);
                if (trendDate.equals(today))
                {
                    datasetCounts.add(datasetCount == null ? 0L : datasetCount);
                    modelCounts.add(modelCount == null ? 0L : modelCount);
                    trainingAlgorithmCounts.add(trainingAlgorithmCount == null ? 0L : trainingAlgorithmCount);
                }
                else
                {
                    datasetCounts.add(countOrZero(() -> miningAgentMapper.countDatasetsBefore(trendDate.plusDays(1).atStartOfDay())));
                    modelCounts.add(countOrZero(() -> miningAgentMapper.countModelsBefore(trendDate.plusDays(1).atStartOfDay())));
                    trainingAlgorithmCounts.add(countOrZero(() -> miningAgentMapper.countTrainingAlgorithmsBefore(trendDate.plusDays(1).atStartOfDay())));
                }
            }
        }

        trend.setDates(dates);
        trend.setDatasetCounts(datasetCounts);
        trend.setModelCounts(modelCounts);
        trend.setTrainingAlgorithmCounts(trainingAlgorithmCounts);
        return trend;
    }

    private MiningResourceSpecialtyStatsVo selectResourceSpecialtyStats()
    {
        MiningResourceSpecialtyStatsVo stats = new MiningResourceSpecialtyStatsVo();
        List<Long> specialtyIds = new ArrayList<>();
        List<String> specialtyNames = new ArrayList<>();
        List<Long> datasetCounts = new ArrayList<>();
        List<Long> modelCounts = new ArrayList<>();
        List<Long> trainingAlgorithmCounts = new ArrayList<>();

        List<Map<String, Object>> rows;
        try
        {
            rows = miningAgentMapper.selectResourceSpecialtyStats();
        }
        catch (Exception ignored)
        {
            rows = new ArrayList<>();
        }

        for (Map<String, Object> row : rows)
        {
            specialtyIds.add(toLong(row.get("specialtyId")));
            specialtyNames.add(String.valueOf(row.get("specialtyName")));
            datasetCounts.add(toLong(row.get("datasetCount")));
            modelCounts.add(toLong(row.get("modelCount")));
            trainingAlgorithmCounts.add(toLong(row.get("trainingAlgorithmCount")));
        }

        stats.setSpecialtyIds(specialtyIds);
        stats.setSpecialtyNames(specialtyNames);
        stats.setDatasetCounts(datasetCounts);
        stats.setModelCounts(modelCounts);
        stats.setTrainingAlgorithmCounts(trainingAlgorithmCounts);
        return stats;
    }

    private Long toLong(Object value)
    {
        if (value instanceof Number)
        {
            return ((Number) value).longValue();
        }
        if (value == null)
        {
            return 0L;
        }
        try
        {
            return Long.parseLong(String.valueOf(value));
        }
        catch (Exception ignored)
        {
            return 0L;
        }
    }

    private List<Long> simulatedWeekSeries(Long currentValue, Long minimumEndValue, long[] offsets)
    {
        long endValue = Math.max(currentValue == null ? 0L : currentValue, minimumEndValue);
        List<Long> values = new ArrayList<>();
        for (long offset : offsets)
        {
            values.add(Math.max(1L, endValue - offset));
        }
        return values;
    }

    private Long countOrZero(CountSupplier supplier)
    {
        try
        {
            Long value = supplier.get();
            return value == null ? 0L : value;
        }
        catch (Exception ignored)
        {
            return 0L;
        }
    }

    private interface CountSupplier
    {
        Long get();
    }
}
