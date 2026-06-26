-- 将现有环境中的“模型测试”菜单更名为“模型试验场”。
-- 路由、组件和权限标识保持不变。
update sys_menu
set menu_name = '模型试验场',
    update_by = 'admin',
    update_time = current_timestamp
where menu_id = 2004
   or (path = 'model-test' and component = 'mining/model-test/index');
