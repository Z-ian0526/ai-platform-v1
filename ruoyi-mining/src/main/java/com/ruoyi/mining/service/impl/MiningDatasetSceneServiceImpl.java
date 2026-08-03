package com.ruoyi.mining.service.impl;

import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.MiningDatasetScene;
import com.ruoyi.mining.mapper.MiningDatasetSceneMapper;
import com.ruoyi.mining.service.IMiningDatasetSceneService;

@Service
public class MiningDatasetSceneServiceImpl implements IMiningDatasetSceneService
{
    @Autowired
    private MiningDatasetSceneMapper sceneMapper;

    @Override
    public List<MiningDatasetScene> listScenes()
    {
        MiningDatasetScene query = new MiningDatasetScene();
        query.setStatus("0");
        return sceneMapper.selectMiningDatasetSceneList(query);
    }

    @Override
    public MiningDatasetScene createScene(MiningDatasetScene scene, String createBy)
    {
        String name = scene.getSceneName() == null ? "" : scene.getSceneName().trim();
        if (name.isEmpty())
        {
            throw new ServiceException("场景名称不能为空");
        }
        scene.setSceneName(name);
        if (scene.getSceneCode() == null || scene.getSceneCode().trim().isEmpty())
        {
            scene.setSceneCode("CUSTOM_" + Long.toString(System.currentTimeMillis(), 36).toUpperCase(Locale.ROOT));
        }
        else
        {
            scene.setSceneCode(scene.getSceneCode().trim());
        }
        scene.setSort(scene.getSort() == null ? 100 : scene.getSort());
        scene.setStatus("0");
        scene.setCreateBy(createBy);
        sceneMapper.insertMiningDatasetScene(scene);
        return scene;
    }

    @Override
    public int disableScene(Long id, String updateBy)
    {
        MiningDatasetScene scene = sceneMapper.selectMiningDatasetSceneById(id);
        if (scene == null)
        {
            throw new ServiceException("数据集场景不存在");
        }
        if ("GENERAL".equals(scene.getSceneCode()))
        {
            throw new ServiceException("通用场景不能删除");
        }
        if (sceneMapper.countDatasetsBySceneId(id) > 0)
        {
            throw new ServiceException("场景已被数据集使用，不能删除");
        }
        MiningDatasetScene update = new MiningDatasetScene();
        update.setId(id);
        update.setStatus("1");
        update.setUpdateBy(updateBy);
        return sceneMapper.updateMiningDatasetScene(update);
    }
}

