-- 04_mining_agent_patch.sql
-- 智能体集群页面后端支撑表 + 菜单权限补丁。
-- 安全可重复执行。

-- ============================================================
-- 1. 地图图元表
-- ============================================================
create table if not exists mining_map_feature (
    id bigserial primary key,
    layer_type varchar(64) not null,
    geometry_json jsonb,
    properties_json jsonb,
    scene_code varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_time timestamp without time zone
);

create index if not exists idx_mining_map_feature_layer on mining_map_feature (layer_type);
create index if not exists idx_mining_map_feature_scene on mining_map_feature (scene_code);

-- ============================================================
-- 2. 预警表
-- ============================================================
create table if not exists mining_alert (
    id bigserial primary key,
    scene_code varchar(64),
    level varchar(16) not null,
    title varchar(255) not null,
    description varchar(2000),
    location_json text,
    feature_id varchar(64),
    created_time timestamp without time zone default current_timestamp
);

create index if not exists idx_mining_alert_level on mining_alert (level, created_time);
create index if not exists idx_mining_alert_scene on mining_alert (scene_code);

-- ============================================================
-- 3. 地图图元种子数据
-- ============================================================
insert into mining_map_feature(layer_type, geometry_json, properties_json, scene_code)
select
    t.layer_type,
    t.geometry_json::jsonb,
    t.properties_json::jsonb,
    t.scene_code
from (
    values
    -- 找矿靶区
    ('PROSPECTING', '{"type":"Point","coordinates":[106.55,29.56]}'::text,
     '{"name":"渝北找矿靶区A3","mineralType":"铜矿","probability":0.87,"reserves":"120万吨","area":"3.2km²"}'::text,
     'AI_PROSPECTING'),
    ('PROSPECTING', '{"type":"Point","coordinates":[106.62,29.48]}',
     '{"name":"巴南找矿靶区B1","mineralType":"锂矿","probability":0.72,"reserves":"85万吨","area":"2.1km²"}',
     'AI_PROSPECTING'),
    ('PROSPECTING', '{"type":"Point","coordinates":[106.38,29.71]}',
     '{"name":"合川找矿靶区C2","mineralType":"铁矿","probability":0.65,"reserves":"200万吨","area":"4.5km²"}',
     'AI_PROSPECTING'),
    ('PROSPECTING', '{"type":"Point","coordinates":[106.45,29.62]}',
     '{"name":"长寿找矿靶区D5","mineralType":"锰矿","probability":0.58,"reserves":"60万吨","area":"1.8km²"}',
     'AI_PROSPECTING'),
    -- 采矿权
    ('MINING_RIGHT', '{"type":"Polygon","coordinates":[[[106.48,29.52],[106.52,29.52],[106.52,29.57],[106.48,29.57],[106.48,29.52]]]}',
     '{"name":"南川采矿权K-12","mineralType":"铝土矿","area":"5.8km²","status":"active","company":"重庆矿业集团"}',
     'MINING_MONITOR'),
    ('MINING_RIGHT', '{"type":"Polygon","coordinates":[[[106.35,29.68],[106.39,29.68],[106.39,29.73],[106.35,29.73],[106.35,29.68]]]}',
     '{"name":"合川采矿权H-03","mineralType":"煤炭","area":"7.2km²","status":"suspended","company":"重庆能源集团"}',
     'MINING_MONITOR'),
    -- 变化图斑
    ('MINING_PATCH', '{"type":"Polygon","coordinates":[[[106.55,29.55],[106.57,29.55],[106.57,29.58],[106.55,29.58],[106.55,29.55]]]}',
     '{"name":"渝北变化图斑P-07","changeType":"植被减少","area":"0.8km²","detectedAt":"2026-06-20","confidence":0.93}',
     'MINING_MONITOR'),
    ('MINING_PATCH', '{"type":"Polygon","coordinates":[[[106.60,29.49],[106.62,29.49],[106.62,29.51],[106.60,29.51],[106.60,29.49]]]}',
     '{"name":"巴南变化图斑P-12","changeType":"建筑扩展","area":"1.2km²","detectedAt":"2026-06-18","confidence":0.88}',
     'MINING_MONITOR'),
    -- 微震事件
    ('SEISMIC_EVENT', '{"type":"Point","coordinates":[106.70,29.42]}',
     '{"name":"微震事件#2026-089","magnitude":1.2,"depth":"3.5km","time":"2026-06-25 14:30:00","station":"3号站点"}',
     'SHALE_GAS_WARNING'),
    ('SEISMIC_EVENT', '{"type":"Point","coordinates":[106.68,29.40]}',
     '{"name":"微震事件#2026-088","magnitude":0.8,"depth":"2.8km","time":"2026-06-25 10:15:00","station":"5号站点"}',
     'SHALE_GAS_WARNING')
) as t(layer_type, geometry_json, properties_json, scene_code)
where not exists (select 1 from mining_map_feature where layer_type = t.layer_type);

-- ============================================================
-- 4. 预警种子数据
-- ============================================================
insert into mining_alert(scene_code, level, title, description, location_json, feature_id)
select
    t.scene_code, t.level, t.title, t.description, t.location_json, t.feature_id
from (
    values
    ('MINING_MONITOR', 'RED',
     '南部异常图斑面积超阈值',
     '监测到矿区南部新增异常变化图斑，面积超过月均阈值的2.3倍，疑似违规开采活动。',
     '{"lng":106.55,"lat":29.55}', 'f005'),
    ('SHALE_GAS_WARNING', 'ORANGE',
     '3号站点微震频次上升',
     '近7日内3号站点微震事件频次较上周增加40%，需关注页岩气井场周边地质稳定性。',
     '{"lng":106.70,"lat":29.42}', 'f007'),
    ('AI_PROSPECTING', 'YELLOW',
     '渝东北区域扫描结果待复核',
     '新增2处高概率成矿带，位于复杂地形区，建议开展野外验证。',
     '{"lng":106.62,"lat":29.48}', 'f002'),
    ('MINING_MONITOR', 'YELLOW',
     '合川采矿权H-03到期提醒',
     '采矿权H-03将于30日后到期，当前状态为暂停，需确认是否续期。',
     '{"lng":106.37,"lat":29.70}', 'f009')
) as t(scene_code, level, title, description, location_json, feature_id)
where not exists (select 1 from mining_alert where title = t.title);

-- ============================================================
-- 5. 菜单权限补充：一张图查看
-- ============================================================
insert into sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
                     is_frame, is_cache, menu_type, visible, status, perms, icon,
                     create_by, create_time, update_by, update_time, remark)
select nextval(pg_get_serial_sequence('sys_menu', 'menu_id')),
       '一张图查看', 2005, 3, '#', '', '', '', 1, 0, 'F', '0', '0',
       'mining:map:view', '#', 'admin', current_timestamp, '', null, ''
where not exists (select 1 from sys_menu where perms = 'mining:map:view');

select setval(pg_get_serial_sequence('sys_menu', 'menu_id'),
              coalesce((select max(menu_id) from sys_menu), 1),
              (select count(*) > 0 from sys_menu));
