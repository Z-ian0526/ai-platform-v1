-- ============================================================
-- 模型调用日志字段补齐 + 菜单权限
-- 阶段4：可重复执行
-- ============================================================

-- 1. 补齐 mining_model_call_log 缺失字段
alter table if exists mining_model_call_log
    add column if not exists request_id varchar(64),
    add column if not exists api_url varchar(512),
    add column if not exists request_body text,
    add column if not exists response_body text,
    add column if not exists status_code integer,
    add column if not exists call_source varchar(32) not null default 'PLATFORM_TEST';

create index if not exists idx_mining_model_cl_request
    on mining_model_call_log (request_id);

-- 2. 新增菜单权限：模型调用日志查看
insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
     is_frame, is_cache, menu_type, visible, status, perms, icon,
     create_by, create_time, update_by, update_time, remark)
values
    (2118, '调用日志', 2004, 5, '#', '', '', '', 1, 0, 'F', '0', '0',
     'mining:callLog:list', '#', 'admin', current_timestamp, '', null, ''),
    (2119, '调用日志详情', 2004, 6, '#', '', '', '', 1, 0, 'F', '0', '0',
     'mining:callLog:query', '#', 'admin', current_timestamp, '', null, ''),
    (2120, '模型API测试', 2004, 3, '#', '', '', '', 1, 0, 'F', '0', '0',
     'mining:model:apiTest', '#', 'admin', current_timestamp, '', null, '')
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

-- 3. call_source 字典（如果 dict_type 不存在则创建）
insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
select '调用来源', 'mining_call_source', '0', 'admin', current_timestamp, 'API call source'
where not exists (select 1 from sys_dict_type where dict_type = 'mining_call_source');

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select 1, '平台测试', 'PLATFORM_TEST', 'mining_call_source', '', 'primary', 'Y', '0', 'admin', current_timestamp, ''
where not exists (
    select 1 from sys_dict_data d
    where d.dict_type = 'mining_call_source' and d.dict_value = 'PLATFORM_TEST'
);
