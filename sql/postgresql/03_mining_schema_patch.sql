-- Incremental fixes for existing mining tables.
-- Safe to run multiple times after 01_mining_schema.sql.

alter table if exists mining_file_record
    add column if not exists storage_type varchar(32) not null default 'MINIO',
    add column if not exists bucket_name varchar(128) not null default 'mining-platform',
    add column if not exists object_key varchar(512) not null default '',
    add column if not exists file_size bigint not null default 0,
    add column if not exists file_ext varchar(32),
    add column if not exists mime_type varchar(128),
    add column if not exists checksum varchar(128),
    add column if not exists upload_status varchar(32) not null default 'UPLOADED',
    add column if not exists fail_reason varchar(1000),
    add column if not exists created_by varchar(64),
    add column if not exists created_time timestamp without time zone default current_timestamp,
    add column if not exists updated_by varchar(64),
    add column if not exists updated_time timestamp without time zone,
    add column if not exists remark varchar(500);

create index if not exists idx_mining_file_record_biz
    on mining_file_record (biz_type, biz_id);

create index if not exists idx_mining_file_record_checksum
    on mining_file_record (checksum);

create table if not exists mining_dataset_scene (
    id bigserial primary key,
    scene_code varchar(64) not null unique,
    scene_name varchar(128) not null,
    sort integer not null default 0,
    status char(1) not null default '0',
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone
);

grant select, insert, update, delete
    on table mining_dataset_scene to ry;

grant usage, select
    on sequence mining_dataset_scene_id_seq to ry;

insert into mining_dataset_scene(scene_code, scene_name, sort, status, created_by)
values ('GENERAL', '通用场景', 0, '0', 'admin')
on conflict (scene_code) do update set
    scene_name = excluded.scene_name,
    status = '0';

alter table if exists mining_dataset
    add column if not exists dataset_name varchar(128),
    add column if not exists scene_code varchar(64),
    add column if not exists data_type varchar(64),
    add column if not exists dataset_scene_id bigint,
    add column if not exists data_type_source varchar(16) not null default 'AUTO',
    add column if not exists storage_location varchar(512),
    add column if not exists api_url varchar(512),
    add column if not exists region_extent jsonb,
    add column if not exists time_start timestamp without time zone,
    add column if not exists time_end timestamp without time zone,
    add column if not exists owner varchar(64),
    add column if not exists status varchar(32) default 'DISABLED',
    add column if not exists current_version_id bigint,
    add column if not exists call_config jsonb,
    add column if not exists tags varchar(512),
    add column if not exists description varchar(1000),
    add column if not exists created_by varchar(64),
    add column if not exists created_time timestamp without time zone default current_timestamp,
    add column if not exists updated_by varchar(64),
    add column if not exists updated_time timestamp without time zone default current_timestamp;

alter table if exists mining_dataset
    alter column updated_time set default current_timestamp;

alter table if exists mining_dataset
    alter column scene_code drop not null;

create index if not exists idx_mining_dataset_scene
    on mining_dataset (scene_code);

create index if not exists idx_mining_dataset_status
    on mining_dataset (status);

create index if not exists idx_mining_dataset_data_type
    on mining_dataset (data_type);

create index if not exists idx_mining_dataset_custom_scene
    on mining_dataset (dataset_scene_id);

alter table if exists mining_dataset_version
    add column if not exists updated_by varchar(64),
    add column if not exists updated_time timestamp without time zone default current_timestamp;

insert into mining_dataset_version(
    dataset_id, version_no, file_record_id, checksum, status,
    created_by, created_time, updated_time, remark
)
select d.id,
       'v1.0',
       cast(d.storage_location as bigint),
       f.checksum,
       'PENDING',
       coalesce(d.created_by, 'admin'),
       coalesce(d.created_time, current_timestamp),
       current_timestamp,
       '历史数据初始版本'
from mining_dataset d
left join mining_file_record f on f.id = cast(d.storage_location as bigint)
where d.storage_location ~ '^[0-9]+$'
  and not exists (
      select 1 from mining_dataset_version v where v.dataset_id = d.id
  );

update mining_dataset d
set current_version_id = v.id
from mining_dataset_version v
where v.dataset_id = d.id
  and v.version_no = 'v1.0'
  and d.current_version_id is null;

update sys_menu
set menu_name = '高质量数据集管理',
    update_by = 'admin',
    update_time = current_timestamp
where menu_id = 2002 or perms = 'mining:dataset:list';

insert into sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
                     is_frame, is_cache, menu_type, visible, status, perms, icon,
                     create_by, create_time, update_by, update_time, remark)
values
    (2160, '数据集场景新增', 2002, 8, '#', '', '', '', 1, 0, 'F', '0', '0',
     'mining:datasetScene:add', '#', 'admin', current_timestamp, '', null, ''),
    (2161, '数据集场景删除', 2002, 9, '#', '', '', '', 1, 0, 'F', '0', '0',
     'mining:datasetScene:remove', '#', 'admin', current_timestamp, '', null, '')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    perms = excluded.perms,
    update_by = 'admin',
    update_time = current_timestamp;

