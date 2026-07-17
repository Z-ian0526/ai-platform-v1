-- AI Platform full PostgreSQL initialization script
-- Actual project datasource: jdbc:postgresql, database: ry-vue, schema: public, user: ry.
-- Execute against an initialized PostgreSQL database, for example: psql -U ry -d ry-vue -f sql/ai_platform_full_postgresql.sql


-- ============================================================
-- Source: sql/postgresql/ruoyi_system.sql
-- ============================================================

-- RuoYi system tables for PostgreSQL
-- Generated from sql/ry_20260417.sql for PostgreSQL.
-- Keep the upstream MySQL script unchanged for reference.

-- ----------------------------
-- 1銆侀儴闂ㄨ〃
-- ----------------------------
drop table if exists sys_dept;
create table sys_dept (
  dept_id bigserial not null,
  parent_id         bigint      default 0,
  ancestors         varchar(50)     default '',
  dept_name         varchar(30)     default '',
  order_num         integer          default 0,
  leader            varchar(20)     default null,
  phone             varchar(11)     default null,
  email             varchar(50)     default null,
  status            varchar(1)         default '0',
  del_flag          varchar(1)         default '0',
  create_by         varchar(64)     default '',
  create_time 	    timestamp,
  update_by         varchar(64)     default '',
  update_time       timestamp,
  primary key (dept_id)
);


