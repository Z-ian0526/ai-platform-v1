-- ============================================================
-- 模型构建任务 & 调用日志表 + 状态字典 + 菜单权限
-- 阶段1：数据库补齐（可重复执行）
-- ============================================================

-- 1. 模型构建任务表
create table if not exists mining_model_build_task (
    id bigserial primary key,
    task_no varchar(64) not null unique,
    model_id bigint not null,
    version_id bigint not null,
    image_id bigint not null,
    status varchar(32) not null default 'PENDING',
    build_log text,
    fail_reason varchar(1000),
    started_time timestamp without time zone,
    finished_time timestamp without time zone,
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_time timestamp without time zone,
    constraint fk_mining_model_bt_model foreign key (model_id) references mining_model (id),
    constraint fk_mining_model_bt_version foreign key (version_id) references mining_model_version (id),
    constraint fk_mining_model_bt_image foreign key (image_id) references mining_model_image (id)
);

create index if not exists idx_mining_model_bt_model on mining_model_build_task (model_id);
create index if not exists idx_mining_model_bt_status on mining_model_build_task (status);

-- 2. 模型调用日志表
create table if not exists mining_model_call_log (
    id bigserial primary key,
    model_id bigint not null,
    version_id bigint,
    deploy_id bigint,
    caller varchar(64),
    input_json jsonb,
    output_json jsonb,
    status varchar(32) not null default 'SUCCESS',
    duration_ms bigint,
    error_message varchar(1000),
    created_time timestamp without time zone default current_timestamp,
    constraint fk_mining_model_cl_model foreign key (model_id) references mining_model (id),
    constraint fk_mining_model_cl_version foreign key (version_id) references mining_model_version (id),
    constraint fk_mining_model_cl_deploy foreign key (deploy_id) references mining_model_deploy (id)
);

create index if not exists idx_mining_model_cl_model on mining_model_call_log (model_id);
create index if not exists idx_mining_model_cl_time on mining_model_call_log (created_time desc);

-- 3. 新增模型状态字典值（UPLOADED 已存在，补充 BUILDING / BUILD_FAILED / IMAGE_READY / RUNNING）
insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
select '矿业模型状态', 'mining_model_status', '0', 'admin', current_timestamp, 'Mining model statuses'
where not exists (select 1 from sys_dict_type where dict_type = 'mining_model_status');

with new_statuses(dict_sort, dict_label, dict_value, list_class, is_default, remark) as (
    values
        (15, '构建中',     'BUILDING',     'warning', 'N', ''),
        (16, '构建失败',   'BUILD_FAILED',  'danger',  'N', ''),
        (17, '镜像就绪',   'IMAGE_READY',   'primary', 'N', ''),
        (18, '运行中',     'RUNNING',       'success', 'N', '')
)
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select dict_sort, dict_label, dict_value, 'mining_model_status', '', list_class, is_default, '0', 'admin', current_timestamp, remark
from new_statuses ns
where not exists (
    select 1 from sys_dict_data d
    where d.dict_type = 'mining_model_status' and d.dict_value = ns.dict_value
);

-- 4. 新增镜像状态字典值（补充 BUILDING / IMAGE_READY / BUILD_FAILED）
with new_image_statuses(dict_sort, dict_label, dict_value, list_class, is_default, remark) as (
    values
        (6, '构建中',   'BUILDING',     'warning', 'N', ''),
        (7, '镜像就绪', 'IMAGE_READY',   'success', 'N', ''),
        (8, '构建失败', 'BUILD_FAILED',  'danger',  'N', '')
)
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select dict_sort, dict_label, dict_value, 'mining_image_status', '', list_class, is_default, '0', 'admin', current_timestamp, remark
from new_image_statuses ns
where not exists (
    select 1 from sys_dict_data d
    where d.dict_type = 'mining_image_status' and d.dict_value = ns.dict_value
);

-- 5. 新增部署状态字典值（补充 STOPPED 在已有字典中时跳过）
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select 8, '已停止', 'STOPPED', 'mining_deploy_status', '', 'danger', 'N', '0', 'admin', current_timestamp, ''
where not exists (
    select 1 from sys_dict_data d
    where d.dict_type = 'mining_deploy_status' and d.dict_value = 'STOPPED'
);

-- 6. 新增任务类型：镜像构建
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select 0, '镜像构建', 'IMAGE_BUILD', 'mining_task_type', '', 'primary', 'N', '0', 'admin', current_timestamp, ''
where not exists (
    select 1 from sys_dict_data d
    where d.dict_type = 'mining_task_type' and d.dict_value = 'IMAGE_BUILD'
);

-- 7. 新增菜单权限：构建镜像、模型详情、查看任务、调用日志
insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2114, '构建镜像', 2003, 10, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:build', '#', 'admin', current_timestamp, '', null, ''),
    (2115, '模型详情', 2003, 11, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:detail', '#', 'admin', current_timestamp, '', null, ''),
    (2116, '查看任务', 2003, 12, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:tasks', '#', 'admin', current_timestamp, '', null, ''),
    (2117, '调用日志', 2003, 13, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:callLog', '#', 'admin', current_timestamp, '', null, '')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    perms = excluded.perms,
    update_by = 'admin',
    update_time = current_timestamp,
    remark = excluded.remark;

select setval(pg_get_serial_sequence('sys_menu', 'menu_id'),
              coalesce((select max(menu_id) from sys_menu), 1),
              (select count(*) > 0 from sys_menu));