alter table if exists mining_model
    add column if not exists owner varchar(64),
    add column if not exists status varchar(32) not null default 'DISABLED',
    add column if not exists deploy_status varchar(32),
    add column if not exists service_url varchar(512),
    add column if not exists api_url varchar(512),
    add column if not exists visibility varchar(32) not null default 'PUBLIC',
    add column if not exists current_version_id bigint,
    add column if not exists description varchar(1000),
    add column if not exists created_by varchar(64),
    add column if not exists created_time timestamp without time zone default current_timestamp,
    add column if not exists updated_by varchar(64),
    add column if not exists updated_time timestamp without time zone;

alter table if exists mining_model
    drop constraint if exists fk_mining_model_scene;

drop index if exists idx_mining_model_scene;

alter table if exists mining_model
    drop column if exists scene_code;

create index if not exists idx_mining_model_status
    on mining_model (status);

alter table if exists mining_model_image
    alter column version_id drop not null,
    add column if not exists startup_command varchar(512),
    add column if not exists scan_risk_level varchar(32),
    add column if not exists validate_time timestamp without time zone,
    add column if not exists fail_reason varchar(1000);

create index if not exists idx_mining_model_image_model
    on mining_model_image (model_id, version_id);

create index if not exists idx_mining_model_image_status
    on mining_model_image (status);

insert into sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
                     is_frame, is_cache, menu_type, visible, status, perms, icon,
                     create_by, create_time, update_by, update_time, remark)
select nextval(pg_get_serial_sequence('sys_menu', 'menu_id')),
       '模型测试查看', 2004, 3, '#', '', '', '', 1, 0, 'F', '0', '0',
       'mining:modelTest:query', '#', 'admin', current_timestamp, '', null, ''
where not exists (select 1 from sys_menu where perms = 'mining:modelTest:query');

-- 4. 模型构建任务表（阶段1补充，可重复执行）
create table if not exists mining_model_build_task (
    id bigserial primary key,
    task_no varchar(64) not null unique,
    model_id bigint not null,
    version_id bigint,
    image_id bigint,
    status varchar(32) not null default 'PENDING',
    build_log text,
    fail_reason text,
    started_time timestamp without time zone,
    finished_time timestamp without time zone,
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_time timestamp without time zone
);

create index if not exists idx_mining_model_bt_model on mining_model_build_task (model_id);
create index if not exists idx_mining_model_bt_status on mining_model_build_task (status);
create index if not exists idx_mining_model_bt_task_no on mining_model_build_task (task_no);

-- 补齐 mining_task 缺失字段（可重复执行）
ALTER TABLE mining_task ADD COLUMN IF NOT EXISTS max_retry_count INT DEFAULT 3;
ALTER TABLE mining_task ADD COLUMN IF NOT EXISTS stream_key VARCHAR(128);
ALTER TABLE mining_task ADD COLUMN IF NOT EXISTS stream_id VARCHAR(128);
ALTER TABLE mining_task ADD COLUMN IF NOT EXISTS worker_id VARCHAR(128);
ALTER TABLE mining_task ADD COLUMN IF NOT EXISTS queued_time TIMESTAMP WITHOUT TIME ZONE;
ALTER TABLE mining_task ADD COLUMN IF NOT EXISTS timeout_at TIMESTAMP WITHOUT TIME ZONE;
ALTER TABLE mining_task ADD COLUMN IF NOT EXISTS next_retry_time TIMESTAMP WITHOUT TIME ZONE;
ALTER TABLE mining_task ADD COLUMN IF NOT EXISTS updated_time TIMESTAMP WITHOUT TIME ZONE;

create table if not exists mining_harbor_config (
    id bigserial primary key,
    registry_url varchar(255) not null,
    username varchar(128) not null,
    auth_status varchar(32) not null,
    created_time timestamp without time zone default current_timestamp
);

alter table if exists mining_model_deploy
    add column if not exists namespace varchar(128),
    add column if not exists instance_id varchar(255),
    add column if not exists service_url varchar(512),
    add column if not exists api_url varchar(512),
    add column if not exists health_status varchar(32),
    add column if not exists deploy_log text,
    add column if not exists fail_reason text,
    add column if not exists container_name varchar(128),
    add column if not exists host_port int,
    add column if not exists deployed_time timestamp without time zone,
    add column if not exists stopped_time timestamp without time zone,
    add column if not exists last_health_check_time timestamp without time zone,
    add column if not exists updated_by varchar(64),
    add column if not exists updated_time timestamp without time zone;

insert into sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
                     is_frame, is_cache, menu_type, visible, status, perms, icon,
                     create_by, create_time, update_by, update_time, remark)
values
    (2006, 'Harbor配置', 2000, 6, 'harbor', 'mining/harbor/index', '', 'MiningHarbor',
     1, 0, 'C', '0', '0', 'mining:harbor:login', 'lock',
     'admin', current_timestamp, '', null, 'Harbor登录配置')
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

alter table if exists mining_model_api_config
    add column if not exists service_base_url varchar(512),
    add column if not exists api_url varchar(512);
