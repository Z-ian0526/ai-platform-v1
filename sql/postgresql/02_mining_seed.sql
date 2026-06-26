-- Mining platform seed data for PostgreSQL.
-- Run after RuoYi sys_menu table and mining business tables exist.

insert into mining_scenario (scene_code, scene_name, dashboard_route, status, sort, remark, created_by)
values
    ('AI_PROSPECTING', 'AI 找矿', '/mining/scenario/dashboard?sceneCode=AI_PROSPECTING', '0', 1, '固定场景入口：AI 找矿', 'admin'),
    ('MINING_MONITOR', '采矿监测', '/mining/scenario/dashboard?sceneCode=MINING_MONITOR', '0', 2, '固定场景入口：采矿监测', 'admin'),
    ('SHALE_GAS_WARNING', '页岩气预警', '/mining/scenario/dashboard?sceneCode=SHALE_GAS_WARNING', '0', 3, '固定场景入口：页岩气预警', 'admin')
on conflict (scene_code) do update set
    scene_name = excluded.scene_name,
    dashboard_route = excluded.dashboard_route,
    status = excluded.status,
    sort = excluded.sort,
    remark = excluded.remark,
    updated_by = 'admin',
    updated_time = current_timestamp;

insert into mining_dataset_scene(scene_code, scene_name, sort, status, created_by)
values ('GENERAL', '通用场景', 0, '0', 'admin')
on conflict (scene_code) do update set
    scene_name = excluded.scene_name,
    status = excluded.status;

update sys_menu
set menu_name = '高质量数据集管理',
    update_by = 'admin',
    update_time = current_timestamp
