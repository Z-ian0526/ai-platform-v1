-- One-time destructive migration for the dataset module.
-- Existing dataset business records are intentionally removed.
-- File records and physical uploaded files are preserved.

begin;

delete from mining_dataset_parse_result;
delete from mining_dataset_call_record;
update mining_model_test_record set dataset_id = null where dataset_id is not null;
delete from mining_dataset_version;
delete from mining_dataset;

alter table mining_dataset
    drop column if exists category_id;

drop table if exists mining_dataset_category;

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

alter table mining_dataset
    add column if not exists dataset_scene_id bigint,
    add column if not exists data_type_source varchar(16) not null default 'AUTO';

create index if not exists idx_mining_dataset_custom_scene
    on mining_dataset(dataset_scene_id);

insert into mining_dataset_scene(scene_code, scene_name, sort, status, created_by)
values ('GENERAL', '通用场景', 0, '0', 'admin')
on conflict (scene_code) do update set
    scene_name = excluded.scene_name,
    status = '0';

delete from sys_menu
where perms in ('mining:datasetCategory:add', 'mining:datasetCategory:remove');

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
    perms = excluded.perms,
    update_by = 'admin',
    update_time = current_timestamp;

commit;
