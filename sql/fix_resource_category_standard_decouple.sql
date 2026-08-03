-- 解耦资源分类标准：专业/场景/类别只维护 resource_category_standard
-- 执行前建议先备份数据库。

begin;
-- dataset_scene_id now stores resource_category_standard.id for SPECIALTY.
-- Drop legacy foreign keys that pointed to mining_dataset_scene.
alter table mining_dataset
    drop constraint if exists fk_mining_dataset_custom_scene;

alter table mining_model
    drop constraint if exists fk_mining_model_dataset_scene;
-- 清理当前标准表中不属于本次确认范围的标准项。
delete from resource_category_standard
where category_type in ('SPECIALTY', 'SCENE', 'CATEGORY')
  and not (
    (category_type = 'SPECIALTY' and category_code in ('GEOLOGY', 'MINERAL'))
    or (category_type = 'SCENE' and category_code in ('object_detection', 'image_segmentation', 'regression', 'text_classification', 'image_classification'))
    or (category_type = 'CATEGORY' and category_code in ('IMAGE', 'OTHER', 'TABLE', 'TEXT', 'AUDIO'))
  );

insert into resource_category_standard(category_type, category_name, category_code, created_by, created_time)
select category_type, category_name, category_code, 'admin', current_timestamp
from (values
    ('SPECIALTY', '地质', 'GEOLOGY'),
    ('SPECIALTY', '矿产', 'MINERAL'),
    ('SCENE', '目标检测', 'object_detection'),
    ('SCENE', '语义分割', 'image_segmentation'),
    ('SCENE', '回归预测', 'regression'),
    ('SCENE', '文本分类', 'text_classification'),
    ('SCENE', '图像分类', 'image_classification'),
    ('CATEGORY', '图像', 'IMAGE'),
    ('CATEGORY', '其他', 'OTHER'),
    ('CATEGORY', '表格', 'TABLE'),
    ('CATEGORY', '文本', 'TEXT'),
    ('CATEGORY', '语音', 'AUDIO')
) as v(category_type, category_name, category_code)
where not exists (
    select 1 from resource_category_standard s
    where s.category_type = v.category_type and s.category_code = v.category_code
);

update resource_category_standard
set category_name = v.category_name,
    updated_by = 'admin',
    updated_time = current_timestamp
from (values
    ('SPECIALTY', 'GEOLOGY', '地质'),
    ('SPECIALTY', 'MINERAL', '矿产'),
    ('SCENE', 'object_detection', '目标检测'),
    ('SCENE', 'image_segmentation', '语义分割'),
    ('SCENE', 'regression', '回归预测'),
    ('SCENE', 'text_classification', '文本分类'),
    ('SCENE', 'image_classification', '图像分类'),
    ('CATEGORY', 'IMAGE', '图像'),
    ('CATEGORY', 'OTHER', '其他'),
    ('CATEGORY', 'TABLE', '表格'),
    ('CATEGORY', 'TEXT', '文本'),
    ('CATEGORY', 'AUDIO', '语音')
) as v(category_type, category_code, category_name)
where resource_category_standard.category_type = v.category_type
  and resource_category_standard.category_code = v.category_code
  and resource_category_standard.category_name <> v.category_name;

commit;