where menu_id = 2002 or perms = 'mining:dataset:list';

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2000, 'AI监管平台', 0, 0, 'mining', null, '', '', 1, 0, 'M', '0', '0', '', 'dashboard', 'admin', current_timestamp, '', null, '矿产开采AI监管平台目录'),
    (2001, '首页', 2000, 1, 'home', 'mining/home/index', '', 'MiningHome', 1, 0, 'C', '0', '0', 'mining:home:view', 'dashboard', 'admin', current_timestamp, '', null, '平台首页'),
    (2002, '数据集管理', 2000, 2, 'dataset', 'mining/dataset/index', '', 'MiningDataset', 1, 0, 'C', '0', '0', 'mining:dataset:list', 'table', 'admin', current_timestamp, '', null, '数据集资源库'),
    (2003, '模型管理', 2000, 3, 'model', 'mining/model/index', '', 'MiningModel', 1, 0, 'C', '0', '0', 'mining:model:list', 'component', 'admin', current_timestamp, '', null, '模型资源库'),
    (2004, '模型试验场', 2000, 4, 'model-test', 'mining/model-test/index', '', 'MiningModelTest', 1, 0, 'C', '0', '0', 'mining:modelTest:view', 'swagger', 'admin', current_timestamp, '', null, '模型效果试用与API获取'),
    (2005, '智能体集群', 2000, 5, 'agent', 'mining/agent/index', '', 'MiningAgent', 1, 0, 'C', '0', '0', 'mining:agent:view', 'peoples', 'admin', current_timestamp, '', null, '场景卡片和问答入口'),
    (2101, '数据集新增', 2002, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:dataset:add', '#', 'admin', current_timestamp, '', null, ''),
    (2102, '数据集修改', 2002, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:dataset:edit', '#', 'admin', current_timestamp, '', null, ''),
    (2103, '数据集上传', 2002, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:dataset:upload', '#', 'admin', current_timestamp, '', null, ''),
    (2104, '数据集解析', 2002, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:dataset:parse', '#', 'admin', current_timestamp, '', null, ''),
    (2111, '模型上传', 2003, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:upload', '#', 'admin', current_timestamp, '', null, ''),
    (2112, '模型部署', 2003, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:deploy', '#', 'admin', current_timestamp, '', null, ''),
    (2113, 'API配置', 2003, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:apiConfig', '#', 'admin', current_timestamp, '', null, ''),
    (2121, '实时推理', 2004, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:modelTest:realtime', '#', 'admin', current_timestamp, '', null, ''),
    (2122, '批量推理', 2004, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:modelTest:batch', '#', 'admin', current_timestamp, '', null, ''),
    (2131, '场景查看', 2005, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:scenario:list', '#', 'admin', current_timestamp, '', null, ''),
    (2132, '智能体问答', 2005, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:agent:chat', '#', 'admin', current_timestamp, '', null, '')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    path = excluded.path,
    component = excluded.component,
    query = excluded.query,
    route_name = excluded.route_name,
    is_frame = excluded.is_frame,
    is_cache = excluded.is_cache,
    menu_type = excluded.menu_type,
    visible = excluded.visible,
    status = excluded.status,
    perms = excluded.perms,
    icon = excluded.icon,
    update_by = 'admin',
    update_time = current_timestamp,
    remark = excluded.remark;

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2006, 'Harbor配置', 2000, 6, 'harbor', 'mining/harbor/index', '', 'MiningHarbor', 1, 0, 'C', '0', '0', 'mining:harbor:login', 'lock', 'admin', current_timestamp, '', null, 'Harbor登录配置')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    path = excluded.path,
    component = excluded.component,
    perms = excluded.perms,
    update_by = 'admin',
    update_time = current_timestamp,
    remark = excluded.remark;

select setval(pg_get_serial_sequence('sys_menu', 'menu_id'),
              coalesce((select max(menu_id) from sys_menu), 1),
              (select count(*) > 0 from sys_menu));

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2151, '文件上传', 2002, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:file:upload', '#', 'admin', current_timestamp, '', null, ''),
    (2152, '文件查看', 2002, 6, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:file:query', '#', 'admin', current_timestamp, '', null, ''),
    (2153, '数据集查看', 2002, 7, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:dataset:query', '#', 'admin', current_timestamp, '', null, ''),
    (2154, '模型查看', 2003, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:query', '#', 'admin', current_timestamp, '', null, ''),
    (2155, '模型修改', 2003, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:edit', '#', 'admin', current_timestamp, '', null, ''),
    (2156, '模型解析', 2003, 6, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:parse', '#', 'admin', current_timestamp, '', null, ''),
    (2157, '镜像校验', 2003, 7, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:image:validate', '#', 'admin', current_timestamp, '', null, ''),
    (2158, '模型下线', 2003, 8, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:undeploy', '#', 'admin', current_timestamp, '', null, ''),
    (2159, '模型重部署', 2003, 9, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:redeploy', '#', 'admin', current_timestamp, '', null, '')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    perms = excluded.perms,
    update_by = 'admin',
    update_time = current_timestamp,
    remark = excluded.remark;

with dict_types(dict_name, dict_type, remark) as (
    values
        ('矿业场景编码', 'mining_scene_code', 'Mining scene codes'),
        ('矿业数据类型', 'mining_data_type', 'Mining dataset file/data types'),
        ('矿业上传状态', 'mining_upload_status', 'Mining file upload statuses'),
        ('矿业数据集状态', 'mining_dataset_status', 'Mining dataset statuses'),
        ('矿业模型状态', 'mining_model_status', 'Mining model statuses'),
        ('矿业任务类型', 'mining_task_type', 'Mining async task types'),
        ('矿业任务状态', 'mining_task_status', 'Mining async task statuses'),
        ('矿业镜像状态', 'mining_image_status', 'Mining model image statuses'),
        ('矿业镜像扫描状态', 'mining_image_scan_status', 'Mining image scan statuses'),
        ('矿业部署状态', 'mining_deploy_status', 'Mining deployment statuses'),
        ('矿业健康状态', 'mining_health_status', 'Mining model health statuses'),
        ('矿业API鉴权类型', 'mining_api_auth_type', 'Mining model API auth types'),
        ('矿业风险等级', 'mining_risk_level', 'Mining risk levels')
)
insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
select dict_name, dict_type, '0', 'admin', current_timestamp, remark
from dict_types dt
where not exists (select 1 from sys_dict_type t where t.dict_type = dt.dict_type);

with dict_data(dict_type, dict_label, dict_value, dict_sort, list_class, is_default, remark) as (
    values
        ('mining_scene_code', 'AI 找矿', 'AI_PROSPECTING', 1, 'primary', 'Y', 'AI prospecting scene'),
        ('mining_scene_code', '采矿监测', 'MINING_MONITOR', 2, 'success', 'N', 'Mining monitoring scene'),
        ('mining_scene_code', '页岩气预警', 'SHALE_GAS_WARNING', 3, 'warning', 'N', 'Shale gas warning scene'),
        ('mining_data_type', '图像', 'IMAGE', 1, 'primary', 'N', '图像类数据集：分类、检测、分割、OCR等'),
        ('mining_data_type', '文本', 'TEXT',  2, 'success', 'N', '文本/语料数据集：NER、句法分析、翻译、分类等'),
        ('mining_data_type', '表格', 'TABLE', 3, 'warning', 'N', '结构化/表格数据集：CSV、特征工程、时序数据等'),
        ('mining_data_type', '语音', 'AUDIO', 4, 'info',   'N', '音频/语音数据集：ASR、TTS、说话人识别等'),
        ('mining_data_type', '其他', 'OTHER', 5, 'default','Y', '多模态或其他类型数据集'),
        ('mining_upload_status', '上传中', 'UPLOADING', 1, 'warning', 'N', ''),
        ('mining_upload_status', '已上传', 'UPLOADED', 2, 'success', 'Y', ''),
        ('mining_upload_status', '上传失败', 'FAILED', 3, 'danger', 'N', ''),
        ('mining_dataset_status', '待解析', 'PENDING_PARSE', 1, 'warning', 'N', ''),
        ('mining_dataset_status', '解析中', 'PARSING', 2, 'warning', 'N', ''),
        ('mining_dataset_status', '可用', 'AVAILABLE', 3, 'success', 'Y', ''),
        ('mining_dataset_status', '解析失败', 'PARSE_FAILED', 4, 'danger', 'N', ''),
        ('mining_dataset_status', '维护中', 'MAINTENANCE', 5, 'warning', 'N', ''),
        ('mining_dataset_status', '停用', 'DISABLED', 6, 'info', 'N', ''),
        ('mining_dataset_status', '异常', 'ABNORMAL', 7, 'danger', 'N', ''),
        ('mining_model_status', '已上传', 'UPLOADED', 1, 'info', 'N', ''),
        ('mining_model_status', '待解析', 'PENDING_PARSE', 2, 'warning', 'N', ''),
        ('mining_model_status', '解析中', 'PARSING', 3, 'warning', 'N', ''),
        ('mining_model_status', '解析失败', 'PARSE_FAILED', 4, 'danger', 'N', ''),
        ('mining_model_status', '待镜像校验', 'PENDING_IMAGE_VALIDATE', 5, 'warning', 'N', ''),
        ('mining_model_status', '镜像校验中', 'IMAGE_VALIDATING', 6, 'warning', 'N', ''),
        ('mining_model_status', '待部署', 'PENDING_DEPLOY', 7, 'warning', 'N', ''),
        ('mining_model_status', '部署中', 'DEPLOYING', 8, 'warning', 'N', ''),
        ('mining_model_status', '部署失败', 'DEPLOY_FAILED', 9, 'danger', 'N', ''),
        ('mining_model_status', '健康检查失败', 'HEALTH_CHECK_FAILED', 10, 'danger', 'N', ''),
        ('mining_model_status', '可测试', 'TESTABLE', 11, 'primary', 'N', ''),
        ('mining_model_status', '可用', 'AVAILABLE', 12, 'success', 'Y', ''),
        ('mining_model_status', '异常', 'ABNORMAL', 13, 'danger', 'N', ''),
        ('mining_model_status', '停用', 'DISABLED', 14, 'info', 'N', ''),
        ('mining_task_type', '数据集解析', 'DATASET_PARSE', 1, 'primary', 'N', ''),
        ('mining_task_type', '模型包解析', 'MODEL_PACKAGE_PARSE', 2, 'primary', 'N', ''),
        ('mining_task_type', '镜像校验', 'IMAGE_VALIDATE', 3, 'warning', 'N', ''),
        ('mining_task_type', '模型部署', 'MODEL_DEPLOY', 4, 'warning', 'N', ''),
        ('mining_task_type', '模型下线', 'MODEL_UNDEPLOY', 5, 'info', 'N', ''),
        ('mining_task_type', '模型重部署', 'MODEL_REDEPLOY', 6, 'warning', 'N', ''),
        ('mining_task_type', '模型健康检查', 'MODEL_HEALTH_CHECK', 7, 'primary', 'N', ''),
        ('mining_task_type', '实时推理', 'MODEL_REALTIME_INFER', 8, 'primary', 'N', ''),
        ('mining_task_type', '批量推理', 'MODEL_BATCH_INFER', 9, 'primary', 'N', ''),
        ('mining_task_type', '预览生成', 'PREVIEW_GENERATE', 10, 'primary', 'N', ''),
        ('mining_task_status', '待处理', 'PENDING', 1, 'info', 'Y', ''),
        ('mining_task_status', '已入队', 'QUEUED', 2, 'primary', 'N', ''),
        ('mining_task_status', '执行中', 'RUNNING', 3, 'warning', 'N', ''),
        ('mining_task_status', '成功', 'SUCCESS', 4, 'success', 'N', ''),
        ('mining_task_status', '失败', 'FAILED', 5, 'danger', 'N', ''),
        ('mining_task_status', '重试中', 'RETRYING', 6, 'warning', 'N', ''),
        ('mining_task_status', '已取消', 'CANCELED', 7, 'info', 'N', ''),
        ('mining_task_status', '超时', 'TIMEOUT', 8, 'danger', 'N', ''),
        ('mining_image_status', '待校验', 'PENDING', 1, 'info', 'Y', ''),
        ('mining_image_status', '校验中', 'VALIDATING', 2, 'warning', 'N', ''),
        ('mining_image_status', '已校验', 'VALIDATED', 3, 'success', 'N', ''),
        ('mining_image_status', '无效', 'INVALID', 4, 'danger', 'N', ''),
        ('mining_image_status', '停用', 'DISABLED', 5, 'info', 'N', ''),
        ('mining_image_scan_status', '未扫描', 'NOT_SCANNED', 1, 'info', 'Y', ''),
        ('mining_image_scan_status', '扫描中', 'SCANNING', 2, 'warning', 'N', ''),
        ('mining_image_scan_status', '通过', 'PASS', 3, 'success', 'N', ''),
        ('mining_image_scan_status', '告警', 'WARN', 4, 'warning', 'N', ''),
        ('mining_image_scan_status', '失败', 'FAILED', 5, 'danger', 'N', ''),
        ('mining_image_scan_status', '阻断', 'BLOCKED', 6, 'danger', 'N', ''),
        ('mining_deploy_status', '待部署', 'PENDING', 1, 'info', 'Y', ''),
        ('mining_deploy_status', '部署中', 'DEPLOYING', 2, 'warning', 'N', ''),
        ('mining_deploy_status', '运行中', 'RUNNING', 3, 'success', 'N', ''),
        ('mining_deploy_status', '失败', 'FAILED', 4, 'danger', 'N', ''),
        ('mining_deploy_status', '停止中', 'STOPPING', 5, 'warning', 'N', ''),
        ('mining_deploy_status', '已停止', 'STOPPED', 6, 'info', 'N', ''),
        ('mining_deploy_status', '重部署中', 'REDEPLOYING', 7, 'warning', 'N', ''),
        ('mining_health_status', '未知', 'UNKNOWN', 1, 'info', 'Y', ''),
        ('mining_health_status', '健康', 'HEALTHY', 2, 'success', 'N', ''),
        ('mining_health_status', '不健康', 'UNHEALTHY', 3, 'danger', 'N', ''),
        ('mining_health_status', '超时', 'TIMEOUT', 4, 'danger', 'N', ''),
        ('mining_api_auth_type', '无鉴权', 'NONE', 1, 'info', 'Y', ''),
        ('mining_api_auth_type', 'Bearer Token', 'BEARER_TOKEN', 2, 'primary', 'N', ''),
        ('mining_api_auth_type', 'API Key', 'API_KEY', 3, 'primary', 'N', ''),
        ('mining_risk_level', '低', 'LOW', 1, 'success', 'Y', ''),
        ('mining_risk_level', '中', 'MEDIUM', 2, 'warning', 'N', ''),
        ('mining_risk_level', '高', 'HIGH', 3, 'danger', 'N', ''),
        ('mining_risk_level', '严重', 'CRITICAL', 4, 'danger', 'N', '')
)
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select dict_sort, dict_label, dict_value, dict_type, '', list_class, is_default, '0', 'admin', current_timestamp, remark
from dict_data dd
where not exists (
    select 1 from sys_dict_data d
    where d.dict_type = dd.dict_type and d.dict_value = dd.dict_value
);

select setval(pg_get_serial_sequence('sys_menu', 'menu_id'),
              coalesce((select max(menu_id) from sys_menu), 1),
              (select count(*) > 0 from sys_menu));