-- ----------------------------
-- 鍒濆鍖?閮ㄩ棬琛ㄦ暟鎹?
-- ----------------------------
insert into sys_dept values(100,  0,   '0',          '鑻ヤ緷绉戞妧',   0, '鑻ヤ緷', '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(101,  100, '0,100',      '娣卞湷鎬诲叕鍙?, 1, '鑻ヤ緷', '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(102,  100, '0,100',      '闀挎矙鍒嗗叕鍙?, 2, '鑻ヤ緷', '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(103,  101, '0,100,101',  '鐮斿彂閮ㄩ棬',   1, '鑻ヤ緷', '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(104,  101, '0,100,101',  '甯傚満閮ㄩ棬',   2, '鑻ヤ緷', '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(105,  101, '0,100,101',  '娴嬭瘯閮ㄩ棬',   3, '鑻ヤ緷', '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(106,  101, '0,100,101',  '璐㈠姟閮ㄩ棬',   4, '鑻ヤ緷', '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(107,  101, '0,100,101',  '杩愮淮閮ㄩ棬',   5, '鑻ヤ緷', '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(108,  102, '0,100,102',  '甯傚満閮ㄩ棬',   1, '鑻ヤ緷', '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(109,  102, '0,100,102',  '璐㈠姟閮ㄩ棬',   2, '鑻ヤ緷', '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);


-- ----------------------------
-- 2銆佺敤鎴蜂俊鎭〃
-- ----------------------------
drop table if exists sys_user;
create table sys_user (
  user_id bigserial not null,
  dept_id           bigint      default null,
  user_name         varchar(30)     not null,
  nick_name         varchar(30)     not null,
  user_type         varchar(2)      default '00',
  email             varchar(50)     default '',
  phonenumber       varchar(11)     default '',
  sex               varchar(1)         default '0',
  avatar            varchar(100)    default '',
  password          varchar(100)    default '',
  status            varchar(1)         default '0',
  del_flag          varchar(1)         default '0',
  login_ip          varchar(128)    default '',
  login_date        timestamp,
  pwd_update_date   timestamp,
  create_by         varchar(64)     default '',
  create_time       timestamp,
  update_by         varchar(64)     default '',
  update_time       timestamp,
  remark            varchar(500)    default null,
  primary key (user_id)
);


-- ----------------------------
-- 鍒濆鍖?鐢ㄦ埛淇℃伅琛ㄦ暟鎹?
-- ----------------------------
insert into sys_user values(1,  103, 'admin', '鑻ヤ緷', '00', 'ry@163.com', '15888888888', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', current_timestamp, current_timestamp, 'admin', current_timestamp, '', null, '绠＄悊鍛?);
insert into sys_user values(2,  105, 'ry',    '鑻ヤ緷', '00', 'ry@qq.com',  '15666666666', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', current_timestamp, current_timestamp, 'admin', current_timestamp, '', null, '娴嬭瘯鍛?);


-- ----------------------------
-- 3銆佸矖浣嶄俊鎭〃
-- ----------------------------
drop table if exists sys_post;
create table sys_post (
  post_id bigserial not null,
  post_code     varchar(64)     not null,
  post_name     varchar(50)     not null,
  post_sort     integer          not null,
  status        varchar(1)         not null,
  create_by     varchar(64)     default '',
  create_time   timestamp,
  update_by     varchar(64)     default '',
  update_time   timestamp,
  remark        varchar(500)    default null,
  primary key (post_id)
);


-- ----------------------------
-- 鍒濆鍖?宀椾綅淇℃伅琛ㄦ暟鎹?
-- ----------------------------
insert into sys_post values(1, 'ceo',  '钁ｄ簨闀?,    1, '0', 'admin', current_timestamp, '', null, '');
insert into sys_post values(2, 'se',   '椤圭洰缁忕悊',  2, '0', 'admin', current_timestamp, '', null, '');
insert into sys_post values(3, 'hr',   '浜哄姏璧勬簮',  3, '0', 'admin', current_timestamp, '', null, '');
insert into sys_post values(4, 'user', '鏅€氬憳宸?,  4, '0', 'admin', current_timestamp, '', null, '');


-- ----------------------------
-- 4銆佽鑹蹭俊鎭〃
-- ----------------------------
drop table if exists sys_role;
create table sys_role (
  role_id bigserial not null,
  role_name            varchar(30)     not null,
  role_key             varchar(100)    not null,
  role_sort            integer          not null,
  data_scope           varchar(1)         default '1',
  menu_check_strictly  smallint      default 1,
  dept_check_strictly  smallint      default 1,
  status               varchar(1)         not null,
  del_flag             varchar(1)         default '0',
  create_by            varchar(64)     default '',
  create_time          timestamp,
  update_by            varchar(64)     default '',
  update_time          timestamp,
  remark               varchar(500)    default null,
  primary key (role_id)
);


-- ----------------------------
-- 鍒濆鍖?瑙掕壊淇℃伅琛ㄦ暟鎹?
-- ----------------------------
insert into sys_role values('1', '瓒呯骇绠＄悊鍛?,  'admin',  1, 1, 1, 1, '0', '0', 'admin', current_timestamp, '', null, '瓒呯骇绠＄悊鍛?);
insert into sys_role values('2', '鏅€氳鑹?,    'common', 2, 2, 1, 1, '0', '0', 'admin', current_timestamp, '', null, '鏅€氳鑹?);


-- ----------------------------
-- 5銆佽彍鍗曟潈闄愯〃
-- ----------------------------
drop table if exists sys_menu;
create table sys_menu (
  menu_id bigserial not null,
  menu_name         varchar(50)     not null,
  parent_id         bigint      default 0,
  order_num         integer          default 0,
  path              varchar(200)    default '',
  component         varchar(255)    default null,
  query             varchar(255)    default null,
  route_name        varchar(50)     default '',
  is_frame          integer          default 1,
  is_cache          integer          default 0,
  menu_type         varchar(1)         default '',
  visible           varchar(1)         default 0,
  status            varchar(1)         default 0,
  perms             varchar(100)    default null,
  icon              varchar(100)    default '#',
  create_by         varchar(64)     default '',
  create_time       timestamp,
  update_by         varchar(64)     default '',
  update_time       timestamp,
  remark            varchar(500)    default '',
  primary key (menu_id)
);


-- ----------------------------
-- 鍒濆鍖?鑿滃崟淇℃伅琛ㄦ暟鎹?
-- ----------------------------
-- 涓€绾ц彍鍗?
insert into sys_menu values('1', '绯荤粺绠＄悊', '0', '1', 'system',           null, '', '', 1, 0, 'M', '0', '0', '', 'system',   'admin', current_timestamp, '', null, '绯荤粺绠＄悊鐩綍');
insert into sys_menu values('2', '绯荤粺鐩戞帶', '0', '2', 'monitor',          null, '', '', 1, 0, 'M', '0', '0', '', 'monitor',  'admin', current_timestamp, '', null, '绯荤粺鐩戞帶鐩綍');
insert into sys_menu values('3', '绯荤粺宸ュ叿', '0', '3', 'tool',             null, '', '', 1, 0, 'M', '0', '0', '', 'tool',     'admin', current_timestamp, '', null, '绯荤粺宸ュ叿鐩綍');
insert into sys_menu values('4', '鑻ヤ緷瀹樼綉', '0', '4', 'http://ruoyi.vip', null, '', '', 0, 0, 'M', '0', '0', '', 'guide',    'admin', current_timestamp, '', null, '鑻ヤ緷瀹樼綉鍦板潃');
-- 浜岀骇鑿滃崟
insert into sys_menu values('100',  '鐢ㄦ埛绠＄悊', '1',   '1', 'user',       'system/user/index',        '', '', 1, 0, 'C', '0', '0', 'system:user:list',        'user',          'admin', current_timestamp, '', null, '鐢ㄦ埛绠＄悊鑿滃崟');
insert into sys_menu values('101',  '瑙掕壊绠＄悊', '1',   '2', 'role',       'system/role/index',        '', '', 1, 0, 'C', '0', '0', 'system:role:list',        'peoples',       'admin', current_timestamp, '', null, '瑙掕壊绠＄悊鑿滃崟');
insert into sys_menu values('102',  '鑿滃崟绠＄悊', '1',   '3', 'menu',       'system/menu/index',        '', '', 1, 0, 'C', '0', '0', 'system:menu:list',        'tree-table',    'admin', current_timestamp, '', null, '鑿滃崟绠＄悊鑿滃崟');
insert into sys_menu values('103',  '閮ㄩ棬绠＄悊', '1',   '4', 'dept',       'system/dept/index',        '', '', 1, 0, 'C', '0', '0', 'system:dept:list',        'tree',          'admin', current_timestamp, '', null, '閮ㄩ棬绠＄悊鑿滃崟');
insert into sys_menu values('104',  '宀椾綅绠＄悊', '1',   '5', 'post',       'system/post/index',        '', '', 1, 0, 'C', '0', '0', 'system:post:list',        'post',          'admin', current_timestamp, '', null, '宀椾綅绠＄悊鑿滃崟');
insert into sys_menu values('105',  '瀛楀吀绠＄悊', '1',   '6', 'dict',       'system/dict/index',        '', '', 1, 0, 'C', '0', '0', 'system:dict:list',        'dict',          'admin', current_timestamp, '', null, '瀛楀吀绠＄悊鑿滃崟');
insert into sys_menu values('106',  '鍙傛暟璁剧疆', '1',   '7', 'config',     'system/config/index',      '', '', 1, 0, 'C', '0', '0', 'system:config:list',      'edit',          'admin', current_timestamp, '', null, '鍙傛暟璁剧疆鑿滃崟');
insert into sys_menu values('107',  '閫氱煡鍏憡', '1',   '8', 'notice',     'system/notice/index',      '', '', 1, 0, 'C', '0', '0', 'system:notice:list',      'message',       'admin', current_timestamp, '', null, '閫氱煡鍏憡鑿滃崟');
insert into sys_menu values('108',  '鏃ュ織绠＄悊', '1',   '9', 'log',        '',                         '', '', 1, 0, 'M', '0', '0', '',                        'log',           'admin', current_timestamp, '', null, '鏃ュ織绠＄悊鑿滃崟');
insert into sys_menu values('109',  '鍦ㄧ嚎鐢ㄦ埛', '2',   '1', 'online',     'monitor/online/index',     '', '', 1, 0, 'C', '0', '0', 'monitor:online:list',     'online',        'admin', current_timestamp, '', null, '鍦ㄧ嚎鐢ㄦ埛鑿滃崟');
insert into sys_menu values('110',  '瀹氭椂浠诲姟', '2',   '2', 'job',        'monitor/job/index',        '', '', 1, 0, 'C', '0', '0', 'monitor:job:list',        'job',           'admin', current_timestamp, '', null, '瀹氭椂浠诲姟鑿滃崟');
insert into sys_menu values('111',  '鏁版嵁鐩戞帶', '2',   '3', 'druid',      'monitor/druid/index',      '', '', 1, 0, 'C', '0', '0', 'monitor:druid:list',      'druid',         'admin', current_timestamp, '', null, '鏁版嵁鐩戞帶鑿滃崟');
insert into sys_menu values('112',  '鏈嶅姟鐩戞帶', '2',   '4', 'server',     'monitor/server/index',     '', '', 1, 0, 'C', '0', '0', 'monitor:server:list',     'server',        'admin', current_timestamp, '', null, '鏈嶅姟鐩戞帶鑿滃崟');
insert into sys_menu values('113',  '缂撳瓨鐩戞帶', '2',   '5', 'cache',      'monitor/cache/index',      '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list',      'redis',         'admin', current_timestamp, '', null, '缂撳瓨鐩戞帶鑿滃崟');
insert into sys_menu values('114',  '缂撳瓨鍒楄〃', '2',   '6', 'cacheList',  'monitor/cache/list',       '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list',      'redis-list',    'admin', current_timestamp, '', null, '缂撳瓨鍒楄〃鑿滃崟');
insert into sys_menu values('115',  '琛ㄥ崟鏋勫缓', '3',   '1', 'build',      'tool/build/index',         '', '', 1, 0, 'C', '0', '0', 'tool:build:list',         'build',         'admin', current_timestamp, '', null, '琛ㄥ崟鏋勫缓鑿滃崟');
insert into sys_menu values('116',  '浠ｇ爜鐢熸垚', '3',   '2', 'gen',        'tool/gen/index',           '', '', 1, 0, 'C', '0', '0', 'tool:gen:list',           'code',          'admin', current_timestamp, '', null, '浠ｇ爜鐢熸垚鑿滃崟');
insert into sys_menu values('117',  '绯荤粺鎺ュ彛', '3',   '3', 'swagger',    'tool/swagger/index',       '', '', 1, 0, 'C', '0', '0', 'tool:swagger:list',       'swagger',       'admin', current_timestamp, '', null, '绯荤粺鎺ュ彛鑿滃崟');
-- 涓夌骇鑿滃崟
insert into sys_menu values('500',  '鎿嶄綔鏃ュ織', '108', '1', 'operlog',    'monitor/operlog/index',    '', '', 1, 0, 'C', '0', '0', 'monitor:operlog:list',    'form',          'admin', current_timestamp, '', null, '鎿嶄綔鏃ュ織鑿滃崟');
insert into sys_menu values('501',  '鐧诲綍鏃ュ織', '108', '2', 'logininfor', 'monitor/logininfor/index', '', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor',    'admin', current_timestamp, '', null, '鐧诲綍鏃ュ織鑿滃崟');
-- 鐢ㄦ埛绠＄悊鎸夐挳
insert into sys_menu values('1000', '鐢ㄦ埛鏌ヨ', '100', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1001', '鐢ㄦ埛鏂板', '100', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1002', '鐢ㄦ埛淇敼', '100', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1003', '鐢ㄦ埛鍒犻櫎', '100', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1004', '鐢ㄦ埛瀵煎嚭', '100', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:export',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1005', '鐢ㄦ埛瀵煎叆', '100', '6',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:import',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1006', '閲嶇疆瀵嗙爜', '100', '7',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd',       '#', 'admin', current_timestamp, '', null, '');
-- 瑙掕壊绠＄悊鎸夐挳
insert into sys_menu values('1007', '瑙掕壊鏌ヨ', '101', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1008', '瑙掕壊鏂板', '101', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1009', '瑙掕壊淇敼', '101', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1010', '瑙掕壊鍒犻櫎', '101', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1011', '瑙掕壊瀵煎嚭', '101', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:export',         '#', 'admin', current_timestamp, '', null, '');
-- 鑿滃崟绠＄悊鎸夐挳
insert into sys_menu values('1012', '鑿滃崟鏌ヨ', '102', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1013', '鑿滃崟鏂板', '102', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1014', '鑿滃崟淇敼', '102', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1015', '鑿滃崟鍒犻櫎', '102', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove',         '#', 'admin', current_timestamp, '', null, '');
-- 閮ㄩ棬绠＄悊鎸夐挳
insert into sys_menu values('1016', '閮ㄩ棬鏌ヨ', '103', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1017', '閮ㄩ棬鏂板', '103', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1018', '閮ㄩ棬淇敼', '103', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1019', '閮ㄩ棬鍒犻櫎', '103', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove',         '#', 'admin', current_timestamp, '', null, '');
-- 宀椾綅绠＄悊鎸夐挳
insert into sys_menu values('1020', '宀椾綅鏌ヨ', '104', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1021', '宀椾綅鏂板', '104', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1022', '宀椾綅淇敼', '104', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1023', '宀椾綅鍒犻櫎', '104', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:remove',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1024', '宀椾綅瀵煎嚭', '104', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:export',         '#', 'admin', current_timestamp, '', null, '');
-- 瀛楀吀绠＄悊鎸夐挳
insert into sys_menu values('1025', '瀛楀吀鏌ヨ', '105', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1026', '瀛楀吀鏂板', '105', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1027', '瀛楀吀淇敼', '105', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1028', '瀛楀吀鍒犻櫎', '105', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1029', '瀛楀吀瀵煎嚭', '105', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:export',         '#', 'admin', current_timestamp, '', null, '');
-- 鍙傛暟璁剧疆鎸夐挳
insert into sys_menu values('1030', '鍙傛暟鏌ヨ', '106', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:query',        '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1031', '鍙傛暟鏂板', '106', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:add',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1032', '鍙傛暟淇敼', '106', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:edit',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1033', '鍙傛暟鍒犻櫎', '106', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:remove',       '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1034', '鍙傛暟瀵煎嚭', '106', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:export',       '#', 'admin', current_timestamp, '', null, '');
-- 閫氱煡鍏憡鎸夐挳
insert into sys_menu values('1035', '鍏憡鏌ヨ', '107', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:query',        '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1036', '鍏憡鏂板', '107', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:add',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1037', '鍏憡淇敼', '107', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:edit',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1038', '鍏憡鍒犻櫎', '107', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:remove',       '#', 'admin', current_timestamp, '', null, '');
-- 鎿嶄綔鏃ュ織鎸夐挳
insert into sys_menu values('1039', '鎿嶄綔鏌ヨ', '500', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query',      '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1040', '鎿嶄綔鍒犻櫎', '500', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove',     '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1041', '鏃ュ織瀵煎嚭', '500', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export',     '#', 'admin', current_timestamp, '', null, '');
-- 鐧诲綍鏃ュ織鎸夐挳
insert into sys_menu values('1042', '鐧诲綍鏌ヨ', '501', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query',   '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1043', '鐧诲綍鍒犻櫎', '501', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove',  '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1044', '鏃ュ織瀵煎嚭', '501', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export',  '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1045', '璐︽埛瑙ｉ攣', '501', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:unlock',  '#', 'admin', current_timestamp, '', null, '');
-- 鍦ㄧ嚎鐢ㄦ埛鎸夐挳
insert into sys_menu values('1046', '鍦ㄧ嚎鏌ヨ', '109', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query',       '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1047', '鎵归噺寮洪€€', '109', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1048', '鍗曟潯寮洪€€', '109', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin', current_timestamp, '', null, '');
-- 瀹氭椂浠诲姟鎸夐挳
insert into sys_menu values('1049', '浠诲姟鏌ヨ', '110', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1050', '浠诲姟鏂板', '110', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1051', '浠诲姟淇敼', '110', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1052', '浠诲姟鍒犻櫎', '110', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:remove',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1053', '鐘舵€佷慨鏀?, '110', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus',   '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1054', '浠诲姟瀵煎嚭', '110', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:export',         '#', 'admin', current_timestamp, '', null, '');
-- 浠ｇ爜鐢熸垚鎸夐挳
insert into sys_menu values('1055', '鐢熸垚鏌ヨ', '116', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:query',             '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1056', '鐢熸垚淇敼', '116', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:edit',              '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1057', '鐢熸垚鍒犻櫎', '116', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:remove',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1058', '瀵煎叆浠ｇ爜', '116', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:import',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1059', '棰勮浠ｇ爜', '116', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:preview',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1060', '鐢熸垚浠ｇ爜', '116', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:code',              '#', 'admin', current_timestamp, '', null, '');


-- ----------------------------
-- 6銆佺敤鎴峰拰瑙掕壊鍏宠仈琛? 鐢ㄦ埛N-1瑙掕壊
-- ----------------------------
drop table if exists sys_user_role;
create table sys_user_role (
  user_id   bigint not null,
  role_id   bigint not null,
  primary key(user_id, role_id)
);


-- ----------------------------
-- 鍒濆鍖?鐢ㄦ埛鍜岃鑹插叧鑱旇〃鏁版嵁
-- ----------------------------
insert into sys_user_role values ('1', '1');
insert into sys_user_role values ('2', '2');


-- ----------------------------
-- 7銆佽鑹插拰鑿滃崟鍏宠仈琛? 瑙掕壊1-N鑿滃崟
-- ----------------------------
drop table if exists sys_role_menu;
create table sys_role_menu (
  role_id   bigint not null,
  menu_id   bigint not null,
  primary key(role_id, menu_id)
);


-- ----------------------------
-- 鍒濆鍖?瑙掕壊鍜岃彍鍗曞叧鑱旇〃鏁版嵁
-- ----------------------------
insert into sys_role_menu values ('2', '1');
insert into sys_role_menu values ('2', '2');
insert into sys_role_menu values ('2', '3');
insert into sys_role_menu values ('2', '4');
insert into sys_role_menu values ('2', '100');
insert into sys_role_menu values ('2', '101');
insert into sys_role_menu values ('2', '102');
insert into sys_role_menu values ('2', '103');
insert into sys_role_menu values ('2', '104');
insert into sys_role_menu values ('2', '105');
insert into sys_role_menu values ('2', '106');
insert into sys_role_menu values ('2', '107');
insert into sys_role_menu values ('2', '108');
insert into sys_role_menu values ('2', '109');
insert into sys_role_menu values ('2', '110');
insert into sys_role_menu values ('2', '111');
insert into sys_role_menu values ('2', '112');
insert into sys_role_menu values ('2', '113');
insert into sys_role_menu values ('2', '114');
insert into sys_role_menu values ('2', '115');
insert into sys_role_menu values ('2', '116');
insert into sys_role_menu values ('2', '117');
insert into sys_role_menu values ('2', '500');
insert into sys_role_menu values ('2', '501');
insert into sys_role_menu values ('2', '1000');
insert into sys_role_menu values ('2', '1001');
insert into sys_role_menu values ('2', '1002');
insert into sys_role_menu values ('2', '1003');
insert into sys_role_menu values ('2', '1004');
insert into sys_role_menu values ('2', '1005');
insert into sys_role_menu values ('2', '1006');
insert into sys_role_menu values ('2', '1007');
insert into sys_role_menu values ('2', '1008');
insert into sys_role_menu values ('2', '1009');
insert into sys_role_menu values ('2', '1010');
insert into sys_role_menu values ('2', '1011');
insert into sys_role_menu values ('2', '1012');
insert into sys_role_menu values ('2', '1013');
insert into sys_role_menu values ('2', '1014');
insert into sys_role_menu values ('2', '1015');
insert into sys_role_menu values ('2', '1016');
insert into sys_role_menu values ('2', '1017');
insert into sys_role_menu values ('2', '1018');
insert into sys_role_menu values ('2', '1019');
insert into sys_role_menu values ('2', '1020');
insert into sys_role_menu values ('2', '1021');
insert into sys_role_menu values ('2', '1022');
insert into sys_role_menu values ('2', '1023');
insert into sys_role_menu values ('2', '1024');
insert into sys_role_menu values ('2', '1025');
insert into sys_role_menu values ('2', '1026');
insert into sys_role_menu values ('2', '1027');
insert into sys_role_menu values ('2', '1028');
insert into sys_role_menu values ('2', '1029');
insert into sys_role_menu values ('2', '1030');
insert into sys_role_menu values ('2', '1031');
insert into sys_role_menu values ('2', '1032');
insert into sys_role_menu values ('2', '1033');
insert into sys_role_menu values ('2', '1034');
insert into sys_role_menu values ('2', '1035');
insert into sys_role_menu values ('2', '1036');
insert into sys_role_menu values ('2', '1037');
insert into sys_role_menu values ('2', '1038');
insert into sys_role_menu values ('2', '1039');
insert into sys_role_menu values ('2', '1040');
insert into sys_role_menu values ('2', '1041');
insert into sys_role_menu values ('2', '1042');
insert into sys_role_menu values ('2', '1043');
insert into sys_role_menu values ('2', '1044');
insert into sys_role_menu values ('2', '1045');
insert into sys_role_menu values ('2', '1046');
insert into sys_role_menu values ('2', '1047');
insert into sys_role_menu values ('2', '1048');
insert into sys_role_menu values ('2', '1049');
insert into sys_role_menu values ('2', '1050');
insert into sys_role_menu values ('2', '1051');
insert into sys_role_menu values ('2', '1052');
insert into sys_role_menu values ('2', '1053');
insert into sys_role_menu values ('2', '1054');
insert into sys_role_menu values ('2', '1055');
insert into sys_role_menu values ('2', '1056');
insert into sys_role_menu values ('2', '1057');
insert into sys_role_menu values ('2', '1058');
insert into sys_role_menu values ('2', '1059');
insert into sys_role_menu values ('2', '1060');

-- ----------------------------
-- 8銆佽鑹插拰閮ㄩ棬鍏宠仈琛? 瑙掕壊1-N閮ㄩ棬
-- ----------------------------
drop table if exists sys_role_dept;
create table sys_role_dept (
  role_id   bigint not null,
  dept_id   bigint not null,
  primary key(role_id, dept_id)
);


-- ----------------------------
-- 鍒濆鍖?瑙掕壊鍜岄儴闂ㄥ叧鑱旇〃鏁版嵁
-- ----------------------------
insert into sys_role_dept values ('2', '100');
insert into sys_role_dept values ('2', '101');
insert into sys_role_dept values ('2', '105');


-- ----------------------------
-- 9銆佺敤鎴蜂笌宀椾綅鍏宠仈琛? 鐢ㄦ埛1-N宀椾綅
-- ----------------------------
drop table if exists sys_user_post;
create table sys_user_post (
  user_id   bigint not null,
  post_id   bigint not null,
  primary key (user_id, post_id)
);


-- ----------------------------
-- 鍒濆鍖?鐢ㄦ埛涓庡矖浣嶅叧鑱旇〃鏁版嵁
-- ----------------------------
insert into sys_user_post values ('1', '1');
insert into sys_user_post values ('2', '2');


-- ----------------------------
-- 10銆佹搷浣滄棩蹇楄褰?
-- ----------------------------
drop table if exists sys_oper_log;
create table sys_oper_log (
  oper_id bigserial not null,
  title             varchar(50)     default '',
  business_type     integer          default 0,
  method            varchar(200)    default '',
  request_method    varchar(10)     default '',
  operator_type     integer          default 0,
  oper_name         varchar(50)     default '',
  dept_name         varchar(50)     default '',
  oper_url          varchar(255)    default '',
  oper_ip           varchar(128)    default '',
  oper_location     varchar(255)    default '',
  oper_param        varchar(2000)   default '',
  json_result       varchar(2000)   default '',
  status            integer          default 0,
  error_msg         varchar(2000)   default '',
  oper_time         timestamp,
  cost_time         bigint      default 0,
  primary key (oper_id)
);
create index idx_sys_oper_log_bt on sys_oper_log (business_type);
create index idx_sys_oper_log_s on sys_oper_log (status);
create index idx_sys_oper_log_ot on sys_oper_log (oper_time);



-- ----------------------------
-- 11銆佸瓧鍏哥被鍨嬭〃
-- ----------------------------
drop table if exists sys_dict_type;
create table sys_dict_type (
  dict_id bigserial not null,
  dict_name        varchar(100)    default '',
  dict_type        varchar(100)    default '',
  status           varchar(1)         default '0',
  create_by        varchar(64)     default '',
  create_time      timestamp,
  update_by        varchar(64)     default '',
  update_time      timestamp,
  remark           varchar(500)    default null,
  primary key (dict_id),
  unique (dict_type)
);


insert into sys_dict_type values(1,  '鐢ㄦ埛鎬у埆', 'sys_user_sex',        '0', 'admin', current_timestamp, '', null, '鐢ㄦ埛鎬у埆鍒楄〃');
insert into sys_dict_type values(2,  '鑿滃崟鐘舵€?, 'sys_show_hide',       '0', 'admin', current_timestamp, '', null, '鑿滃崟鐘舵€佸垪琛?);
insert into sys_dict_type values(3,  '绯荤粺寮€鍏?, 'sys_normal_disable',  '0', 'admin', current_timestamp, '', null, '绯荤粺寮€鍏冲垪琛?);
insert into sys_dict_type values(4,  '浠诲姟鐘舵€?, 'sys_job_status',      '0', 'admin', current_timestamp, '', null, '浠诲姟鐘舵€佸垪琛?);
insert into sys_dict_type values(5,  '浠诲姟鍒嗙粍', 'sys_job_group',       '0', 'admin', current_timestamp, '', null, '浠诲姟鍒嗙粍鍒楄〃');
insert into sys_dict_type values(6,  '绯荤粺鏄惁', 'sys_yes_no',          '0', 'admin', current_timestamp, '', null, '绯荤粺鏄惁鍒楄〃');
insert into sys_dict_type values(7,  '閫氱煡绫诲瀷', 'sys_notice_type',     '0', 'admin', current_timestamp, '', null, '閫氱煡绫诲瀷鍒楄〃');
insert into sys_dict_type values(8,  '閫氱煡鐘舵€?, 'sys_notice_status',   '0', 'admin', current_timestamp, '', null, '閫氱煡鐘舵€佸垪琛?);
insert into sys_dict_type values(9,  '鎿嶄綔绫诲瀷', 'sys_oper_type',       '0', 'admin', current_timestamp, '', null, '鎿嶄綔绫诲瀷鍒楄〃');
insert into sys_dict_type values(10, '绯荤粺鐘舵€?, 'sys_common_status',   '0', 'admin', current_timestamp, '', null, '鐧诲綍鐘舵€佸垪琛?);


-- ----------------------------
-- 12銆佸瓧鍏告暟鎹〃
-- ----------------------------
drop table if exists sys_dict_data;
create table sys_dict_data (
  dict_code bigserial not null,
  dict_sort        integer          default 0,
  dict_label       varchar(100)    default '',
  dict_value       varchar(100)    default '',
  dict_type        varchar(100)    default '',
  css_class        varchar(100)    default null,
  list_class       varchar(100)    default null,
  is_default       varchar(1)         default 'N',
  status           varchar(1)         default '0',
  create_by        varchar(64)     default '',
  create_time      timestamp,
  update_by        varchar(64)     default '',
  update_time      timestamp,
  remark           varchar(500)    default null,
  primary key (dict_code)
);


insert into sys_dict_data values(1,  1,  '鐢?,       '0',       'sys_user_sex',        '',   '',        'Y', '0', 'admin', current_timestamp, '', null, '鎬у埆鐢?);
insert into sys_dict_data values(2,  2,  '濂?,       '1',       'sys_user_sex',        '',   '',        'N', '0', 'admin', current_timestamp, '', null, '鎬у埆濂?);
insert into sys_dict_data values(3,  3,  '鏈煡',     '2',       'sys_user_sex',        '',   '',        'N', '0', 'admin', current_timestamp, '', null, '鎬у埆鏈煡');
insert into sys_dict_data values(4,  1,  '鏄剧ず',     '0',       'sys_show_hide',       '',   'primary', 'Y', '0', 'admin', current_timestamp, '', null, '鏄剧ず鑿滃崟');
insert into sys_dict_data values(5,  2,  '闅愯棌',     '1',       'sys_show_hide',       '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '闅愯棌鑿滃崟');
insert into sys_dict_data values(6,  1,  '姝ｅ父',     '0',       'sys_normal_disable',  '',   'primary', 'Y', '0', 'admin', current_timestamp, '', null, '姝ｅ父鐘舵€?);
insert into sys_dict_data values(7,  2,  '鍋滅敤',     '1',       'sys_normal_disable',  '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '鍋滅敤鐘舵€?);
insert into sys_dict_data values(8,  1,  '姝ｅ父',     '0',       'sys_job_status',      '',   'primary', 'Y', '0', 'admin', current_timestamp, '', null, '姝ｅ父鐘舵€?);
insert into sys_dict_data values(9,  2,  '鏆傚仠',     '1',       'sys_job_status',      '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '鍋滅敤鐘舵€?);
insert into sys_dict_data values(10, 1,  '榛樿',     'DEFAULT', 'sys_job_group',       '',   '',        'Y', '0', 'admin', current_timestamp, '', null, '榛樿鍒嗙粍');
insert into sys_dict_data values(11, 2,  '绯荤粺',     'SYSTEM',  'sys_job_group',       '',   '',        'N', '0', 'admin', current_timestamp, '', null, '绯荤粺鍒嗙粍');
insert into sys_dict_data values(12, 1,  '鏄?,       'Y',       'sys_yes_no',          '',   'primary', 'Y', '0', 'admin', current_timestamp, '', null, '绯荤粺榛樿鏄?);
insert into sys_dict_data values(13, 2,  '鍚?,       'N',       'sys_yes_no',          '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '绯荤粺榛樿鍚?);
insert into sys_dict_data values(14, 1,  '閫氱煡',     '1',       'sys_notice_type',     '',   'warning', 'Y', '0', 'admin', current_timestamp, '', null, '閫氱煡');
insert into sys_dict_data values(15, 2,  '鍏憡',     '2',       'sys_notice_type',     '',   'success', 'N', '0', 'admin', current_timestamp, '', null, '鍏憡');
insert into sys_dict_data values(16, 1,  '姝ｅ父',     '0',       'sys_notice_status',   '',   'primary', 'Y', '0', 'admin', current_timestamp, '', null, '姝ｅ父鐘舵€?);
insert into sys_dict_data values(17, 2,  '鍏抽棴',     '1',       'sys_notice_status',   '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '鍏抽棴鐘舵€?);
insert into sys_dict_data values(18, 99, '鍏朵粬',     '0',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', current_timestamp, '', null, '鍏朵粬鎿嶄綔');
insert into sys_dict_data values(19, 1,  '鏂板',     '1',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', current_timestamp, '', null, '鏂板鎿嶄綔');
insert into sys_dict_data values(20, 2,  '淇敼',     '2',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', current_timestamp, '', null, '淇敼鎿嶄綔');
insert into sys_dict_data values(21, 3,  '鍒犻櫎',     '3',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '鍒犻櫎鎿嶄綔');
insert into sys_dict_data values(22, 4,  '鎺堟潈',     '4',       'sys_oper_type',       '',   'primary', 'N', '0', 'admin', current_timestamp, '', null, '鎺堟潈鎿嶄綔');
insert into sys_dict_data values(23, 5,  '瀵煎嚭',     '5',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', current_timestamp, '', null, '瀵煎嚭鎿嶄綔');
insert into sys_dict_data values(24, 6,  '瀵煎叆',     '6',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', current_timestamp, '', null, '瀵煎叆鎿嶄綔');
insert into sys_dict_data values(25, 7,  '寮洪€€',     '7',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '寮洪€€鎿嶄綔');
insert into sys_dict_data values(26, 8,  '鐢熸垚浠ｇ爜', '8',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', current_timestamp, '', null, '鐢熸垚鎿嶄綔');
insert into sys_dict_data values(27, 9,  '娓呯┖鏁版嵁', '9',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '娓呯┖鎿嶄綔');
insert into sys_dict_data values(28, 1,  '鎴愬姛',     '0',       'sys_common_status',   '',   'primary', 'N', '0', 'admin', current_timestamp, '', null, '姝ｅ父鐘舵€?);
insert into sys_dict_data values(29, 2,  '澶辫触',     '1',       'sys_common_status',   '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '鍋滅敤鐘舵€?);


-- ----------------------------
-- 13銆佸弬鏁伴厤缃〃
-- ----------------------------
drop table if exists sys_config;
create table sys_config (
  config_id serial not null,
  config_name       varchar(100)    default '',
  config_key        varchar(100)    default '',
  config_value      varchar(500)    default '',
  config_type       varchar(1)         default 'N',
  create_by         varchar(64)     default '',
  create_time       timestamp,
  update_by         varchar(64)     default '',
  update_time       timestamp,
  remark            varchar(500)    default null,
  primary key (config_id)
);


insert into sys_config values(1, '涓绘鏋堕〉-榛樿鐨偆鏍峰紡鍚嶇О',     'sys.index.skinName',               'skin-blue',     'Y', 'admin', current_timestamp, '', null, '钃濊壊 skin-blue銆佺豢鑹?skin-green銆佺传鑹?skin-purple銆佺孩鑹?skin-red銆侀粍鑹?skin-yellow' );
insert into sys_config values(2, '鐢ㄦ埛绠＄悊-璐﹀彿鍒濆瀵嗙爜',         'sys.user.initPassword',            '123456',        'Y', 'admin', current_timestamp, '', null, '鍒濆鍖栧瘑鐮?123456' );
insert into sys_config values(3, '涓绘鏋堕〉-渚ц竟鏍忎富棰?,           'sys.index.sideTheme',              'theme-dark',    'Y', 'admin', current_timestamp, '', null, '娣辫壊涓婚theme-dark锛屾祬鑹蹭富棰榯heme-light' );
insert into sys_config values(4, '璐﹀彿鑷姪-楠岃瘉鐮佸紑鍏?,           'sys.account.captchaEnabled',       'true',          'Y', 'admin', current_timestamp, '', null, '鏄惁寮€鍚獙璇佺爜鍔熻兘锛坱rue寮€鍚紝false鍏抽棴锛?);
insert into sys_config values(5, '璐﹀彿鑷姪-鏄惁寮€鍚敤鎴锋敞鍐屽姛鑳?, 'sys.account.registerUser',         'false',         'Y', 'admin', current_timestamp, '', null, '鏄惁寮€鍚敞鍐岀敤鎴峰姛鑳斤紙true寮€鍚紝false鍏抽棴锛?);
insert into sys_config values(6, '鐢ㄦ埛鐧诲綍-榛戝悕鍗曞垪琛?,           'sys.login.blackIPList',            '',              'Y', 'admin', current_timestamp, '', null, '璁剧疆鐧诲綍IP榛戝悕鍗曢檺鍒讹紝澶氫釜鍖归厤椤逛互;鍒嗛殧锛屾敮鎸佸尮閰嶏紙*閫氶厤銆佺綉娈碉級');
insert into sys_config values(7, '鐢ㄦ埛绠＄悊-鍒濆瀵嗙爜淇敼绛栫暐',     'sys.account.initPasswordModify',   '1',             'Y', 'admin', current_timestamp, '', null, '0锛氬垵濮嬪瘑鐮佷慨鏀圭瓥鐣ュ叧闂紝娌℃湁浠讳綍鎻愮ず锛?锛氭彁閱掔敤鎴凤紝濡傛灉鏈慨鏀瑰垵濮嬪瘑鐮侊紝鍒欏湪鐧诲綍鏃跺氨浼氭彁閱掍慨鏀瑰瘑鐮佸璇濇');
insert into sys_config values(8, '鐢ㄦ埛绠＄悊-璐﹀彿瀵嗙爜鏇存柊鍛ㄦ湡',     'sys.account.passwordValidateDays', '0',             'Y', 'admin', current_timestamp, '', null, '瀵嗙爜鏇存柊鍛ㄦ湡锛堝～鍐欐暟瀛楋紝鏁版嵁鍒濆鍖栧€间负0涓嶉檺鍒讹紝鑻ヤ慨鏀瑰繀椤讳负澶т簬0灏忎簬365鐨勬鏁存暟锛夛紝濡傛灉瓒呰繃杩欎釜鍛ㄦ湡鐧诲綍绯荤粺鏃讹紝鍒欏湪鐧诲綍鏃跺氨浼氭彁閱掍慨鏀瑰瘑鐮佸璇濇');
insert into sys_config values(9, '鐢ㄦ埛绠＄悊-瀵嗙爜瀛楃鑼冨洿',         'sys.account.chrtype',              '0',             'Y', 'admin', current_timestamp, '', null, '榛樿浠绘剰瀛楃鑼冨洿锛?浠绘剰锛堝瘑鐮佸彲浠ヨ緭鍏ヤ换鎰忓瓧绗︼級锛?鏁板瓧锛堝瘑鐮佸彧鑳戒负0-9鏁板瓧锛夛紝2鑻辨枃瀛楁瘝锛堝瘑鐮佸彧鑳戒负a-z鍜孉-Z瀛楁瘝锛夛紝3瀛楁瘝鍜屾暟瀛楋紙瀵嗙爜蹇呴』鍖呭惈瀛楁瘝锛屾暟瀛楋級,4瀛楁瘝鏁板瓧鍜岀壒娈婂瓧绗︼紙鐩墠鏀寔鐨勭壒娈婂瓧绗﹀寘鎷細~!@#$%^&*()-=_+锛?);


-- ----------------------------
-- 14銆佺郴缁熻闂褰?
-- ----------------------------
drop table if exists sys_logininfor;
create table sys_logininfor (
  info_id bigserial not null,
  user_name      varchar(50)    default '',
  ipaddr         varchar(128)   default '',
  login_location varchar(255)   default '',
  browser        varchar(50)    default '',
  os             varchar(50)    default '',
  status         varchar(1)        default '0',
  msg            varchar(255)   default '',
  login_time     timestamp,
  primary key (info_id)
);
create index idx_sys_logininfor_s on sys_logininfor (status);
create index idx_sys_logininfor_lt on sys_logininfor (login_time);



-- ----------------------------
-- 15銆佸畾鏃朵换鍔¤皟搴﹁〃
-- ----------------------------
drop table if exists sys_job;
create table sys_job (
  job_id bigserial not null,
  job_name            varchar(64)   default '',
  job_group           varchar(64)   default 'DEFAULT',
  invoke_target       varchar(500)  not null,
  cron_expression     varchar(255)  default '',
  misfire_policy      varchar(20)   default '3',
  concurrent          varchar(1)       default '1',
  status              varchar(1)       default '0',
  create_by           varchar(64)   default '',
  create_time         timestamp,
  update_by           varchar(64)   default '',
  update_time         timestamp,
  remark              varchar(500)  default '',
  primary key (job_id, job_name, job_group)
);


insert into sys_job values(1, '绯荤粺榛樿锛堟棤鍙傦級', 'DEFAULT', 'ryTask.ryNoParams',        '0/10 * * * * ?', '3', '1', '1', 'admin', current_timestamp, '', null, '');
insert into sys_job values(2, '绯荤粺榛樿锛堟湁鍙傦級', 'DEFAULT', 'ryTask.ryParams(''ry'')',  '0/15 * * * * ?', '3', '1', '1', 'admin', current_timestamp, '', null, '');
insert into sys_job values(3, '绯荤粺榛樿锛堝鍙傦級', 'DEFAULT', 'ryTask.ryMultipleParams(''ry'', true, 2000L, 316.50D, 100)',  '0/20 * * * * ?', '3', '1', '1', 'admin', current_timestamp, '', null, '');


-- ----------------------------
-- 16銆佸畾鏃朵换鍔¤皟搴︽棩蹇楄〃
-- ----------------------------
drop table if exists sys_job_log;
create table sys_job_log (
  job_log_id bigserial not null,
  job_name            varchar(64)    not null,
  job_group           varchar(64)    not null,
  invoke_target       varchar(500)   not null,
  job_message         varchar(500),
  status              varchar(1)        default '0',
  exception_info      varchar(2000)  default '',
  start_time          timestamp,
  end_time            timestamp,
  create_time         timestamp,
  primary key (job_log_id)
);



-- ----------------------------
-- 17銆侀€氱煡鍏憡琛?
-- ----------------------------
drop table if exists sys_notice;
create table sys_notice (
  notice_id serial not null,
  notice_title      varchar(50)     not null,
  notice_type       varchar(1)         not null,
  notice_content    text        default null,
  status            varchar(1)         default '0',
  create_by         varchar(64)     default '',
  create_time       timestamp,
  update_by         varchar(64)     default '',
  update_time       timestamp,
  remark            varchar(255)    default null,
  primary key (notice_id)
);


-- ----------------------------
-- 鍒濆鍖?鍏憡淇℃伅琛ㄦ暟鎹?
-- ----------------------------
insert into sys_notice values('1', '娓╅Θ鎻愰啋锛?018-07-01 鑻ヤ緷鏂扮増鏈彂甯冨暒', '2', '鏂扮増鏈唴瀹?, '0', 'admin', current_timestamp, '', null, '绠＄悊鍛?);
insert into sys_notice values('2', '缁存姢閫氱煡锛?018-07-01 鑻ヤ緷绯荤粺鍑屾櫒缁存姢', '1', '缁存姢鍐呭',   '0', 'admin', current_timestamp, '', null, '绠＄悊鍛?);
insert into sys_notice values('3', '鑻ヤ緷寮€婧愭鏋朵粙缁?, '1', '<p><span style=\"color: rgb(230, 0, 0);\">椤圭洰浠嬬粛</span></p><p><font color=\"#333333\">RuoYi寮€婧愰」鐩槸涓轰紒涓氱敤鎴峰畾鍒剁殑鍚庡彴鑴氭墜鏋舵鏋讹紝涓轰紒涓氭墦閫犵殑涓€绔欏紡瑙ｅ喅鏂规锛岄檷浣庝紒涓氬紑鍙戞垚鏈紝鎻愬崌寮€鍙戞晥鐜囥€備富瑕佸寘鎷敤鎴风鐞嗐€佽鑹茬鐞嗐€侀儴闂ㄧ鐞嗐€佽彍鍗曠鐞嗐€佸弬鏁扮鐞嗐€佸瓧鍏哥鐞嗐€?/font><span style=\"color: rgb(51, 51, 51);\">宀椾綅绠＄悊</span><span style=\"color: rgb(51, 51, 51);\">銆佸畾鏃朵换鍔?/span><span style=\"color: rgb(51, 51, 51);\">銆?/span><span style=\"color: rgb(51, 51, 51);\">鏈嶅姟鐩戞帶銆佺櫥褰曟棩蹇椼€佹搷浣滄棩蹇椼€佷唬鐮佺敓鎴愮瓑鍔熻兘銆傚叾涓紝杩樻敮鎸佸鏁版嵁婧愩€佹暟鎹潈闄愩€佸浗闄呭寲銆丷edis缂撳瓨銆丏ocker閮ㄧ讲銆佹粦鍔ㄩ獙璇佺爜銆佺涓夋柟璁よ瘉鐧诲綍銆佸垎甯冨紡浜嬪姟銆?/span><font color=\"#333333\">鍒嗗竷寮忔枃浠跺瓨鍌?/font><span style=\"color: rgb(51, 51, 51);\">銆佸垎搴撳垎琛ㄥ鐞嗙瓑鎶€鏈壒鐐广€?/span></p><p><img src=\"https://foruda.gitee.com/images/1773931848342439032/a4d22313_1815095.png\" style=\"width: 64px;\"><br></p><p><span style=\"color: rgb(230, 0, 0);\">瀹樼綉鍙婃紨绀?/span></p><p><span style=\"color: rgb(51, 51, 51);\">鑻ヤ緷瀹樼綉鍦板潃锛?nbsp;</span><a href=\"http://ruoyi.vip\" target=\"_blank\">http://ruoyi.vip</a><a href=\"http://ruoyi.vip\" target=\"_blank\"></a></p><p><span style=\"color: rgb(51, 51, 51);\">鑻ヤ緷鏂囨。鍦板潃锛?nbsp;</span><a href=\"http://doc.ruoyi.vip\" target=\"_blank\">http://doc.ruoyi.vip</a><br></p><p><span style=\"color: rgb(51, 51, 51);\">婕旂ず鍦板潃銆愪笉鍒嗙鐗堛€戯細&nbsp;</span><a href=\"http://demo.ruoyi.vip\" target=\"_blank\">http://demo.ruoyi.vip</a></p><p><span style=\"color: rgb(51, 51, 51);\">婕旂ず鍦板潃銆愬垎绂荤増鏈€戯細&nbsp;</span><a href=\"http://vue.ruoyi.vip\" target=\"_blank\">http://vue.ruoyi.vip</a></p><p><span style=\"color: rgb(51, 51, 51);\">婕旂ず鍦板潃銆愬井鏈嶅姟鐗堛€戯細&nbsp;</span><a href=\"http://cloud.ruoyi.vip\" target=\"_blank\">http://cloud.ruoyi.vip</a></p><p><span style=\"color: rgb(51, 51, 51);\">婕旂ず鍦板潃銆愮Щ鍔ㄧ鐗堛€戯細&nbsp;</span><a href=\"http://h5.ruoyi.vip\" target=\"_blank\">http://h5.ruoyi.vip</a></p><p><br style=\"color: rgb(48, 49, 51); font-family: &quot;Helvetica Neue&quot;, Helvetica, Arial, sans-serif; font-size: 12px;\"></p>', '0', 'admin', current_timestamp, '', null, '绠＄悊鍛?);


-- ----------------------------
-- 18銆佸叕鍛婂凡璇昏褰曡〃
-- ----------------------------
drop table if exists sys_notice_read;
create table sys_notice_read (
  read_id bigserial not null,
  notice_id        integer           not null,
  user_id          bigint       not null,
  read_time        timestamp         not null,
  primary key (read_id),
  constraint uk_user_notice unique (user_id, notice_id)
);



-- ----------------------------
-- 19銆佷唬鐮佺敓鎴愪笟鍔¤〃
-- ----------------------------
drop table if exists gen_table;
create table gen_table (
  table_id bigserial not null,
  table_name        varchar(200)    default '',
  table_comment     varchar(500)    default '',
  sub_table_name    varchar(64)     default null,
  sub_table_fk_name varchar(64)     default null,
  class_name        varchar(100)    default '',
  tpl_category      varchar(200)    default 'crud',
  tpl_web_type      varchar(30)     default '',
  package_name      varchar(100),
  module_name       varchar(30),
  business_name     varchar(30),
  function_name     varchar(50),
  function_author   varchar(50),
  form_col_num      integer          default 1,
  gen_type          varchar(1)         default '0',
  gen_path          varchar(200)    default '/',
  options           varchar(1000),
  create_by         varchar(64)     default '',
  create_time 	    timestamp,
  update_by         varchar(64)     default '',
  update_time       timestamp,
  remark            varchar(500)    default null,
  primary key (table_id)
);



-- ----------------------------
-- 20銆佷唬鐮佺敓鎴愪笟鍔¤〃瀛楁
-- ----------------------------
drop table if exists gen_table_column;
create table gen_table_column (
  column_id bigserial not null,
  table_id          bigint,
  column_name       varchar(200),
  column_comment    varchar(500),
  column_type       varchar(100),
  java_type         varchar(500),
  java_field        varchar(200),
  is_pk             varchar(1),
  is_increment      varchar(1),
  is_required       varchar(1),
  is_insert         varchar(1),
  is_edit           varchar(1),
  is_list           varchar(1),
  is_query          varchar(1),
  query_type        varchar(200)    default 'EQ',
  html_type         varchar(200),
  dict_type         varchar(200)    default '',
  sort              integer,
  create_by         varchar(64)     default '',
  create_time 	    timestamp,
  update_by         varchar(64)     default '',
  update_time       timestamp,
  primary key (column_id)
);


-- Reset PostgreSQL sequences after fixed-id seed data.
select setval(pg_get_serial_sequence('sys_dept', 'dept_id'), coalesce((select max(dept_id) from sys_dept), 1), (select count(*) > 0 from sys_dept));
select setval(pg_get_serial_sequence('sys_user', 'user_id'), coalesce((select max(user_id) from sys_user), 1), (select count(*) > 0 from sys_user));
select setval(pg_get_serial_sequence('sys_post', 'post_id'), coalesce((select max(post_id) from sys_post), 1), (select count(*) > 0 from sys_post));
select setval(pg_get_serial_sequence('sys_role', 'role_id'), coalesce((select max(role_id) from sys_role), 1), (select count(*) > 0 from sys_role));
select setval(pg_get_serial_sequence('sys_menu', 'menu_id'), coalesce((select max(menu_id) from sys_menu), 1), (select count(*) > 0 from sys_menu));
select setval(pg_get_serial_sequence('sys_oper_log', 'oper_id'), coalesce((select max(oper_id) from sys_oper_log), 1), (select count(*) > 0 from sys_oper_log));
select setval(pg_get_serial_sequence('sys_dict_type', 'dict_id'), coalesce((select max(dict_id) from sys_dict_type), 1), (select count(*) > 0 from sys_dict_type));
select setval(pg_get_serial_sequence('sys_dict_data', 'dict_code'), coalesce((select max(dict_code) from sys_dict_data), 1), (select count(*) > 0 from sys_dict_data));
select setval(pg_get_serial_sequence('sys_config', 'config_id'), coalesce((select max(config_id) from sys_config), 1), (select count(*) > 0 from sys_config));
select setval(pg_get_serial_sequence('sys_logininfor', 'info_id'), coalesce((select max(info_id) from sys_logininfor), 1), (select count(*) > 0 from sys_logininfor));
select setval(pg_get_serial_sequence('sys_job', 'job_id'), coalesce((select max(job_id) from sys_job), 1), (select count(*) > 0 from sys_job));
select setval(pg_get_serial_sequence('sys_job_log', 'job_log_id'), coalesce((select max(job_log_id) from sys_job_log), 1), (select count(*) > 0 from sys_job_log));
select setval(pg_get_serial_sequence('sys_notice', 'notice_id'), coalesce((select max(notice_id) from sys_notice), 1), (select count(*) > 0 from sys_notice));
select setval(pg_get_serial_sequence('sys_notice_read', 'read_id'), coalesce((select max(read_id) from sys_notice_read), 1), (select count(*) > 0 from sys_notice_read));
select setval(pg_get_serial_sequence('gen_table', 'table_id'), coalesce((select max(table_id) from gen_table), 1), (select count(*) > 0 from gen_table));
select setval(pg_get_serial_sequence('gen_table_column', 'column_id'), coalesce((select max(column_id) from gen_table_column), 1), (select count(*) > 0 from gen_table_column));


-- ============================================================
-- Source: sql/postgresql/quartz.sql
-- ============================================================

-- Quartz tables for PostgreSQL
-- Generated from sql/quartz.sql for PostgreSQL.
-- Keep the upstream MySQL script unchanged for reference.

DROP TABLE IF EXISTS QRTZ_FIRED_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_PAUSED_TRIGGER_GRPS;
DROP TABLE IF EXISTS QRTZ_SCHEDULER_STATE;
DROP TABLE IF EXISTS QRTZ_LOCKS;
DROP TABLE IF EXISTS QRTZ_SIMPLE_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_SIMPROP_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_CRON_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_BLOB_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_JOB_DETAILS;
DROP TABLE IF EXISTS QRTZ_CALENDARS;

-- ----------------------------
-- 1、存储每一个已配置的 jobDetail 的详细信息
-- ----------------------------
create table QRTZ_JOB_DETAILS (
    sched_name           varchar(120)    not null,
    job_name             varchar(200)    not null,
    job_group            varchar(200)    not null,
    description          varchar(250)    null,
    job_class_name       varchar(250)    not null,
    is_durable           varchar(1)      not null,
    is_nonconcurrent     varchar(1)      not null,
    is_update_data       varchar(1)      not null,
    requests_recovery    varchar(1)      not null,
    job_data             bytea            null,
    primary key (sched_name, job_name, job_group)
);


-- ----------------------------
-- 2、 存储已配置的 Trigger 的信息
-- ----------------------------
create table QRTZ_TRIGGERS (
    sched_name           varchar(120)    not null,
    trigger_name         varchar(200)    not null,
    trigger_group        varchar(200)    not null,
    job_name             varchar(200)    not null,
    job_group            varchar(200)    not null,
    description          varchar(250)    null,
    next_fire_time       bigint      null,
    prev_fire_time       bigint      null,
    priority             integer         null,
    trigger_state        varchar(16)     not null,
    trigger_type         varchar(8)      not null,
    start_time           bigint      not null,
    end_time             bigint      null,
    calendar_name        varchar(200)    null,
    misfire_instr        smallint     null,
    job_data             bytea            null,
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, job_name, job_group) references QRTZ_JOB_DETAILS(sched_name, job_name, job_group)
);


-- ----------------------------
-- 3、 存储简单的 Trigger，包括重复次数，间隔，以及已触发的次数
-- ----------------------------
create table QRTZ_SIMPLE_TRIGGERS (
    sched_name           varchar(120)    not null,
    trigger_name         varchar(200)    not null,
    trigger_group        varchar(200)    not null,
    repeat_count         bigint       not null,
    repeat_interval      bigint      not null,
    times_triggered      bigint      not null,
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
);


-- ----------------------------
-- 4、 存储 Cron Trigger，包括 Cron 表达式和时区信息
-- ----------------------------
create table QRTZ_CRON_TRIGGERS (
    sched_name           varchar(120)    not null,
    trigger_name         varchar(200)    not null,
    trigger_group        varchar(200)    not null,
    cron_expression      varchar(200)    not null,
    time_zone_id         varchar(80),
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
);


-- ----------------------------
-- 5、 Trigger 作为 Blob 类型存储(用于 Quartz 用户用 JDBC 创建他们自己定制的 Trigger 类型，JobStore 并不知道如何存储实例的时候)
-- ----------------------------
create table QRTZ_BLOB_TRIGGERS (
    sched_name           varchar(120)    not null,
    trigger_name         varchar(200)    not null,
    trigger_group        varchar(200)    not null,
    blob_data            bytea            null,
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
);


-- ----------------------------
-- 6、 以 Blob 类型存储存放日历信息， quartz可配置一个日历来指定一个时间范围
-- ----------------------------
create table QRTZ_CALENDARS (
    sched_name           varchar(120)    not null,
    calendar_name        varchar(200)    not null,
    calendar             bytea            not null,
    primary key (sched_name, calendar_name)
);


-- ----------------------------
-- 7、 存储已暂停的 Trigger 组的信息
-- ----------------------------
create table QRTZ_PAUSED_TRIGGER_GRPS (
    sched_name           varchar(120)    not null,
    trigger_group        varchar(200)    not null,
    primary key (sched_name, trigger_group)
);


-- ----------------------------
-- 8、 存储与已触发的 Trigger 相关的状态信息，以及相联 Job 的执行信息
-- ----------------------------
create table QRTZ_FIRED_TRIGGERS (
    sched_name           varchar(120)    not null,
    entry_id             varchar(95)     not null,
    trigger_name         varchar(200)    not null,
    trigger_group        varchar(200)    not null,
    instance_name        varchar(200)    not null,
    fired_time           bigint      not null,
    sched_time           bigint      not null,
    priority             integer         not null,
    state                varchar(16)     not null,
    job_name             varchar(200)    null,
    job_group            varchar(200)    null,
    is_nonconcurrent     varchar(1)      null,
    requests_recovery    varchar(1)      null,
    primary key (sched_name, entry_id)
);


-- ----------------------------
-- 9、 存储少量的有关 Scheduler 的状态信息，假如是用于集群中，可以看到其他的 Scheduler 实例
-- ----------------------------
create table QRTZ_SCHEDULER_STATE (
    sched_name           varchar(120)    not null,
    instance_name        varchar(200)    not null,
    last_checkin_time    bigint      not null,
    checkin_interval     bigint      not null,
    primary key (sched_name, instance_name)
);


-- ----------------------------
-- 10、 存储程序的悲观锁的信息(假如使用了悲观锁)
-- ----------------------------
create table QRTZ_LOCKS (
    sched_name           varchar(120)    not null,
    lock_name            varchar(40)     not null,
    primary key (sched_name, lock_name)
);


-- ----------------------------
-- 11、 Quartz集群实现同步机制的行锁表
-- ----------------------------
create table QRTZ_SIMPROP_TRIGGERS (
    sched_name           varchar(120)    not null,
    trigger_name         varchar(200)    not null,
    trigger_group        varchar(200)    not null,
    str_prop_1           varchar(512)    null,
    str_prop_2           varchar(512)    null,
    str_prop_3           varchar(512)    null,
    int_prop_1           integer             null,
    int_prop_2           integer             null,
    long_prop_1          bigint          null,
    long_prop_2          bigint          null,
    dec_prop_1           numeric(13,4)   null,
    dec_prop_2           numeric(13,4)   null,
    bool_prop_1          varchar(1)      null,
    bool_prop_2          varchar(1)      null,
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
);


-- ============================================================
-- Source: sql/postgresql/00_extensions.sql
-- ============================================================

-- PostgreSQL optional extensions for mining platform.
-- PostGIS is reserved for later spatial layer and polygon geometry use.

do $$
begin
    if exists (select 1 from pg_available_extensions where name = 'postgis') then
        create extension if not exists postgis;
    else
        raise notice 'PostGIS extension is not installed on this PostgreSQL instance; skip it for now.';
    end if;
end
$$;


-- ============================================================
-- Source: sql/postgresql/01_mining_schema.sql
-- ============================================================

-- Mining platform business schema for PostgreSQL.
-- Run after RuoYi sys_* and qrtz_* tables have been initialized.

create table if not exists mining_scenario (
    id bigserial primary key,
    scene_code varchar(64) not null unique,
    scene_name varchar(128) not null,
    dashboard_route varchar(255),
    status char(1) not null default '0',
    sort integer not null default 0,
    remark varchar(500),
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone
);

create table if not exists mining_file_record (
    id bigserial primary key,
    biz_type varchar(64) not null,
    biz_id bigint,
    original_name varchar(255) not null,
    storage_type varchar(32) not null default 'MINIO',
    bucket_name varchar(128) not null,
    object_key varchar(512) not null,
    file_size bigint not null default 0,
    file_ext varchar(32),
    mime_type varchar(128),
    checksum varchar(128),
    upload_status varchar(32) not null default 'UPLOADED',
    fail_reason varchar(1000),
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone,
    remark varchar(500),
    constraint uk_mining_file_object unique (bucket_name, object_key)
);

create index if not exists idx_mining_file_record_biz on mining_file_record (biz_type, biz_id);
create index if not exists idx_mining_file_record_checksum on mining_file_record (checksum);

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

create table if not exists mining_dataset (
    id bigserial primary key,
    dataset_name varchar(128) not null,
    scene_code varchar(64),
    data_type varchar(64),
    dataset_scene_id bigint,
    data_type_source varchar(16) not null default 'AUTO',
    storage_location varchar(512),
    api_url varchar(512),
    region_extent jsonb,
    time_start timestamp without time zone,
    time_end timestamp without time zone,
    owner varchar(64),
    status varchar(32) not null default 'DISABLED',
    current_version_id bigint,
    call_config jsonb,
    tags varchar(512),
    description varchar(1000),
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone,
    constraint fk_mining_dataset_scene foreign key (scene_code) references mining_scenario (scene_code),
    constraint fk_mining_dataset_custom_scene foreign key (dataset_scene_id) references mining_dataset_scene (id)
);

create index if not exists idx_mining_dataset_scene on mining_dataset (scene_code);
create index if not exists idx_mining_dataset_status on mining_dataset (status);
create index if not exists idx_mining_dataset_data_type on mining_dataset (data_type);

create table if not exists mining_dataset_version (
    id bigserial primary key,
    dataset_id bigint not null,
    version_no varchar(64) not null,
    file_record_id bigint,
    checksum varchar(128),
    status varchar(32) not null default 'PENDING',
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone default current_timestamp,
    remark varchar(500),
    constraint uk_mining_dataset_version unique (dataset_id, version_no),
    constraint fk_mining_dataset_version_dataset foreign key (dataset_id) references mining_dataset (id)
);

create table if not exists mining_dataset_parse_result (
    id bigserial primary key,
    dataset_id bigint not null,
    version_id bigint not null,
    field_schema jsonb,
    spatial_extent jsonb,
    time_range jsonb,
    preview_file_id bigint,
    report_json jsonb,
    status varchar(32) not null default 'PENDING',
    fail_reason varchar(1000),
    created_time timestamp without time zone default current_timestamp,
    updated_time timestamp without time zone,
    constraint fk_mining_dataset_parse_dataset foreign key (dataset_id) references mining_dataset (id),
    constraint fk_mining_dataset_parse_version foreign key (version_id) references mining_dataset_version (id)
);

create table if not exists mining_dataset_call_record (
    id bigserial primary key,
    dataset_id bigint not null,
    model_id bigint,
    caller_id bigint,
    call_module varchar(64),
    status varchar(32) not null,
    fail_reason varchar(1000),
    created_time timestamp without time zone default current_timestamp,
    constraint fk_mining_dataset_call_dataset foreign key (dataset_id) references mining_dataset (id)
);

create table if not exists mining_model (
    id bigserial primary key,
    model_name varchar(128) not null,
    dataset_scene_id bigint,
    model_type varchar(64),
    owner varchar(64),
    status varchar(32) not null default 'DISABLED',
    deploy_status varchar(32),
    service_url varchar(512),
    api_url varchar(512),
    visibility varchar(32) not null default 'PUBLIC',
    current_version_id bigint,
    description varchar(1000),
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone,
    constraint fk_mining_model_dataset_scene foreign key (dataset_scene_id) references mining_dataset_scene (id)
);

create index if not exists idx_mining_model_status on mining_model (status);
create index if not exists idx_mining_model_dataset_scene on mining_model (dataset_scene_id);

create table if not exists mining_model_version (
    id bigserial primary key,
    model_id bigint not null,
    version_no varchar(64) not null,
    package_file_id bigint,
    manifest_json jsonb,
    update_desc varchar(1000),
    status varchar(32) not null default 'PENDING',
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    constraint uk_mining_model_version unique (model_id, version_no),
    constraint fk_mining_model_version_model foreign key (model_id) references mining_model (id)
);

create table if not exists mining_model_image (
    id bigserial primary key,
    model_id bigint not null,
    version_id bigint not null,
    registry varchar(255) not null,
    project varchar(128) not null,
    image_name varchar(255) not null,
    tag varchar(128) not null,
    digest varchar(255),
    port integer,
    health_check_path varchar(255),
    predict_path varchar(255),
    predict_method varchar(10) not null default 'POST',
    predict_headers text,
    startup_command varchar(512),
    scan_status varchar(64),
    scan_risk_level varchar(32),
    status varchar(32) not null default 'PENDING',
    validate_time timestamp without time zone,
    fail_reason varchar(1000),
    created_time timestamp without time zone default current_timestamp,
    updated_time timestamp without time zone,
    constraint uk_mining_model_image unique (registry, project, image_name, tag),
    constraint fk_mining_model_image_model foreign key (model_id) references mining_model (id),
    constraint fk_mining_model_image_version foreign key (version_id) references mining_model_version (id)
);

create index if not exists idx_mining_model_image_model on mining_model_image (model_id, version_id);
create index if not exists idx_mining_model_image_status on mining_model_image (status);

create table if not exists mining_model_deploy (
    id bigserial primary key,
    model_id bigint not null,
    version_id bigint not null,
    image_id bigint not null,
    target_type varchar(32) not null,
    target_name varchar(128),
    namespace varchar(128),
    instance_id varchar(255),
    service_url varchar(512),
    api_url varchar(512),
    deploy_status varchar(32) not null default 'PENDING',
    health_status varchar(32),
    deploy_log text,
    fail_reason text,
    container_name varchar(128),
    host_port int,
    cpu_limit numeric(6,2),
    gpu_count int not null default 0,
    deployed_time timestamp without time zone,
    stopped_time timestamp without time zone,
    last_health_check_time timestamp without time zone,
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_time timestamp without time zone,
    constraint fk_mining_model_deploy_model foreign key (model_id) references mining_model (id),
    constraint fk_mining_model_deploy_version foreign key (version_id) references mining_model_version (id),
    constraint fk_mining_model_deploy_image foreign key (image_id) references mining_model_image (id)
);

create index if not exists idx_mining_model_deploy_model on mining_model_deploy (model_id, version_id);
create index if not exists idx_mining_model_deploy_status on mining_model_deploy (deploy_status, health_status);

create table if not exists mining_model_api_config (
    id bigserial primary key,
    model_id bigint not null,
    version_id bigint not null,
    service_base_url varchar(512),
    api_url varchar(512) not null,
    method varchar(16) not null default 'POST',
    auth_type varchar(64) not null default 'NONE',
    request_template jsonb,
    response_template jsonb,
    timeout_ms integer not null default 60000,
    retry_times integer not null default 1,
    status varchar(32) not null default 'DISABLED',
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone,
    constraint fk_mining_model_api_model foreign key (model_id) references mining_model (id),
    constraint fk_mining_model_api_version foreign key (version_id) references mining_model_version (id)
);

create table if not exists mining_model_io_template (
    id bigserial primary key,
    model_id bigint not null,
    version_id bigint not null,
    input_schema jsonb,
    output_schema jsonb,
    example_request jsonb,
    example_response jsonb,
    created_time timestamp without time zone default current_timestamp,
    updated_time timestamp without time zone,
    constraint fk_mining_model_io_model foreign key (model_id) references mining_model (id),
    constraint fk_mining_model_io_version foreign key (version_id) references mining_model_version (id)
);

create table if not exists mining_model_test_record (
    id bigserial primary key,
    model_id bigint not null,
    version_id bigint,
    dataset_id bigint,
    input_json jsonb,
    params_json jsonb,
    result_json jsonb,
    result_file_id bigint,
    status varchar(32) not null,
    duration_ms bigint,
    tested_by varchar(64),
    fail_reason varchar(1000),
    created_time timestamp without time zone default current_timestamp
);

create table if not exists mining_task (
    id bigserial primary key,
    task_no varchar(64) not null unique,
    task_type varchar(64) not null,
    biz_type varchar(64),
    biz_id bigint,
    status varchar(32) not null default 'PENDING',
    priority integer not null default 5,
    payload jsonb,
    result jsonb,
    fail_reason varchar(1000),
    retry_count integer not null default 0,
    max_retry_count integer not null default 3,
    stream_key varchar(128),
    stream_id varchar(128),
    worker_id varchar(128),
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    queued_time timestamp without time zone,
    started_time timestamp without time zone,
    finished_time timestamp without time zone,
    timeout_at timestamp without time zone,
    next_retry_time timestamp without time zone,
    updated_time timestamp without time zone,
    constraint ck_mining_task_retry check (retry_count >= 0 and max_retry_count >= 0)
);

create index if not exists idx_mining_task_status on mining_task (status, priority, created_time);
create index if not exists idx_mining_task_biz on mining_task (biz_type, biz_id);
create index if not exists idx_mining_task_stream on mining_task (stream_key, stream_id);

create table if not exists mining_harbor_config (
    id bigserial primary key,
    registry_url varchar(255) not null,
    username varchar(128) not null,
    auth_status varchar(32) not null,
    created_time timestamp without time zone default current_timestamp
);

create table if not exists mining_task_log (
    id bigserial primary key,
    task_id bigint not null,
    log_level varchar(16) not null default 'INFO',
    message text not null,
    created_time timestamp without time zone default current_timestamp,
    constraint fk_mining_task_log_task foreign key (task_id) references mining_task (id)
);

create index if not exists idx_mining_task_log_task on mining_task_log (task_id, created_time);

create table if not exists mining_agent_session (
    id bigserial primary key,
    scene_id bigint,
    user_id bigint,
    context_json jsonb,
    status varchar(32) not null default 'ACTIVE',
    created_time timestamp without time zone default current_timestamp,
    updated_time timestamp without time zone
);

create table if not exists mining_agent_message (
    id bigserial primary key,
    session_id bigint not null,
    role varchar(32) not null,
    content text not null,
    context_snapshot jsonb,
    created_time timestamp without time zone default current_timestamp,
    constraint fk_mining_agent_message_session foreign key (session_id) references mining_agent_session (id)
);

create index if not exists idx_mining_agent_message_session on mining_agent_message (session_id, created_time);


-- ============================================================
-- Source: sql/postgresql/02_mining_seed.sql
-- ============================================================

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
    (2003, '推理模型管理', 2000, 3, 'model', 'mining/model/index', '', 'MiningModel', 1, 0, 'C', '0', '0', 'mining:model:list', 'component', 'admin', current_timestamp, '', null, '推理模型资源库'),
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


-- ============================================================
-- Source: sql/postgresql/03_mining_schema_patch.sql
-- ============================================================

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


-- ============================================================
-- Source: sql/postgresql/04_mining_agent_patch.sql
-- ============================================================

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


-- ============================================================
-- Source: sql/postgresql/04_mining_build_task.sql
-- ============================================================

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


-- ============================================================
-- Source: sql/postgresql/05_mining_call_log_patch.sql
-- ============================================================

﻿-- ============================================================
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


-- ============================================================
-- Source: sql/postgresql/06_dataset_scene_migration.sql
-- ============================================================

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


-- ============================================================
-- Source: sql/postgresql/07_model_test_rename.sql
-- ============================================================

-- 将现有环境中的“模型测试”菜单更名为“模型试验场”。
-- 路由、组件和权限标识保持不变。
update sys_menu
set menu_name = '模型试验场',
    update_by = 'admin',
    update_time = current_timestamp
where menu_id = 2004
   or (path = 'model-test' and component = 'mining/model-test/index');


-- ============================================================
-- Source: sql/postgresql/08_dataset_v2_migration.sql
-- ============================================================

-- ============================================================
-- 数据集管理模块 v2 迁移
-- 改动：
--   1. 新增 mining_dataset_version_file_tree（版本文件树）
--   2. mining_dataset_version 增加 archive_file_id、file_count、total_size
--   3. 更新 mining_data_type 字典数据（IMAGE/TEXT/TABLE/AUDIO/OTHER）
--   4. 补充 mining_dataset_scene 种子数据
-- 执行方式：psql -U ry -d ruoyi -f 08_dataset_v2_migration.sql
-- 幂等安全：所有 DDL 带 if not exists，DML 带 on conflict
-- ============================================================

begin;

-- ============================================================
-- 1. 新增版本文件树表
-- 一个版本关联一棵文件树，存储 ZIP/文件夹解压后的全部文件元数据
-- ============================================================
create table if not exists mining_dataset_version_file_tree (
    id bigserial primary key,
    version_id bigint not null,
    parent_id bigint,
    entry_name varchar(512) not null,
    entry_path varchar(2048) not null,
    entry_type varchar(16) not null,          -- 'DIR' | 'FILE'
    file_ext varchar(32),
    file_size bigint,
    mime_type varchar(128),
    object_key varchar(1024),                 -- OSS 中该文件的实际存储 key
    checksum varchar(128),
    sort_order integer not null default 0,
    constraint fk_filetree_version foreign key (version_id)
        references mining_dataset_version (id) on delete cascade,
    constraint fk_filetree_parent foreign key (parent_id)
        references mining_dataset_version_file_tree (id) on delete cascade
);

create index if not exists idx_filetree_version on mining_dataset_version_file_tree (version_id);
create index if not exists idx_filetree_parent on mining_dataset_version_file_tree (parent_id);
create index if not exists idx_filetree_ext on mining_dataset_version_file_tree (file_ext);

grant select, insert, update, delete on table mining_dataset_version_file_tree to ry;
grant usage, select on sequence mining_dataset_version_file_tree_id_seq to ry;

-- ============================================================
-- 2. 版本表增加字段（兼容旧数据，新增字段允许 null / 默认值）
-- ============================================================
alter table mining_dataset_version
    add column if not exists archive_file_id bigint,
    add column if not exists file_count   integer not null default 0,
    add column if not exists total_size   bigint  not null default 0;

-- ============================================================
-- 3. 清理旧版数据类型字典并插入新版（5 类）
-- ============================================================
delete from sys_dict_data where dict_type = 'mining_data_type';

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
values
    (1, '图像', 'IMAGE', 'mining_data_type', '', 'primary', 'N', '0', 'admin', current_timestamp, '图像类数据集：分类、检测、分割、OCR等'),
    (2, '文本', 'TEXT',  'mining_data_type', '', 'success', 'N', '0', 'admin', current_timestamp, '文本/语料数据集：NER、句法分析、翻译、分类等'),
    (3, '表格', 'TABLE', 'mining_data_type', '', 'warning', 'N', '0', 'admin', current_timestamp, '结构化/表格数据集：CSV、特征工程、时序数据等'),
    (4, '语音', 'AUDIO', 'mining_data_type', '', 'info',   'N', '0', 'admin', current_timestamp, '音频/语音数据集：ASR、TTS、说话人识别等'),
    (5, '其他', 'OTHER', 'mining_data_type', '', 'default','Y', '0', 'admin', current_timestamp, '多模态或其他类型数据集');

-- ============================================================
-- 4. 补充数据集场景种子数据
-- ============================================================
insert into mining_dataset_scene (scene_code, scene_name, sort, status, created_by)
values
    ('NER',                  '命名实体识别(NER)',   1,  '0', 'admin'),
    ('SYNTAX',               '句法分析',            2,  '0', 'admin'),
    ('OBJECT_DETECTION',     '目标检测',            3,  '0', 'admin'),
    ('IMAGE_CLASSIFICATION', '图像分类',            4,  '0', 'admin'),
    ('TEXT_CLASSIFICATION',  '文本分类',            5,  '0', 'admin'),
    ('ASR',                  '语音识别(ASR)',       6,  '0', 'admin'),
    ('SENTIMENT',            '情感分析',            7,  '0', 'admin'),
    ('MACHINE_TRANSLATION',  '机器翻译',            8,  '0', 'admin'),
    ('SEMANTIC_SEGMENTATION','语义分割',            9,  '0', 'admin'),
    ('GENERAL',              '通用场景',            0,  '0', 'admin')
on conflict (scene_code) do update set
    scene_name = excluded.scene_name,
    sort       = excluded.sort,
    status     = excluded.status;

commit;


-- ============================================================
-- Source: sql/postgresql/09_model_scene_resource_migration.sql
-- ============================================================

-- ============================================================
-- Model scene and deployment resource migration
-- Purpose:
--   1. Rename model menu to 推理模型管理
--   2. Reuse dataset scenes as model usage scenes
--   3. Store CPU/GPU choices on deployment records
-- ============================================================

begin;

alter table mining_model
    add column if not exists dataset_scene_id bigint;

do $$
begin
    if not exists (
        select 1
        from pg_constraint
        where conname = 'fk_mining_model_dataset_scene'
    ) then
        alter table mining_model
            add constraint fk_mining_model_dataset_scene
            foreign key (dataset_scene_id) references mining_dataset_scene (id);
    end if;
end $$;

create index if not exists idx_mining_model_dataset_scene
    on mining_model (dataset_scene_id);

alter table mining_model_deploy
    add column if not exists cpu_limit numeric(6,2),
    add column if not exists gpu_count int not null default 0;

update sys_menu
set menu_name = '推理模型管理',
    remark = '推理模型资源库',
    update_by = 'admin',
    update_time = current_timestamp
where menu_id = 2003 or perms = 'mining:model:list';

commit;


-- ============================================================
-- Source: sql/postgresql/10_model_image_protocol_patch.sql
-- ============================================================

-- Add configurable inference protocol metadata for model images.
alter table mining_model_image
    add column if not exists predict_method varchar(10) not null default 'POST';

alter table mining_model_image
    add column if not exists predict_headers text;


-- ============================================================
-- Source: sql/postgresql/11_model_image_archive_project_cleanup.sql
-- ============================================================

-- Cleanup stale archive placeholder project left by local image archive imports.
update mining_model_image
set project = '',
    updated_time = current_timestamp
where registry = 'local'
  and project = 'archive'
  and image_name not like 'pending-import-%';


-- ============================================================
-- Source: sql/postgresql/12_gpu_resource_deploy_config.sql
-- ============================================================

-- GPU resource registry and model deployment resource limits.
-- Run this script on the same PostgreSQL database used by the backend.

create table if not exists public.mining_gpu_resource (
    id bigserial primary key,
    gpu_no varchar(20) not null,
    gpu_model varchar(100) not null,
    gpu_memory varchar(50),
    docker_device_id varchar(50) not null,
    status char(1) default '0',
    remark varchar(500),
    created_by varchar(64),
    created_time timestamp default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp
);

comment on table public.mining_gpu_resource is 'GPU resource registry';
comment on column public.mining_gpu_resource.gpu_no is 'User-facing GPU number';
comment on column public.mining_gpu_resource.gpu_model is 'Detected or manually entered GPU model';
comment on column public.mining_gpu_resource.gpu_memory is 'Detected or manually entered GPU memory';
comment on column public.mining_gpu_resource.docker_device_id is 'NVIDIA/Docker GPU device index';
comment on column public.mining_gpu_resource.status is '0 enabled, 1 disabled';

create unique index if not exists uk_mining_gpu_resource_gpu_no
    on public.mining_gpu_resource(gpu_no);

create unique index if not exists uk_mining_gpu_resource_docker_device_id
    on public.mining_gpu_resource(docker_device_id);

alter table public.mining_model_deploy
    add column if not exists memory_limit varchar(20);

alter table public.mining_model_deploy
    add column if not exists gpu_device_ids varchar(200);

comment on column public.mining_model_deploy.memory_limit is 'Docker memory limit, for example 2g';
comment on column public.mining_model_deploy.gpu_device_ids is 'Comma-separated NVIDIA/Docker GPU device indexes';

grant select, insert, update, delete
on table public.mining_gpu_resource
to ry;

grant usage, select
on sequence public.mining_gpu_resource_id_seq
to ry;

-- Optional verification:
-- select to_regclass('public.mining_gpu_resource');
-- select grantee, privilege_type
-- from information_schema.role_table_grants
-- where table_name = 'mining_gpu_resource'
--   and grantee = 'ry';

