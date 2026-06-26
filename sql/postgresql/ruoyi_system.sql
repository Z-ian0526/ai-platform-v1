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
