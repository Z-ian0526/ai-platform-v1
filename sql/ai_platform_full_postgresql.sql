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
-- 1闁靛棔绶氶崕鎾⒒閵娿劊鈧?-- ----------------------------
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
-- 闁告帗绻傞～鎰板礌?闂侇喓鍔戝Λ顒傛偘閵婏附娈堕柟?
-- ----------------------------
insert into sys_dept values(100,  0,   '0',          '闁兼眹鍎扮欢椋庣矓閹寸偛螚',   0, '闁兼眹鍎扮欢?, '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(101,  100, '0,100',      '婵烇絽宕﹢鐑藉箑鐠囨彃褰嗛柛?, 1, '闁兼眹鍎扮欢?, '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(102,  100, '0,100',      '闂傗偓閹稿海鐓撻柛鎺戞閸欐洟宕?, 2, '闁兼眹鍎扮欢?, '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(103,  101, '0,100,101',  '闁活喗鏌ㄨぐ鍌炴焾閵娾晜锛?,   1, '闁兼眹鍎扮欢?, '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(104,  101, '0,100,101',  '閻㈩垰鍊稿┃鈧梺顔哄姂濡?,   2, '闁兼眹鍎扮欢?, '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(105,  101, '0,100,101',  '婵炴潙顑堥惁顖炴焾閵娾晜锛?,   3, '闁兼眹鍎扮欢?, '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(106,  101, '0,100,101',  '閻犳劑鍨规慨鐔兼焾閵娾晜锛?,   4, '闁兼眹鍎扮欢?, '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(107,  101, '0,100,101',  '閺夆晜鍔楀ǎ顕€鏌堥妸鈺傦紝',   5, '闁兼眹鍎扮欢?, '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(108,  102, '0,100,102',  '閻㈩垰鍊稿┃鈧梺顔哄姂濡?,   1, '闁兼眹鍎扮欢?, '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);
insert into sys_dept values(109,  102, '0,100,102',  '閻犳劑鍨规慨鐔兼焾閵娾晜锛?,   2, '闁兼眹鍎扮欢?, '15888888888', 'ry@qq.com', '0', '0', 'admin', current_timestamp, '', null);


-- ----------------------------
-- 2闁靛棔鑳堕弫銈夊箣閾氬倷绻嗛柟顓у灥閵?-- ----------------------------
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
-- 闁告帗绻傞～鎰板礌?闁活潿鍔嶉崺娑欑┍閳╁啩绱栭悶娑栧妽閺嗙喖骞?
-- ----------------------------
insert into sys_user values(1,  103, 'admin', '闁兼眹鍎扮欢?, '00', 'ry@163.com', '15888888888', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', current_timestamp, current_timestamp, 'admin', current_timestamp, '', null, '缂佺媴绱曢幃濠囧川?);
insert into sys_user values(2,  105, 'ry',    '闁兼眹鍎扮欢?, '00', 'ry@qq.com',  '15666666666', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', current_timestamp, current_timestamp, 'admin', current_timestamp, '', null, '婵炴潙顑堥惁顖炲川?);


-- ----------------------------
-- 3闁靛棔绀侀惌鏍ㄦ媴瀹ュ嫪绻嗛柟顓у灥閵?-- ----------------------------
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
-- 闁告帗绻傞～鎰板礌?鐎光偓濡炲墽绉村ǎ鍥ｅ墲娴煎懐鎮伴妸锔芥闁?
-- ----------------------------
insert into sys_post values(1, 'ceo',  '闁戒緤绲肩花銊╂⒐?,    1, '0', 'admin', current_timestamp, '', null, '');
insert into sys_post values(2, 'se',   '濡炪倕婀卞ú鎵磼韫囨洘鍊?,  2, '0', 'admin', current_timestamp, '', null, '');
insert into sys_post values(3, 'hr',   '濞存粌鎼慨蹇曟導閸曨剛鐖?,  3, '0', 'admin', current_timestamp, '', null, '');
insert into sys_post values(4, 'user', '闁哄拋鍣ｉ埀顒佽壘閹插啿顔?,  4, '0', 'admin', current_timestamp, '', null, '');


-- ----------------------------
-- 4闁靛棔娴囬～妤呮嚌闊厺绻嗛柟顓у灥閵?-- ----------------------------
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
-- 闁告帗绻傞～鎰板礌?閻熸瑦甯熸竟濠冪┍閳╁啩绱栭悶娑栧妽閺嗙喖骞?
-- ----------------------------
insert into sys_role values('1', '閻℃帒鎳愭鍥╃不閿涘嫭鍊為柛?,  'admin',  1, 1, 1, 1, '0', '0', 'admin', current_timestamp, '', null, '閻℃帒鎳愭鍥╃不閿涘嫭鍊為柛?);
insert into sys_role values('2', '闁哄拋鍣ｉ埀顒佷亢椤鎳?,    'common', 2, 2, 1, 1, '0', '0', 'admin', current_timestamp, '', null, '闁哄拋鍣ｉ埀顒佷亢椤鎳?);


-- ----------------------------
-- 5闁靛棔娴囪ぐ宥夊础閺囩喐缍€闂傚嫭鍔橀妴?-- ----------------------------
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
-- 闁告帗绻傞～鎰板礌?闁兼寧绮屽畷鐔哥┍閳╁啩绱栭悶娑栧妽閺嗙喖骞?
-- ----------------------------
-- 濞戞挴鍋撶紒鐙欏棗缍呴柛?
insert into sys_menu values('1', '缂侇垵宕电划铏圭不閿涘嫭鍊?, '0', '1', 'system',           null, '', '', 1, 0, 'M', '0', '0', '', 'system',   'admin', current_timestamp, '', null, '缂侇垵宕电划铏圭不閿涘嫭鍊為柣鈺婂枛缂?);
insert into sys_menu values('2', '缂侇垵宕电划娲儎閹寸偛浠?, '0', '2', 'monitor',          null, '', '', 1, 0, 'M', '0', '0', '', 'monitor',  'admin', current_timestamp, '', null, '缂侇垵宕电划娲儎閹寸偛浠橀柣鈺婂枛缂?);
insert into sys_menu values('3', '缂侇垵宕电划鍝勵啅閵夈儱寰?, '0', '3', 'tool',             null, '', '', 1, 0, 'M', '0', '0', '', 'tool',     'admin', current_timestamp, '', null, '缂侇垵宕电划鍝勵啅閵夈儱寰旈柣鈺婂枛缂?);
insert into sys_menu values('4', '闁兼眹鍎扮欢椋庘偓瑙勵焽缂?, '0', '4', 'http://ruoyi.vip', null, '', '', 0, 0, 'M', '0', '0', '', 'guide',    'admin', current_timestamp, '', null, '闁兼眹鍎扮欢椋庘偓瑙勵焽缂嶅宕烽弶鎸庣祷');
-- 濞存粌鐬兼鍥嚕濠婂啫绀?
insert into sys_menu values('100',  '闁活潿鍔嶉崺娑氱不閿涘嫭鍊?, '1',   '1', 'user',       'system/user/index',        '', '', 1, 0, 'C', '0', '0', 'system:user:list',        'user',          'admin', current_timestamp, '', null, '闁活潿鍔嶉崺娑氱不閿涘嫭鍊為柤鎸庣矊瀹?);
insert into sys_menu values('101',  '閻熸瑦甯熸竟濠勭不閿涘嫭鍊?, '1',   '2', 'role',       'system/role/index',        '', '', 1, 0, 'C', '0', '0', 'system:role:list',        'peoples',       'admin', current_timestamp, '', null, '閻熸瑦甯熸竟濠勭不閿涘嫭鍊為柤鎸庣矊瀹?);
insert into sys_menu values('102',  '闁兼寧绮屽畷鐔虹不閿涘嫭鍊?, '1',   '3', 'menu',       'system/menu/index',        '', '', 1, 0, 'C', '0', '0', 'system:menu:list',        'tree-table',    'admin', current_timestamp, '', null, '闁兼寧绮屽畷鐔虹不閿涘嫭鍊為柤鎸庣矊瀹?);
insert into sys_menu values('103',  '闂侇喓鍔戝Λ顒傜不閿涘嫭鍊?, '1',   '4', 'dept',       'system/dept/index',        '', '', 1, 0, 'C', '0', '0', 'system:dept:list',        'tree',          'admin', current_timestamp, '', null, '闂侇喓鍔戝Λ顒傜不閿涘嫭鍊為柤鎸庣矊瀹?);
insert into sys_menu values('104',  '鐎光偓濡炲墽绉寸紒鐙呯磿閹?, '1',   '5', 'post',       'system/post/index',        '', '', 1, 0, 'C', '0', '0', 'system:post:list',        'post',          'admin', current_timestamp, '', null, '鐎光偓濡炲墽绉寸紒鐙呯磿閹﹪鎳ｅ鍐ㄧ');
insert into sys_menu values('105',  '閻庢稒顨呴崥鈧紒鐙呯磿閹?, '1',   '6', 'dict',       'system/dict/index',        '', '', 1, 0, 'C', '0', '0', 'system:dict:list',        'dict',          'admin', current_timestamp, '', null, '閻庢稒顨呴崥鈧紒鐙呯磿閹﹪鎳ｅ鍐ㄧ');
insert into sys_menu values('106',  '闁告瑥鍊归弳鐔烘媼閸撗呮瀭', '1',   '7', 'config',     'system/config/index',      '', '', 1, 0, 'C', '0', '0', 'system:config:list',      'edit',          'admin', current_timestamp, '', null, '闁告瑥鍊归弳鐔烘媼閸撗呮瀭闁兼寧绮屽畷?);
insert into sys_menu values('107',  '闂侇偅姘ㄩ悡锟犲礂椤掆偓閹?, '1',   '8', 'notice',     'system/notice/index',      '', '', 1, 0, 'C', '0', '0', 'system:notice:list',      'message',       'admin', current_timestamp, '', null, '闂侇偅姘ㄩ悡锟犲礂椤掆偓閹诧繝鎳ｅ鍐ㄧ');
insert into sys_menu values('108',  '闁哄啨鍎辩换鏃傜不閿涘嫭鍊?, '1',   '9', 'log',        '',                         '', '', 1, 0, 'M', '0', '0', '',                        'log',           'admin', current_timestamp, '', null, '闁哄啨鍎辩换鏃傜不閿涘嫭鍊為柤鎸庣矊瀹?);
insert into sys_menu values('109',  '闁革负鍔庨崵搴ㄦ偨閵婏箑鐓?, '2',   '1', 'online',     'monitor/online/index',     '', '', 1, 0, 'C', '0', '0', 'monitor:online:list',     'online',        'admin', current_timestamp, '', null, '闁革负鍔庨崵搴ㄦ偨閵婏箑鐓曢柤鎸庣矊瀹?);
insert into sys_menu values('110',  '閻庤纰嶅鍌涚鐠囨彃顫?, '2',   '2', 'job',        'monitor/job/index',        '', '', 1, 0, 'C', '0', '0', 'monitor:job:list',        'job',           'admin', current_timestamp, '', null, '閻庤纰嶅鍌涚鐠囨彃顫ら柤鎸庣矊瀹?);
insert into sys_menu values('111',  '闁轰胶澧楀畵渚€鎯勯幋鐐蹭粯', '2',   '3', 'druid',      'monitor/druid/index',      '', '', 1, 0, 'C', '0', '0', 'monitor:druid:list',      'druid',         'admin', current_timestamp, '', null, '闁轰胶澧楀畵渚€鎯勯幋鐐蹭粯闁兼寧绮屽畷?);
insert into sys_menu values('112',  '闁哄牆绉存慨鐔兼儎閹寸偛浠?, '2',   '4', 'server',     'monitor/server/index',     '', '', 1, 0, 'C', '0', '0', 'monitor:server:list',     'server',        'admin', current_timestamp, '', null, '闁哄牆绉存慨鐔兼儎閹寸偛浠橀柤鎸庣矊瀹?);
insert into sys_menu values('113',  '缂傚倹鎸搁悺銊╂儎閹寸偛浠?, '2',   '5', 'cache',      'monitor/cache/index',      '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list',      'redis',         'admin', current_timestamp, '', null, '缂傚倹鎸搁悺銊╂儎閹寸偛浠橀柤鎸庣矊瀹?);
insert into sys_menu values('114',  '缂傚倹鎸搁悺銊╁礆濡ゅ嫨鈧?, '2',   '6', 'cacheList',  'monitor/cache/list',       '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list',      'redis-list',    'admin', current_timestamp, '', null, '缂傚倹鎸搁悺銊╁礆濡ゅ嫨鈧啴鎳ｅ鍐ㄧ');
insert into sys_menu values('115',  '閻炴稏鍔屽畷鐔煎几閸曨偆绱?, '3',   '1', 'build',      'tool/build/index',         '', '', 1, 0, 'C', '0', '0', 'tool:build:list',         'build',         'admin', current_timestamp, '', null, '閻炴稏鍔屽畷鐔煎几閸曨偆绱﹂柤鎸庣矊瀹?);
insert into sys_menu values('116',  '濞寸媴绲块悥婊堟偨閻旂鐏?, '3',   '2', 'gen',        'tool/gen/index',           '', '', 1, 0, 'C', '0', '0', 'tool:gen:list',           'code',          'admin', current_timestamp, '', null, '濞寸媴绲块悥婊堟偨閻旂鐏囬柤鎸庣矊瀹?);
insert into sys_menu values('117',  '缂侇垵宕电划娲箳閵夈儱缍?, '3',   '3', 'swagger',    'tool/swagger/index',       '', '', 1, 0, 'C', '0', '0', 'tool:swagger:list',       'swagger',       'admin', current_timestamp, '', null, '缂侇垵宕电划娲箳閵夈儱缍撻柤鎸庣矊瀹?);
-- 濞戞挸顦辨鍥嚕濠婂啫绀?
insert into sys_menu values('500',  '闁瑰灝绉崇紞鏃堝籍閵夈儳绠?, '108', '1', 'operlog',    'monitor/operlog/index',    '', '', 1, 0, 'C', '0', '0', 'monitor:operlog:list',    'form',          'admin', current_timestamp, '', null, '闁瑰灝绉崇紞鏃堝籍閵夈儳绠堕柤鎸庣矊瀹?);
insert into sys_menu values('501',  '闁谎嗩嚙缂嶅秹寮妷銉х', '108', '2', 'logininfor', 'monitor/logininfor/index', '', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor',    'admin', current_timestamp, '', null, '闁谎嗩嚙缂嶅秹寮妷銉х闁兼寧绮屽畷?);
-- 闁活潿鍔嶉崺娑氱不閿涘嫭鍊為柟绋款樀閹?insert into sys_menu values('1000', '闁活潿鍔嶉崺娑㈠蓟閵夘煈鍤?, '100', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1001', '闁活潿鍔嶉崺娑㈠棘閺夋鏉?, '100', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1002', '闁活潿鍔嶉崺娑欑┍椤旇姤鏆?, '100', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1003', '闁活潿鍔嶉崺娑㈠礆閻樼粯鐝?, '100', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1004', '闁活潿鍔嶉崺娑氣偓鐢靛帶閸?, '100', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:export',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1005', '闁活潿鍔嶉崺娑氣偓鐢靛帶閸?, '100', '6',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:import',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1006', '闂佹彃绉堕悿鍡欌偓闈涙閻?, '100', '7',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd',       '#', 'admin', current_timestamp, '', null, '');
-- 閻熸瑦甯熸竟濠勭不閿涘嫭鍊為柟绋款樀閹?insert into sys_menu values('1007', '閻熸瑦甯熸竟濠囧蓟閵夘煈鍤?, '101', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1008', '閻熸瑦甯熸竟濠囧棘閺夋鏉?, '101', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1009', '閻熸瑦甯熸竟濠冪┍椤旇姤鏆?, '101', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1010', '閻熸瑦甯熸竟濠囧礆閻樼粯鐝?, '101', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1011', '閻熸瑦甯熸竟濠勨偓鐢靛帶閸?, '101', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:export',         '#', 'admin', current_timestamp, '', null, '');
-- 闁兼寧绮屽畷鐔虹不閿涘嫭鍊為柟绋款樀閹?insert into sys_menu values('1012', '闁兼寧绮屽畷鐔煎蓟閵夘煈鍤?, '102', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1013', '闁兼寧绮屽畷鐔煎棘閺夋鏉?, '102', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1014', '闁兼寧绮屽畷鐔哥┍椤旇姤鏆?, '102', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1015', '闁兼寧绮屽畷鐔煎礆閻樼粯鐝?, '102', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove',         '#', 'admin', current_timestamp, '', null, '');
-- 闂侇喓鍔戝Λ顒傜不閿涘嫭鍊為柟绋款樀閹?insert into sys_menu values('1016', '闂侇喓鍔戝Λ顒勫蓟閵夘煈鍤?, '103', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1017', '闂侇喓鍔戝Λ顒勫棘閺夋鏉?, '103', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1018', '闂侇喓鍔戝Λ顒佺┍椤旇姤鏆?, '103', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1019', '闂侇喓鍔戝Λ顒勫礆閻樼粯鐝?, '103', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove',         '#', 'admin', current_timestamp, '', null, '');
-- 鐎光偓濡炲墽绉寸紒鐙呯磿閹﹪骞愭径鎰唉
insert into sys_menu values('1020', '鐎光偓濡炲墽绉撮柡灞诲劥椤?, '104', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1021', '鐎光偓濡炲墽绉撮柡鍌涙緲椤?, '104', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1022', '鐎光偓濡炲墽绉村ǎ鍥跺枟閺?, '104', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1023', '鐎光偓濡炲墽绉撮柛鎺斿█濞?, '104', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:remove',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1024', '鐎光偓濡炲墽绉撮悗鐢靛帶閸?, '104', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:export',         '#', 'admin', current_timestamp, '', null, '');
-- 閻庢稒顨呴崥鈧紒鐙呯磿閹﹪骞愭径鎰唉
insert into sys_menu values('1025', '閻庢稒顨呴崥鈧柡灞诲劥椤?, '105', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1026', '閻庢稒顨呴崥鈧柡鍌涙緲椤?, '105', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1027', '閻庢稒顨呴崥鈧ǎ鍥跺枟閺?, '105', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1028', '閻庢稒顨呴崥鈧柛鎺斿█濞?, '105', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1029', '閻庢稒顨呴崥鈧悗鐢靛帶閸?, '105', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:export',         '#', 'admin', current_timestamp, '', null, '');
-- 闁告瑥鍊归弳鐔烘媼閸撗呮瀭闁圭顦甸幐?insert into sys_menu values('1030', '闁告瑥鍊归弳鐔煎蓟閵夘煈鍤?, '106', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:query',        '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1031', '闁告瑥鍊归弳鐔煎棘閺夋鏉?, '106', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:add',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1032', '闁告瑥鍊归弳鐔哥┍椤旇姤鏆?, '106', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:edit',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1033', '闁告瑥鍊归弳鐔煎礆閻樼粯鐝?, '106', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:remove',       '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1034', '闁告瑥鍊归弳鐔衡偓鐢靛帶閸?, '106', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:export',       '#', 'admin', current_timestamp, '', null, '');
-- 闂侇偅姘ㄩ悡锟犲礂椤掆偓閹诧繝骞愭径鎰唉
insert into sys_menu values('1035', '闁稿浚鍓欓幉锟犲蓟閵夘煈鍤?, '107', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:query',        '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1036', '闁稿浚鍓欓幉锟犲棘閺夋鏉?, '107', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:add',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1037', '闁稿浚鍓欓幉鈩冪┍椤旇姤鏆?, '107', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:edit',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1038', '闁稿浚鍓欓幉锟犲礆閻樼粯鐝?, '107', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:remove',       '#', 'admin', current_timestamp, '', null, '');
-- 闁瑰灝绉崇紞鏃堝籍閵夈儳绠堕柟绋款樀閹?insert into sys_menu values('1039', '闁瑰灝绉崇紞鏃堝蓟閵夘煈鍤?, '500', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query',      '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1040', '闁瑰灝绉崇紞鏃堝礆閻樼粯鐝?, '500', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove',     '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1041', '闁哄啨鍎辩换鏃傗偓鐢靛帶閸?, '500', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export',     '#', 'admin', current_timestamp, '', null, '');
-- 闁谎嗩嚙缂嶅秹寮妷銉х闁圭顦甸幐?insert into sys_menu values('1042', '闁谎嗩嚙缂嶅秹寮婚妷顭戝殑', '501', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query',   '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1043', '闁谎嗩嚙缂嶅秹宕氶悩缁樼彑', '501', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove',  '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1044', '闁哄啨鍎辩换鏃傗偓鐢靛帶閸?, '501', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export',  '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1045', '閻犳劧闄勯崺娑氭喆閿濆鏁?, '501', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:unlock',  '#', 'admin', current_timestamp, '', null, '');
-- 闁革负鍔庨崵搴ㄦ偨閵婏箑鐓曢柟绋款樀閹?insert into sys_menu values('1046', '闁革负鍔庨崵搴ㄥ蓟閵夘煈鍤?, '109', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query',       '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1047', '闁归潧缍婇崳鍝勵嚕濞差亖鍋撻埀?, '109', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1048', '闁告娲樺顖氼嚕濞差亖鍋撻埀?, '109', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin', current_timestamp, '', null, '');
-- 閻庤纰嶅鍌涚鐠囨彃顫ら柟绋款樀閹?insert into sys_menu values('1049', '濞寸姾顕ф慨鐔煎蓟閵夘煈鍤?, '110', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:query',          '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1050', '濞寸姾顕ф慨鐔煎棘閺夋鏉?, '110', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:add',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1051', '濞寸姾顕ф慨鐔哥┍椤旇姤鏆?, '110', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:edit',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1052', '濞寸姾顕ф慨鐔煎礆閻樼粯鐝?, '110', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:remove',         '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1053', '闁绘鍩栭埀顑挎閹便劑寮?, '110', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus',   '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1054', '濞寸姾顕ф慨鐔衡偓鐢靛帶閸?, '110', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:export',         '#', 'admin', current_timestamp, '', null, '');
-- 濞寸媴绲块悥婊堟偨閻旂鐏囬柟绋款樀閹?insert into sys_menu values('1055', '闁汇垻鍠愰崹姘跺蓟閵夘煈鍤?, '116', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:query',             '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1056', '闁汇垻鍠愰崹姘┍椤旇姤鏆?, '116', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:edit',              '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1057', '闁汇垻鍠愰崹姘跺礆閻樼粯鐝?, '116', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:remove',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1058', '閻庣數鍘ч崣鍡樼閿濆洨鍨?, '116', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:import',            '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1059', '濡澘瀚～宥嗙閿濆洨鍨?, '116', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:preview',           '#', 'admin', current_timestamp, '', null, '');
insert into sys_menu values('1060', '闁汇垻鍠愰崹姘閿濆洨鍨?, '116', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:code',              '#', 'admin', current_timestamp, '', null, '');


-- ----------------------------
-- 6闁靛棔鑳堕弫銈夊箣瀹勭増瀚查悷娆愬笩婢瑰﹪宕楃€圭姳绮撻悶? 闁活潿鍔嶉崺姹?1閻熸瑦甯熸竟?-- ----------------------------
drop table if exists sys_user_role;
create table sys_user_role (
  user_id   bigint not null,
  role_id   bigint not null,
  primary key(user_id, role_id)
);


-- ----------------------------
-- 闁告帗绻傞～鎰板礌?闁活潿鍔嶉崺娑㈠椽瀹€鍐炬健闁艰褰冮崣褔鎳曢弮鍥モ偓鍐极閻楀牆绁?
-- ----------------------------
insert into sys_user_role values ('1', '1');
insert into sys_user_role values ('2', '2');


-- ----------------------------
-- 7闁靛棔娴囬～妤呮嚌閹绘帗瀚查柤鎸庣矊瀹曠喖宕楃€圭姳绮撻悶? 閻熸瑦甯熸竟?-N闁兼寧绮屽畷?-- ----------------------------
drop table if exists sys_role_menu;
create table sys_role_menu (
  role_id   bigint not null,
  menu_id   bigint not null,
  primary key(role_id, menu_id)
);


-- ----------------------------
-- 闁告帗绻傞～鎰板礌?閻熸瑦甯熸竟濠囧椽瀹€鍐ㄧ秴闁告娲栭崣褔鎳曢弮鍥モ偓鍐极閻楀牆绁?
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
-- 8闁靛棔娴囬～妤呮嚌閹绘帗瀚查梺顔哄姂濡剟宕楃€圭姳绮撻悶? 閻熸瑦甯熸竟?-N闂侇喓鍔戝Λ?-- ----------------------------
drop table if exists sys_role_dept;
create table sys_role_dept (
  role_id   bigint not null,
  dept_id   bigint not null,
  primary key(role_id, dept_id)
);


-- ----------------------------
-- 闁告帗绻傞～鎰板礌?閻熸瑦甯熸竟濠囧椽瀹€鍕姤闂傚倶鍔岄崣褔鎳曢弮鍥モ偓鍐极閻楀牆绁?
-- ----------------------------
insert into sys_role_dept values ('2', '100');
insert into sys_role_dept values ('2', '101');
insert into sys_role_dept values ('2', '105');


-- ----------------------------
-- 9闁靛棔鑳堕弫銈夊箣閾氬倻鐟㈢€光偓濡炲墽绉撮柛蹇撶枃娴犲牏鎮? 闁活潿鍔嶉崺?-N鐎光偓濡炲墽绉?
-- ----------------------------
drop table if exists sys_user_post;
create table sys_user_post (
  user_id   bigint not null,
  post_id   bigint not null,
  primary key (user_id, post_id)
);


-- ----------------------------
-- 闁告帗绻傞～鎰板礌?闁活潿鍔嶉崺娑欑▔鎼达紕鐓愬ù锝呯Т閸櫻囨嚂閺冨洢鈧啴寮悧鍫濈ウ
-- ----------------------------
insert into sys_user_post values ('1', '1');
insert into sys_user_post values ('2', '2');


-- ----------------------------
-- 10闁靛棔鐒﹂幖閿嬫媴濠婂嫭锛夐煫鍥殙椤斿洩銇?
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
-- 11闁靛棔绀侀悺褔宕楅崫銉潶闁搞劌顑堥妴?-- ----------------------------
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


insert into sys_dict_type values(1,  '闁活潿鍔嶉崺娑㈠箑瑜嶉崺?, 'sys_user_sex',        '0', 'admin', current_timestamp, '', null, '闁活潿鍔嶉崺娑㈠箑瑜嶉崺鍡涘礆濡ゅ嫨鈧?);
insert into sys_dict_type values(2,  '闁兼寧绮屽畷鐔兼偐閼哥鍋?, 'sys_show_hide',       '0', 'admin', current_timestamp, '', null, '闁兼寧绮屽畷鐔兼偐閼哥鍋撴担绋跨仚閻?);
insert into sys_dict_type values(3,  '缂侇垵宕电划鍝勵嚕閳ь剟宕?, 'sys_normal_disable',  '0', 'admin', current_timestamp, '', null, '缂侇垵宕电划鍝勵嚕閳ь剟宕楅崘鎻掔仚閻?);
insert into sys_dict_type values(4,  '濞寸姾顕ф慨鐔兼偐閼哥鍋?, 'sys_job_status',      '0', 'admin', current_timestamp, '', null, '濞寸姾顕ф慨鐔兼偐閼哥鍋撴担绋跨仚閻?);
insert into sys_dict_type values(5,  '濞寸姾顕ф慨鐔煎礆閸℃瑧鐭?, 'sys_job_group',       '0', 'admin', current_timestamp, '', null, '濞寸姾顕ф慨鐔煎礆閸℃瑧鐭嬮柛鎺擃殙閵?);
insert into sys_dict_type values(6,  '缂侇垵宕电划娲及椤栨碍鍎?, 'sys_yes_no',          '0', 'admin', current_timestamp, '', null, '缂侇垵宕电划娲及椤栨碍鍎婇柛鎺擃殙閵?);
insert into sys_dict_type values(7,  '闂侇偅姘ㄩ悡锛勭尵鐠囪尙鈧?, 'sys_notice_type',     '0', 'admin', current_timestamp, '', null, '闂侇偅姘ㄩ悡锛勭尵鐠囪尙鈧兘宕氬Δ鍕┾偓?);
insert into sys_dict_type values(8,  '闂侇偅姘ㄩ悡锟犳偐閼哥鍋?, 'sys_notice_status',   '0', 'admin', current_timestamp, '', null, '闂侇偅姘ㄩ悡锟犳偐閼哥鍋撴担绋跨仚閻?);
insert into sys_dict_type values(9,  '闁瑰灝绉崇紞鏃傜尵鐠囪尙鈧?, 'sys_oper_type',       '0', 'admin', current_timestamp, '', null, '闁瑰灝绉崇紞鏃傜尵鐠囪尙鈧兘宕氬Δ鍕┾偓?);
insert into sys_dict_type values(10, '缂侇垵宕电划娲偐閼哥鍋?, 'sys_common_status',   '0', 'admin', current_timestamp, '', null, '闁谎嗩嚙缂嶅秹鎮╅懜纰樺亾娴ｇ鐏欓悶?);


-- ----------------------------
-- 12闁靛棔绀侀悺褔宕楅崨濠冩闁硅鍠涢妴?-- ----------------------------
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


insert into sys_dict_data values(1,  1,  '闁?,       '0',       'sys_user_sex',        '',   '',        'Y', '0', 'admin', current_timestamp, '', null, '闁诡儸鍐ㄧ劶闁?);
insert into sys_dict_data values(2,  2,  '濠?,       '1',       'sys_user_sex',        '',   '',        'N', '0', 'admin', current_timestamp, '', null, '闁诡儸鍐ㄧ劶濠?);
insert into sys_dict_data values(3,  3,  '闁哄牜浜為悡?,     '2',       'sys_user_sex',        '',   '',        'N', '0', 'admin', current_timestamp, '', null, '闁诡儸鍐ㄧ劶闁哄牜浜為悡?);
insert into sys_dict_data values(4,  1,  '闁哄嫬澧介妵?,     '0',       'sys_show_hide',       '',   'primary', 'Y', '0', 'admin', current_timestamp, '', null, '闁哄嫬澧介妵姘舵嚕濠婂啫绀?);
insert into sys_dict_data values(5,  2,  '闂傚懏鍔樺Λ?,     '1',       'sys_show_hide',       '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '闂傚懏鍔樺Λ宀勬嚕濠婂啫绀?);
insert into sys_dict_data values(6,  1,  '婵繐绲介悥?,     '0',       'sys_normal_disable',  '',   'primary', 'Y', '0', 'admin', current_timestamp, '', null, '婵繐绲介悥鍫曟偐閼哥鍋?);
insert into sys_dict_data values(7,  2,  '闁稿绮庨弫?,     '1',       'sys_normal_disable',  '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '闁稿绮庨弫銈夋偐閼哥鍋?);
insert into sys_dict_data values(8,  1,  '婵繐绲介悥?,     '0',       'sys_job_status',      '',   'primary', 'Y', '0', 'admin', current_timestamp, '', null, '婵繐绲介悥鍫曟偐閼哥鍋?);
insert into sys_dict_data values(9,  2,  '闁哄棗鍊告禒?,     '1',       'sys_job_status',      '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '闁稿绮庨弫銈夋偐閼哥鍋?);
insert into sys_dict_data values(10, 1,  '濮掓稒顭堥?,     'DEFAULT', 'sys_job_group',       '',   '',        'Y', '0', 'admin', current_timestamp, '', null, '濮掓稒顭堥濠氬礆閸℃瑧鐭?);
insert into sys_dict_data values(11, 2,  '缂侇垵宕电划?,     'SYSTEM',  'sys_job_group',       '',   '',        'N', '0', 'admin', current_timestamp, '', null, '缂侇垵宕电划娲礆閸℃瑧鐭?);
insert into sys_dict_data values(12, 1,  '闁?,       'Y',       'sys_yes_no',          '',   'primary', 'Y', '0', 'admin', current_timestamp, '', null, '缂侇垵宕电划鐑橆渶濡鍚囬柡?);
insert into sys_dict_data values(13, 2,  '闁?,       'N',       'sys_yes_no',          '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '缂侇垵宕电划鐑橆渶濡鍚囬柛?);
insert into sys_dict_data values(14, 1,  '闂侇偅姘ㄩ悡?,     '1',       'sys_notice_type',     '',   'warning', 'Y', '0', 'admin', current_timestamp, '', null, '闂侇偅姘ㄩ悡?);
insert into sys_dict_data values(15, 2,  '闁稿浚鍓欓幉?,     '2',       'sys_notice_type',     '',   'success', 'N', '0', 'admin', current_timestamp, '', null, '闁稿浚鍓欓幉?);
insert into sys_dict_data values(16, 1,  '婵繐绲介悥?,     '0',       'sys_notice_status',   '',   'primary', 'Y', '0', 'admin', current_timestamp, '', null, '婵繐绲介悥鍫曟偐閼哥鍋?);
insert into sys_dict_data values(17, 2,  '闁稿繑濞婂Λ?,     '1',       'sys_notice_status',   '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '闁稿繑濞婂Λ鎾偐閼哥鍋?);
insert into sys_dict_data values(18, 99, '闁稿繑婀圭划?,     '0',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', current_timestamp, '', null, '闁稿繑婀圭划顒勫箼瀹ュ嫮绋?);
insert into sys_dict_data values(19, 1,  '闁哄倹婢橀·?,     '1',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', current_timestamp, '', null, '闁哄倹婢橀·鍐箼瀹ュ嫮绋?);
insert into sys_dict_data values(20, 2,  '濞ｅ浂鍠楅弫?,     '2',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', current_timestamp, '', null, '濞ｅ浂鍠楅弫濂稿箼瀹ュ嫮绋?);
insert into sys_dict_data values(21, 3,  '闁告帞濞€濞?,     '3',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '闁告帞濞€濞呭酣骞欏鍕▕');
insert into sys_dict_data values(22, 4,  '闁瑰搫鐗婂?,     '4',       'sys_oper_type',       '',   'primary', 'N', '0', 'admin', current_timestamp, '', null, '闁瑰搫鐗婂鍫ュ箼瀹ュ嫮绋?);
insert into sys_dict_data values(23, 5,  '閻庣數鍘ч崵?,     '5',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', current_timestamp, '', null, '閻庣數鍘ч崵顓㈠箼瀹ュ嫮绋?);
insert into sys_dict_data values(24, 6,  '閻庣數鍘ч崣?,     '6',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', current_timestamp, '', null, '閻庣數鍘ч崣鍡涘箼瀹ュ嫮绋?);
insert into sys_dict_data values(25, 7,  '鐎殿喗妞介埀顑藉亾',     '7',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '鐎殿喗妞介埀顑藉亾闁瑰灝绉崇紞?);
insert into sys_dict_data values(26, 8,  '闁汇垻鍠愰崹姘閿濆洨鍨?, '8',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', current_timestamp, '', null, '闁汇垻鍠愰崹姘跺箼瀹ュ嫮绋?);
insert into sys_dict_data values(27, 9,  '婵炴挸鎳愰埞鏍极閻楀牆绁?, '9',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '婵炴挸鎳愰埞鏍箼瀹ュ嫮绋?);
insert into sys_dict_data values(28, 1,  '闁瑰瓨鍔曟慨?,     '0',       'sys_common_status',   '',   'primary', 'N', '0', 'admin', current_timestamp, '', null, '婵繐绲介悥鍫曟偐閼哥鍋?);
insert into sys_dict_data values(29, 2,  '濠㈡儼绮剧憴?,     '1',       'sys_common_status',   '',   'danger',  'N', '0', 'admin', current_timestamp, '', null, '闁稿绮庨弫銈夋偐閼哥鍋?);


-- ----------------------------
-- 13闁靛棔绀佸顒勫极娴兼潙甯崇紓鍐惧枦閵?-- ----------------------------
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


insert into sys_config values(1, '濞戞挾绮、瀣几閸洏鈧?濮掓稒顭堥濠氭儍椤斿灝浜為柡宥呭槻缁憋繝宕ュ鍥?,     'sys.index.skinName',               'skin-blue',     'Y', 'admin', current_timestamp, '', null, '闁藉啯绻嗘竟?skin-blue闁靛棔鑳剁挒銏ゆ嚌?skin-green闁靛棔鑳舵导鐘绘嚌?skin-purple闁靛棔鑳剁€涒晠鎳?skin-red闁靛棔绶氱划宥夋嚌?skin-yellow' );
insert into sys_config values(2, '闁活潿鍔嶉崺娑氱不閿涘嫭鍊?閻犳劧绠戣ぐ鍧楀礆濠靛棭娼楅悗闈涙閻?,         'sys.user.initPassword',            '123456',        'Y', 'admin', current_timestamp, '', null, '闁告帗绻傞～鎰板礌閺嵮呮闁?123456' );
insert into sys_config values(3, '濞戞挾绮、瀣几閸洏鈧?濞撴皜鍡欑彾闁哄秴绻嬬€靛本锛?,           'sys.index.sideTheme',              'theme-dark',    'Y', 'admin', current_timestamp, '', null, '婵烇綀绮炬竟濠冪▔婵犳凹鏆痶heme-dark闁挎稑鏈粊顒勬嚌闊厼鐦滃Λ鐗埼焗eme-light' );
insert into sys_config values(4, '閻犳劧绠戣ぐ鍧楁嚊椤忓嫬袠-濡ょ姴鐭侀惁澶愭儘娴ｅ摜纾婚柛?,           'sys.account.captchaEnabled',       'true',          'Y', 'admin', current_timestamp, '', null, '闁哄嫷鍨伴幆浣割嚕閳ь剟宕ラ鐐靛矗閻犲洣鑳堕悥婊堝礉閻旇鍘撮柨娑樻緟rue鐎殿喒鍋撻柛姘煎灲缁辨紵alse闁稿繑濞婂Λ鎾晬?);
insert into sys_config values(5, '閻犳劧绠戣ぐ鍧楁嚊椤忓嫬袠-闁哄嫷鍨伴幆浣割嚕閳ь剟宕ラ婊勬殢闁规挳鏀遍弫鐐哄礃鐏炶棄顫犻柤?, 'sys.account.registerUser',         'false',         'Y', 'admin', current_timestamp, '', null, '闁哄嫷鍨伴幆浣割嚕閳ь剟宕ラ娑欐殘闁告劕鐬奸弫銈夊箣瀹勬澘顫犻柤铏灮缁辨獩rue鐎殿喒鍋撻柛姘煎灲缁辨紵alse闁稿繑濞婂Λ鎾晬?);
insert into sys_config values(6, '闁活潿鍔嶉崺娑㈡儌鐠囪尙绉?濮掓稒鍨甸幃鏇㈠础閺囩偛鐏欓悶?,           'sys.login.blackIPList',            '',              'Y', 'admin', current_timestamp, '', null, '閻犱礁澧介悿鍡涙儌鐠囪尙绉縄P濮掓稒鍨甸幃鏇㈠础閺囥垺顎欓柛鎺曨啇缁辨繃寰勫顐﹀殝闁告牕缍婇崢銈嗐亜闁稐绨?闁告帒妫濆▓褔鏁嶇仦鐐殰闁归晲绀佺亸顕€鏌婂蹇曠*闂侇偅宀搁崢銈夊Υ娴ｈ櫣绉规繛鍫㈩暜缁?);
insert into sys_config values(7, '闁活潿鍔嶉崺娑氱不閿涘嫭鍊?闁告帗绻傞～鎰偓闈涙閻栨粍绌遍鑺ユ毉缂佹稒鐗滈弳?,     'sys.account.initPasswordModify',   '1',             'Y', 'admin', current_timestamp, '', null, '0闁挎稒鑹鹃崹鍨叏鐎ｎ亞妲曢柣顔绘閹便劑寮ㄩ崷顓犳憸闁伙絻鍎遍崣褔姊婚銊х婵炲备鍓濆﹢浣圭鐠佸磭绉块柟缁樺姉閵囨岸鏁?闁挎稒纰嶈ぐ渚€鏌嬮幒鏃€鏆忛柟鏉戝殩缁辨繃淇婇崒娑氫函闁哄牜浜欓幈銊╁绩閻熸澘鐏ュ┑顔碱儏閻︽垿鎯嶆笟濠勭闁告帗鐟ュ﹢顏堟儌鐠囪尙绉块柡鍐硾濮樸劍瀵煎顓炵倒闂佽鲸甯婇幈銊╁绩閻熸壆妲曢柣顔荤椤曨喚鎷犲┑鍥舵敱');
insert into sys_config values(8, '闁活潿鍔嶉崺娑氱不閿涘嫭鍊?閻犳劧绠戣ぐ璺ㄢ偓闈涙閻栨粓寮寸€涙ɑ鐓€闁告稏鍔嶅﹢?,     'sys.account.passwordValidateDays', '0',             'Y', 'admin', current_timestamp, '', null, '閻庨潧妫涢悥婊堝即鐎涙ɑ鐓€闁告稏鍔嶅﹢锟犳晬閸繐缍栭柛鎰懄閺嗙喓鈧稒顨愮槐婵嬪极閻楀牆绁﹂柛鎺撶箓椤劙宕犻弽褉鍋撻梻纾嬬0濞戞挸绉瑰娲礆鐠佸湱绀夐柤姹囧劙閹便劑寮ㄩ悷鎵畱濡炪倛顔婄拹鐔稿緞瑜岀花?閻忓繐绻嬬花?65闁汇劌瀚婊堝极鐎涙ɑ娈堕柨娑橆檧缁辨繃淇婇崒娑氫函閻℃帒鎳撶换鍐╂交濞嗗酣鍤嬮柛娑栧妽濠€锟犳儌鐠囪尙绉跨紒顖濆吹缁椽寮拋鍦闁告帗鐟ュ﹢顏堟儌鐠囪尙绉块柡鍐硾濮樸劍瀵煎顓炵倒闂佽鲸甯婇幈銊╁绩閻熸壆妲曢柣顔荤椤曨喚鎷犲┑鍥舵敱');
insert into sys_config values(9, '闁活潿鍔嶉崺娑氱不閿涘嫭鍊?閻庨潧妫涢悥婊呪偓娑欘殘椤戜線鎳犻崘銊︾函',         'sys.account.chrtype',              '0',             'Y', 'admin', current_timestamp, '', null, '濮掓稒顭堥缁樼缂佹ê澹堥悗娑欘殘椤戜線鎳犻崘銊︾函闁?濞寸姷绮崜浼存晬閸繄妲曢柣顔荤瑜板弶绂掗妷銊х炕闁稿繈鍎伴幑銏ゅ箛韫囨挾鎽熺紒妤嬭缁辨岸鏁?闁轰焦婢橀悺褔鏁嶉崼婵堟闁活喕绀佽ぐ褔鎳楅幋鎺曠0-9闁轰焦婢橀悺褔鏁嶆径娑氱2闁兼槒椴搁弸鍐偓娑欘殕閻︽繈鏁嶉崼婵堟闁活喕绀佽ぐ褔鎳楅幋鎺曠a-z闁告粌鐡?Z閻庢稒顨嗛惁婵嬫晬婢舵稓绀?閻庢稒顨嗛惁婵嬪椽鐏炵偓娈堕悗娑欘殣缁辨瑧鈧潧妫涢悥婊嗙疀閸涙番鈧繘宕犻崨顓熷創閻庢稒顨嗛惁婵嬫晬鐏炵偓娈堕悗娑欘殣缁?4閻庢稒顨嗛惁婵嬪极閺夎法鎽熼柛婊冪灱婢规帒鈻撴繝鍌滄憻缂佹璁ｇ槐娆撴儎椤旂厧顤呴柡鈧娑樼槷闁汇劌瀚竟鎺戔枔婵犲倻鎽熺紒妤嬬畱鐎垫﹢骞忛濠勭獥~!@#$%^&*()-=_+闁?);


-- ----------------------------
-- 14闁靛棔鑳堕柈瀵哥磼閻旀椿鍟忛梻鍌ゅ枦椤斿洩銇?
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
-- 15闁靛棔绀侀悾楣冨籍閺堝灚宕查柛鏂呫倗娈堕幖杈剧畳閵?-- ----------------------------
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


insert into sys_job values(1, '缂侇垵宕电划鐑橆渶濡鍚囬柨娑樼墛濡倝宕ｉ崒锔剧', 'DEFAULT', 'ryTask.ryNoParams',        '0/10 * * * * ?', '3', '1', '1', 'admin', current_timestamp, '', null, '');
insert into sys_job values(2, '缂侇垵宕电划鐑橆渶濡鍚囬柨娑樼墛濠€渚€宕ｉ崒锔剧', 'DEFAULT', 'ryTask.ryParams(''ry'')',  '0/15 * * * * ?', '3', '1', '1', 'admin', current_timestamp, '', null, '');
insert into sys_job values(3, '缂侇垵宕电划鐑橆渶濡鍚囬柨娑樼墕椤﹀潡宕ｉ崒锔剧', 'DEFAULT', 'ryTask.ryMultipleParams(''ry'', true, 2000L, 316.50D, 100)',  '0/20 * * * * ?', '3', '1', '1', 'admin', current_timestamp, '', null, '');


-- ----------------------------
-- 16闁靛棔绀侀悾楣冨籍閺堝灚宕查柛鏂呫倗娈堕幖杈鹃檮濡晞绠涘Δ鍕┾偓?-- ----------------------------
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
-- 17闁靛棔绶氶埀顒佹皑閻擄繝宕楅鈧幉锛勬偘?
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
-- 闁告帗绻傞～鎰板礌?闁稿浚鍓欓幉鈩冪┍閳╁啩绱栭悶娑栧妽閺嗙喖骞?
-- ----------------------------
insert into sys_notice values('1', '婵炴挴鏅犺灈闁圭粯鍔欓崯瀣晬?018-07-01 闁兼眹鍎扮欢鐑藉棘閹殿喖顣奸柡鍫墮瑜板倻鏁崘銊︽', '2', '闁哄倹澹嗘晶妤呭嫉椤掆偓閸炲鈧?, '0', 'admin', current_timestamp, '', null, '缂佺媴绱曢幃濠囧川?);
insert into sys_notice values('2', '缂備礁鐡ㄦ慨銏ゆ焻濮樿京鍙€闁?018-07-01 闁兼眹鍎扮欢椋庡寲閼姐倗鍩犻柛鎴濇湰濞呮帞绱掔€涙ê袘', '1', '缂備礁鐡ㄦ慨銏ゅ礃閸涱収鍟?,   '0', 'admin', current_timestamp, '', null, '缂佺媴绱曢幃濠囧川?);
insert into sys_notice values('3', '闁兼眹鍎扮欢宄邦嚕閳ь剙鈹冮幇顓ф敱闁哄婀圭划娆戠磼?, '1', '<p><span style=\"color: rgb(230, 0, 0);\">濡炪倕婀卞ú鐗堢鐎ｎ剛鐭?/span></p><p><font color=\"#333333\">RuoYi鐎殿喒鍋撴繝褎鍔欓妴宥夋儎椤旇姤笑濞戞捁妗ㄧ槐鎺撶▔濮樿鲸鏆忛柟鏉戝槻閻ｉ箖宕氶崜浣圭暠闁告艾楠歌ぐ鎾嚇濮橆厼顤侀柡瀣煐椤㈠寮哥拋鍦濞戞捁妗ㄧ槐鎺撶▔濮橆厼鈪甸梺顐ゅХ濞堟垶绋夐埀顒傜博濞嗗繒纭€閻熸瑱绲介崰鍛村棘鐟欏嫷鏀抽柨娑樼焸濡鹃攱鎷呮惔婵堢＜濞戞挻鑹剧槐鎴﹀矗閹寸偛鐏囬柡鍫墾缁辨繈骞撻幇顒€纾崇€殿喒鍋撻柛娆愬灦閺呫儵鎮抽崶銉㈠亾閸屾瑥鐦滈悷鏇氱鐎垫﹢骞忛鍌涙殢闁规挳顥撻鎼佹偠閸℃劏鍋撴担绛嬫健闁肩灏欓鎼佹偠閸℃劏鍋撴笟鈧崕鎾⒒閵娧屽悁闁荤偛妫庨埀顑挎祰瑜板秹宕￠弴鐙€鍚€闁荤偛妫庨埀顑跨瀵剟寮幍顕呭悁闁荤偛妫庨埀顑跨閻⊙囧礂閸濄儺鍚€闁荤偛妫庨埀?/font><span style=\"color: rgb(51, 51, 51);\">鐎光偓濡炲墽绉寸紒鐙呯磿閹?/span><span style=\"color: rgb(51, 51, 51);\">闁靛棔绀侀悾楣冨籍閺堝灚宕查柛?/span><span style=\"color: rgb(51, 51, 51);\">闁?/span><span style=\"color: rgb(51, 51, 51);\">闁哄牆绉存慨鐔兼儎閹寸偛浠橀柕鍡曡兌濞呫儴銇愰弴鐔革級闊洦銇滈埀顑跨劍閹奸攱鎷呭鍕級闊洦銇滈埀顑挎閸烆剟鎯嶆担鐑樻櫢闁瑰瓨鍔楅悺鎴﹀礉閻旇鍘撮柕鍡楀€搁崣鐐▔椤撱劎绀夐弶鈺偵戦弫顕€骞愭担鍓叉▼闁轰胶澧楀畵浣糕攦閹扳斁鍋撴担瑙勬闁硅鍠楀鍫ユ⒔閹扳斁鍋撴担鍛婄闂傚嫬鎳庣€垫煡濡存稉绌峝is缂傚倹鎸搁悺銊╁Υ娑撳紝cker闂侇喓鍔庣拋鏌ュΥ娴ｅ湱鎷ㄩ柛鏂诲姂閻涙瑧鎷犳担铏瑰灣闁靛棔鑳堕鍥ㄧ▔婢跺鐓欓悹浣靛€涢惁澶愭儌鐠囪尙绉块柕鍡曠閸ㄥ海鏁崘銊х濞存粌顑呮慨鐔煎Υ?/span><font color=\"#333333\">闁告帒妫楃粩宄邦嚕韫囨梹鐎ù鐘烘硾閻°劑宕?/font><span style=\"color: rgb(51, 51, 51);\">闁靛棔绀侀崹搴㈡償閹惧啿鐎婚悶娑栧妼椤︹晠鎮堕崱娆戞惣闁瑰灈鍋撻柡鍫灣婢规帡鎮欓獮搴撳亾?/span></p><p><img src=\"https://foruda.gitee.com/images/1773931848342439032/a4d22313_1815095.png\" style=\"width: 64px;\"><br></p><p><span style=\"color: rgb(230, 0, 0);\">閻庤顭囩紞澶愬矗婵犲啰宸濈紒鈧?/span></p><p><span style=\"color: rgb(51, 51, 51);\">闁兼眹鍎扮欢椋庘偓瑙勵焽缂嶅宕烽弶鎸庣祷闁?nbsp;</span><a href=\"http://ruoyi.vip\" target=\"_blank\">http://ruoyi.vip</a><a href=\"http://ruoyi.vip\" target=\"_blank\"></a></p><p><span style=\"color: rgb(51, 51, 51);\">闁兼眹鍎扮欢鐑藉棘閸ャ劊鈧倿宕烽弶鎸庣祷闁?nbsp;</span><a href=\"http://doc.ruoyi.vip\" target=\"_blank\">http://doc.ruoyi.vip</a><br></p><p><span style=\"color: rgb(51, 51, 51);\">婵犳洘姊婚妵姘跺捶閺夋寧绲婚柕鍡樺姃缁楀宕氶崱娆樼€查柣妤€鐗勯埀顒佸煀缁?nbsp;</span><a href=\"http://demo.ruoyi.vip\" target=\"_blank\">http://demo.ruoyi.vip</a></p><p><span style=\"color: rgb(51, 51, 51);\">婵犳洘姊婚妵姘跺捶閺夋寧绲婚柕鍡樺姇閸ㄥ海绮嬮懡銈咁暭闁哄牜鍏欓埀顒佸煀缁?nbsp;</span><a href=\"http://vue.ruoyi.vip\" target=\"_blank\">http://vue.ruoyi.vip</a></p><p><span style=\"color: rgb(51, 51, 51);\">婵犳洘姊婚妵姘跺捶閺夋寧绲婚柕鍡樺姇娴滄洟寮靛鍛潳闁绘鐗勯埀顒佸煀缁?nbsp;</span><a href=\"http://cloud.ruoyi.vip\" target=\"_blank\">http://cloud.ruoyi.vip</a></p><p><span style=\"color: rgb(51, 51, 51);\">婵犳洘姊婚妵姘跺捶閺夋寧绲婚柕鍡樺姉浜涢柛鏂诲妿椤忣剟鎮ч崼娑掑亾閹搭垳绐?nbsp;</span><a href=\"http://h5.ruoyi.vip\" target=\"_blank\">http://h5.ruoyi.vip</a></p><p><br style=\"color: rgb(48, 49, 51); font-family: &quot;Helvetica Neue&quot;, Helvetica, Arial, sans-serif; font-size: 12px;\"></p>', '0', 'admin', current_timestamp, '', null, '缂佺媴绱曢幃濠囧川?);


-- ----------------------------
-- 18闁靛棔绀侀崣鏇㈠川婵犲倸鍤掗悹鍥ㄦ椤斿洩銇愰弴掳鈧?-- ----------------------------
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
-- 19闁靛棔妞掗崬顒勬儘娴ｇ儤鏅搁柟瀛樺姃缁楃喖宕濋檱閵?-- ----------------------------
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
-- 20闁靛棔妞掗崬顒勬儘娴ｇ儤鏅搁柟瀛樺姃缁楃喖宕濋檱閵嗗啰鈧稒顨嗛?-- ----------------------------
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
-- 1閵嗕礁鐡ㄩ崒銊︾槨娑撯偓娑擃亜鍑￠柊宥囩枂閻?jobDetail 閻ㄥ嫯顕涚紒鍡曚繆閹?-- ----------------------------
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
-- 2閵?鐎涙ê鍋嶅鏌ュ帳缂冾喚娈?Trigger 閻ㄥ嫪淇婇幁?-- ----------------------------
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
-- 3閵?鐎涙ê鍋嶇粻鈧崡鏇犳畱 Trigger閿涘苯瀵橀幏顒勫櫢婢跺秵顐奸弫甯礉闂傛挳娈ч敍灞间簰閸欏﹤鍑＄憴锕€褰傞惃鍕偧閺?-- ----------------------------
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
-- 4閵?鐎涙ê鍋?Cron Trigger閿涘苯瀵橀幏?Cron 鐞涖劏鎻蹇撴嫲閺冭泛灏穱鈩冧紖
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
-- 5閵?Trigger 娴ｆ粈璐?Blob 缁鐎风€涙ê鍋?閻劋绨?Quartz 閻劍鍩涢悽?JDBC 閸掓稑缂撴禒鏍︽粦閼奉亜绻佺€规艾鍩楅惃?Trigger 缁鐎烽敍瀛瀘bStore 楠炴湹绗夐惌銉╀壕婵″倷缍嶇€涙ê鍋嶇€圭偘绶ラ惃鍕閸?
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
-- 6閵?娴?Blob 缁鐎风€涙ê鍋嶇€涙ɑ鏂侀弮銉ュ坊娣団剝浼呴敍?quartz閸欘垶鍘ょ純顔荤娑擃亝妫╅崢鍡樻降閹稿洤鐣炬稉鈧稉顏呮闂傜瀵栭崶?-- ----------------------------
create table QRTZ_CALENDARS (
    sched_name           varchar(120)    not null,
    calendar_name        varchar(200)    not null,
    calendar             bytea            not null,
    primary key (sched_name, calendar_name)
);


-- ----------------------------
-- 7閵?鐎涙ê鍋嶅鍙夋畯閸嬫粎娈?Trigger 缂佸嫮娈戞穱鈩冧紖
-- ----------------------------
create table QRTZ_PAUSED_TRIGGER_GRPS (
    sched_name           varchar(120)    not null,
    trigger_group        varchar(200)    not null,
    primary key (sched_name, trigger_group)
);


-- ----------------------------
-- 8閵?鐎涙ê鍋嶆稉搴″嚒鐟欙箑褰傞惃?Trigger 閻╃鍙ч惃鍕Ц閹椒淇婇幁顖ょ礉娴犮儱寮烽惄姝屼粓 Job 閻ㄥ嫭澧界悰灞间繆閹?-- ----------------------------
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
-- 9閵?鐎涙ê鍋嶇亸鎴﹀櫤閻ㄥ嫭婀侀崗?Scheduler 閻ㄥ嫮濮搁幀浣蜂繆閹垽绱濋崑鍥ь洤閺勵垳鏁ゆ禍搴ㄦ肠缂囥倓鑵戦敍灞藉讲娴犮儳婀呴崚鏉垮従娴犳牜娈?Scheduler 鐎圭偘绶?
-- ----------------------------
create table QRTZ_SCHEDULER_STATE (
    sched_name           varchar(120)    not null,
    instance_name        varchar(200)    not null,
    last_checkin_time    bigint      not null,
    checkin_interval     bigint      not null,
    primary key (sched_name, instance_name)
);


-- ----------------------------
-- 10閵?鐎涙ê鍋嶇粙瀣碍閻ㄥ嫭鍋涚憴鍌炴敚閻ㄥ嫪淇婇幁?閸嬪洤顩ф担璺ㄦ暏娴滃棙鍋涚憴鍌炴敚)
-- ----------------------------
create table QRTZ_LOCKS (
    sched_name           varchar(120)    not null,
    lock_name            varchar(40)     not null,
    primary key (sched_name, lock_name)
);


-- ----------------------------
-- 11閵?Quartz闂嗗棛鍏㈢€圭偟骞囬崥灞绢劄閺堝搫鍩楅惃鍕攽闁夸浇銆?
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
    task_scene varchar(64),
    data_type_source varchar(16) not null default 'AUTO',
    storage_location varchar(512),
    api_url varchar(512),
    region_extent jsonb,
    time_start timestamp without time zone,
    time_end timestamp without time zone,
    owner varchar(64),
    status varchar(32) not null default 'DISABLED',
    current_version_id bigint,
    current_train_version_id bigint,
    current_test_version_id bigint,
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
create index if not exists idx_mining_dataset_task_scene on mining_dataset (task_scene);
create index if not exists idx_mining_dataset_current_train_version on mining_dataset (current_train_version_id);
create index if not exists idx_mining_dataset_current_test_version on mining_dataset (current_test_version_id);

create table if not exists mining_dataset_version (
    id bigserial primary key,
    dataset_id bigint not null,
    version_no varchar(64) not null,
    file_record_id bigint,
    checksum varchar(128),
    subset_type varchar(16) not null default 'TRAIN',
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
    task_scene varchar(64),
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
create index if not exists idx_mining_model_task_scene on mining_model (task_scene);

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
    ('AI_PROSPECTING', 'AI 閹靛墽鐔?, '/mining/scenario/dashboard?sceneCode=AI_PROSPECTING', '0', 1, '閸ュ搫鐣鹃崷鐑樻珯閸忋儱褰涢敍娆癐 閹靛墽鐔?, 'admin'),
    ('MINING_MONITOR', '闁插洨鐔嗛惄鎴炵ゴ', '/mining/scenario/dashboard?sceneCode=MINING_MONITOR', '0', 2, '閸ュ搫鐣鹃崷鐑樻珯閸忋儱褰涢敍姘跺櫚閻法娲冨ù?, 'admin'),
    ('SHALE_GAS_WARNING', '妞ら潧鍗氬鏃堫暕鐠€?, '/mining/scenario/dashboard?sceneCode=SHALE_GAS_WARNING', '0', 3, '閸ュ搫鐣鹃崷鐑樻珯閸忋儱褰涢敍姘躲€夊畝鈺傜毜妫板嫯顒?, 'admin')
on conflict (scene_code) do update set
    scene_name = excluded.scene_name,
    dashboard_route = excluded.dashboard_route,
    status = excluded.status,
    sort = excluded.sort,
    remark = excluded.remark,
    updated_by = 'admin',
    updated_time = current_timestamp;

insert into mining_dataset_scene(scene_code, scene_name, sort, status, created_by)
values ('GENERAL', '闁氨鏁ら崷鐑樻珯', 0, '0', 'admin')
on conflict (scene_code) do update set
    scene_name = excluded.scene_name,
    status = excluded.status;

update sys_menu
set menu_name = '妤傛宸濋柌蹇旀殶閹诡噣娉︾粻锛勬倞',
    update_by = 'admin',
    update_time = current_timestamp
where menu_id = 2002 or perms = 'mining:dataset:list';

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2000, 'AI閻╂垹顓搁獮鍐插酱', 0, 0, 'mining', null, '', '', 1, 0, 'M', '0', '0', '', 'dashboard', 'admin', current_timestamp, '', null, '閻じ楠囧鈧柌鍢嘔閻╂垹顓搁獮鍐插酱閻╊喖缍?),
    (2001, '妫ｆ牠銆?, 2000, 1, 'home', 'mining/home/index', '', 'MiningHome', 1, 0, 'C', '0', '0', 'mining:home:view', 'dashboard', 'admin', current_timestamp, '', null, '楠炲啿褰存＃鏍€?),
    (2002, '閺佺増宓侀梿鍡欘吀閻?, 2000, 2, 'dataset', 'mining/dataset/index', '', 'MiningDataset', 1, 0, 'C', '0', '0', 'mining:dataset:list', 'table', 'admin', current_timestamp, '', null, '閺佺増宓侀梿鍡氱カ濠ф劕绨?),
    (2003, '閹恒劎鎮婂Ο鈥崇€风粻锛勬倞', 2000, 3, 'model', 'mining/model/index', '', 'MiningModel', 1, 0, 'C', '0', '0', 'mining:model:list', 'component', 'admin', current_timestamp, '', null, '閹恒劎鎮婂Ο鈥崇€风挧鍕爱鎼?),
    (2004, '濡€崇€风拠鏇㈢崣閸?, 2000, 4, 'model-test', 'mining/model-test/index', '', 'MiningModelTest', 1, 0, 'C', '0', '0', 'mining:modelTest:view', 'swagger', 'admin', current_timestamp, '', null, '濡€崇€烽弫鍫熺亯鐠囨洜鏁ゆ稉宥I閼惧嘲褰?),
    (2005, '閺呴缚鍏樻担鎾绘肠缂?, 2000, 5, 'agent', 'mining/agent/index', '', 'MiningAgent', 1, 0, 'C', '0', '0', 'mining:agent:view', 'peoples', 'admin', current_timestamp, '', null, '閸︾儤娅欓崡锛勫閸滃矂妫剁粵鏂垮弳閸?),
    (2101, '閺佺増宓侀梿鍡樻煀婢?, 2002, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:dataset:add', '#', 'admin', current_timestamp, '', null, ''),
    (2102, '閺佺増宓侀梿鍡曟叏閺€?, 2002, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:dataset:edit', '#', 'admin', current_timestamp, '', null, ''),
    (2103, '閺佺増宓侀梿鍡曠瑐娴?, 2002, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:dataset:upload', '#', 'admin', current_timestamp, '', null, ''),
    (2104, '閺佺増宓侀梿鍡毿掗弸?, 2002, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:dataset:parse', '#', 'admin', current_timestamp, '', null, ''),
    (2111, '濡€崇€锋稉濠佺炊', 2003, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:upload', '#', 'admin', current_timestamp, '', null, ''),
    (2112, '濡€崇€烽柈銊ц', 2003, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:deploy', '#', 'admin', current_timestamp, '', null, ''),
    (2113, 'API闁板秶鐤?, 2003, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:apiConfig', '#', 'admin', current_timestamp, '', null, ''),
    (2121, '鐎圭偞妞傞幒銊ф倞', 2004, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:modelTest:realtime', '#', 'admin', current_timestamp, '', null, ''),
    (2122, '閹靛綊鍣洪幒銊ф倞', 2004, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:modelTest:batch', '#', 'admin', current_timestamp, '', null, ''),
    (2131, '閸︾儤娅欓弻銉ф箙', 2005, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:scenario:list', '#', 'admin', current_timestamp, '', null, ''),
    (2132, '閺呴缚鍏樻担鎾绘６缁?, 2005, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:agent:chat', '#', 'admin', current_timestamp, '', null, '')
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
    (2006, 'Harbor闁板秶鐤?, 2000, 6, 'harbor', 'mining/harbor/index', '', 'MiningHarbor', 1, 0, 'C', '0', '0', 'mining:harbor:login', 'lock', 'admin', current_timestamp, '', null, 'Harbor閻ц缍嶉柊宥囩枂')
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
    (2151, '閺傚洣娆㈡稉濠佺炊', 2002, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:file:upload', '#', 'admin', current_timestamp, '', null, ''),
    (2152, '閺傚洣娆㈤弻銉ф箙', 2002, 6, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:file:query', '#', 'admin', current_timestamp, '', null, ''),
    (2153, '閺佺増宓侀梿鍡樼叀閻?, 2002, 7, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:dataset:query', '#', 'admin', current_timestamp, '', null, ''),
    (2168, '閺傚洣娆㈡稉瀣祰', 2002, 8, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:file:download', '#', 'admin', current_timestamp, '', null, ''),
    (2154, '濡€崇€烽弻銉ф箙', 2003, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:query', '#', 'admin', current_timestamp, '', null, ''),
    (2155, '濡€崇€锋穱顔芥暭', 2003, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:edit', '#', 'admin', current_timestamp, '', null, ''),
    (2156, '濡€崇€风憴锝嗙€?, 2003, 6, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:parse', '#', 'admin', current_timestamp, '', null, ''),
    (2157, '闂€婊冨剼閺嶏繝鐛?, 2003, 7, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:image:validate', '#', 'admin', current_timestamp, '', null, ''),
    (2158, '濡€崇€锋稉瀣殠', 2003, 8, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:undeploy', '#', 'admin', current_timestamp, '', null, ''),
    (2159, '濡€崇€烽柌宥夊劥缂?, 2003, 9, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:redeploy', '#', 'admin', current_timestamp, '', null, '')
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
        ('閻じ绗熼崷鐑樻珯缂傛牜鐖?, 'mining_scene_code', 'Mining scene codes'),
        ('閻じ绗熼弫鐗堝祦缁鐎?, 'mining_data_type', 'Mining dataset file/data types'),
        ('閻じ绗熸稉濠佺炊閻樿埖鈧?, 'mining_upload_status', 'Mining file upload statuses'),
        ('閻じ绗熼弫鐗堝祦闂嗗棛濮搁幀?, 'mining_dataset_status', 'Mining dataset statuses'),
        ('閻じ绗熷Ο鈥崇€烽悩鑸碘偓?, 'mining_model_status', 'Mining model statuses'),
        ('閻じ绗熸禒璇插缁鐎?, 'mining_task_type', 'Mining async task types'),
        ('閻じ绗熸禒璇插閻樿埖鈧?, 'mining_task_status', 'Mining async task statuses'),
        ('閻じ绗熼梹婊冨剼閻樿埖鈧?, 'mining_image_status', 'Mining model image statuses'),
        ('閻じ绗熼梹婊冨剼閹殿偅寮块悩鑸碘偓?, 'mining_image_scan_status', 'Mining image scan statuses'),
        ('閻じ绗熼柈銊ц閻樿埖鈧?, 'mining_deploy_status', 'Mining deployment statuses'),
        ('閻じ绗熼崑銉ユ倣閻樿埖鈧?, 'mining_health_status', 'Mining model health statuses'),
        ('閻じ绗烝PI闁村瓨娼堢猾璇茬€?, 'mining_api_auth_type', 'Mining model API auth types'),
        ('閻じ绗熸搴ㄦ珦缁涘楠?, 'mining_risk_level', 'Mining risk levels')
)
insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
select dict_name, dict_type, '0', 'admin', current_timestamp, remark
from dict_types dt
where not exists (select 1 from sys_dict_type t where t.dict_type = dt.dict_type);

with dict_data(dict_type, dict_label, dict_value, dict_sort, list_class, is_default, remark) as (
    values
        ('mining_scene_code', 'AI 閹靛墽鐔?, 'AI_PROSPECTING', 1, 'primary', 'Y', 'AI prospecting scene'),
        ('mining_scene_code', '闁插洨鐔嗛惄鎴炵ゴ', 'MINING_MONITOR', 2, 'success', 'N', 'Mining monitoring scene'),
        ('mining_scene_code', '妞ら潧鍗氬鏃堫暕鐠€?, 'SHALE_GAS_WARNING', 3, 'warning', 'N', 'Shale gas warning scene'),
        ('mining_data_type', '閸ユ儳鍎?, 'IMAGE', 1, 'primary', 'N', '閸ユ儳鍎氱猾缁樻殶閹诡噣娉﹂敍姘瀻缁眹鈧焦顥呭ù瀣ㄢ偓浣稿瀻閸撳眰鈧副CR缁?),
        ('mining_data_type', '閺傚洦婀?, 'TEXT',  2, 'success', 'N', '閺傚洦婀?鐠囶厽鏋￠弫鐗堝祦闂嗗棴绱癗ER閵嗕礁褰炲▔鏇炲瀻閺嬫劑鈧胶鐐曠拠鎴欌偓浣稿瀻缁崵鐡?),
        ('mining_data_type', '鐞涖劍鐗?, 'TABLE', 3, 'warning', 'N', '缂佹挻鐎崠?鐞涖劍鐗搁弫鐗堝祦闂嗗棴绱癈SV閵嗕胶澹掑浣镐紣缁嬪鈧焦妞傛惔蹇旀殶閹诡喚鐡?),
        ('mining_data_type', '鐠囶參鐓?, 'AUDIO', 4, 'info',   'N', '闂婃娊顣?鐠囶參鐓堕弫鐗堝祦闂嗗棴绱癆SR閵嗕箑TS閵嗕浇顕╃拠婵呮眽鐠囧棗鍩嗙粵?),
        ('mining_data_type', '閸忔湹绮?, 'OTHER', 5, 'default','Y', '婢舵碍膩閹焦鍨ㄩ崗鏈电铂缁鐎烽弫鐗堝祦闂?),
        ('mining_upload_status', '娑撳﹣绱舵稉?, 'UPLOADING', 1, 'warning', 'N', ''),
        ('mining_upload_status', '瀹歌弓绗傛导?, 'UPLOADED', 2, 'success', 'Y', ''),
        ('mining_upload_status', '娑撳﹣绱舵径杈Е', 'FAILED', 3, 'danger', 'N', ''),
        ('mining_dataset_status', '瀵板懓袙閺?, 'PENDING_PARSE', 1, 'warning', 'N', ''),
        ('mining_dataset_status', '鐟欙絾鐎芥稉?, 'PARSING', 2, 'warning', 'N', ''),
        ('mining_dataset_status', '閸欘垳鏁?, 'AVAILABLE', 3, 'success', 'Y', ''),
        ('mining_dataset_status', '鐟欙絾鐎芥径杈Е', 'PARSE_FAILED', 4, 'danger', 'N', ''),
        ('mining_dataset_status', '缂佸瓨濮㈡稉?, 'MAINTENANCE', 5, 'warning', 'N', ''),
        ('mining_dataset_status', '閸嬫粎鏁?, 'DISABLED', 6, 'info', 'N', ''),
        ('mining_dataset_status', '瀵倸鐖?, 'ABNORMAL', 7, 'danger', 'N', ''),
        ('mining_model_status', '瀹歌弓绗傛导?, 'UPLOADED', 1, 'info', 'N', ''),
        ('mining_model_status', '瀵板懓袙閺?, 'PENDING_PARSE', 2, 'warning', 'N', ''),
        ('mining_model_status', '鐟欙絾鐎芥稉?, 'PARSING', 3, 'warning', 'N', ''),
        ('mining_model_status', '鐟欙絾鐎芥径杈Е', 'PARSE_FAILED', 4, 'danger', 'N', ''),
        ('mining_model_status', '瀵板懘鏆呴崓蹇旂墡妤?, 'PENDING_IMAGE_VALIDATE', 5, 'warning', 'N', ''),
        ('mining_model_status', '闂€婊冨剼閺嶏繝鐛欐稉?, 'IMAGE_VALIDATING', 6, 'warning', 'N', ''),
        ('mining_model_status', '瀵板懘鍎寸純?, 'PENDING_DEPLOY', 7, 'warning', 'N', ''),
        ('mining_model_status', '闁劎璁叉稉?, 'DEPLOYING', 8, 'warning', 'N', ''),
        ('mining_model_status', '闁劎璁叉径杈Е', 'DEPLOY_FAILED', 9, 'danger', 'N', ''),
        ('mining_model_status', '閸嬨儱鎮嶅Λ鈧弻銉ャ亼鐠?, 'HEALTH_CHECK_FAILED', 10, 'danger', 'N', ''),
        ('mining_model_status', '閸欘垱绁寸拠?, 'TESTABLE', 11, 'primary', 'N', ''),
        ('mining_model_status', '閸欘垳鏁?, 'AVAILABLE', 12, 'success', 'Y', ''),
        ('mining_model_status', '瀵倸鐖?, 'ABNORMAL', 13, 'danger', 'N', ''),
        ('mining_model_status', '閸嬫粎鏁?, 'DISABLED', 14, 'info', 'N', ''),
        ('mining_task_type', '閺佺増宓侀梿鍡毿掗弸?, 'DATASET_PARSE', 1, 'primary', 'N', ''),
        ('mining_task_type', '濡€崇€烽崠鍛靶掗弸?, 'MODEL_PACKAGE_PARSE', 2, 'primary', 'N', ''),
        ('mining_task_type', '闂€婊冨剼閺嶏繝鐛?, 'IMAGE_VALIDATE', 3, 'warning', 'N', ''),
        ('mining_task_type', '濡€崇€烽柈銊ц', 'MODEL_DEPLOY', 4, 'warning', 'N', ''),
        ('mining_task_type', '濡€崇€锋稉瀣殠', 'MODEL_UNDEPLOY', 5, 'info', 'N', ''),
        ('mining_task_type', '濡€崇€烽柌宥夊劥缂?, 'MODEL_REDEPLOY', 6, 'warning', 'N', ''),
        ('mining_task_type', '濡€崇€烽崑銉ユ倣濡偓閺?, 'MODEL_HEALTH_CHECK', 7, 'primary', 'N', ''),
        ('mining_task_type', '鐎圭偞妞傞幒銊ф倞', 'MODEL_REALTIME_INFER', 8, 'primary', 'N', ''),
        ('mining_task_type', '閹靛綊鍣洪幒銊ф倞', 'MODEL_BATCH_INFER', 9, 'primary', 'N', ''),
        ('mining_task_type', '妫板嫯顫嶉悽鐔稿灇', 'PREVIEW_GENERATE', 10, 'primary', 'N', ''),
        ('mining_task_status', '瀵板懎顦╅悶?, 'PENDING', 1, 'info', 'Y', ''),
        ('mining_task_status', '瀹告彃鍙嗛梼?, 'QUEUED', 2, 'primary', 'N', ''),
        ('mining_task_status', '閹笛嗩攽娑?, 'RUNNING', 3, 'warning', 'N', ''),
        ('mining_task_status', '閹存劕濮?, 'SUCCESS', 4, 'success', 'N', ''),
        ('mining_task_status', '婢惰精瑙?, 'FAILED', 5, 'danger', 'N', ''),
        ('mining_task_status', '闁插秷鐦稉?, 'RETRYING', 6, 'warning', 'N', ''),
        ('mining_task_status', '瀹告彃褰囧☉?, 'CANCELED', 7, 'info', 'N', ''),
        ('mining_task_status', '鐡掑懏妞?, 'TIMEOUT', 8, 'danger', 'N', ''),
        ('mining_image_status', '瀵板懏鐗庢?, 'PENDING', 1, 'info', 'Y', ''),
        ('mining_image_status', '閺嶏繝鐛欐稉?, 'VALIDATING', 2, 'warning', 'N', ''),
        ('mining_image_status', '瀹稿弶鐗庢?, 'VALIDATED', 3, 'success', 'N', ''),
        ('mining_image_status', '閺冪姵鏅?, 'INVALID', 4, 'danger', 'N', ''),
        ('mining_image_status', '閸嬫粎鏁?, 'DISABLED', 5, 'info', 'N', ''),
        ('mining_image_scan_status', '閺堫亝澹傞幓?, 'NOT_SCANNED', 1, 'info', 'Y', ''),
        ('mining_image_scan_status', '閹殿偅寮挎稉?, 'SCANNING', 2, 'warning', 'N', ''),
        ('mining_image_scan_status', '闁俺绻?, 'PASS', 3, 'success', 'N', ''),
        ('mining_image_scan_status', '閸涘﹨顒?, 'WARN', 4, 'warning', 'N', ''),
        ('mining_image_scan_status', '婢惰精瑙?, 'FAILED', 5, 'danger', 'N', ''),
        ('mining_image_scan_status', '闂冪粯鏌?, 'BLOCKED', 6, 'danger', 'N', ''),
        ('mining_deploy_status', '瀵板懘鍎寸純?, 'PENDING', 1, 'info', 'Y', ''),
        ('mining_deploy_status', '闁劎璁叉稉?, 'DEPLOYING', 2, 'warning', 'N', ''),
        ('mining_deploy_status', '鏉╂劘顢戞稉?, 'RUNNING', 3, 'success', 'N', ''),
        ('mining_deploy_status', '婢惰精瑙?, 'FAILED', 4, 'danger', 'N', ''),
        ('mining_deploy_status', '閸嬫粍顒涙稉?, 'STOPPING', 5, 'warning', 'N', ''),
        ('mining_deploy_status', '瀹告彃浠犲?, 'STOPPED', 6, 'info', 'N', ''),
        ('mining_deploy_status', '闁插秹鍎寸純韫厬', 'REDEPLOYING', 7, 'warning', 'N', ''),
        ('mining_health_status', '閺堫亞鐓?, 'UNKNOWN', 1, 'info', 'Y', ''),
        ('mining_health_status', '閸嬨儱鎮?, 'HEALTHY', 2, 'success', 'N', ''),
        ('mining_health_status', '娑撳秴浠存惔?, 'UNHEALTHY', 3, 'danger', 'N', ''),
        ('mining_health_status', '鐡掑懏妞?, 'TIMEOUT', 4, 'danger', 'N', ''),
        ('mining_api_auth_type', '閺冪娀澹岄弶?, 'NONE', 1, 'info', 'Y', ''),
        ('mining_api_auth_type', 'Bearer Token', 'BEARER_TOKEN', 2, 'primary', 'N', ''),
        ('mining_api_auth_type', 'API Key', 'API_KEY', 3, 'primary', 'N', ''),
        ('mining_risk_level', '娴?, 'LOW', 1, 'success', 'Y', ''),
        ('mining_risk_level', '娑?, 'MEDIUM', 2, 'warning', 'N', ''),
        ('mining_risk_level', '妤?, 'HIGH', 3, 'danger', 'N', ''),
        ('mining_risk_level', '娑撱儵鍣?, 'CRITICAL', 4, 'danger', 'N', '')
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
values ('GENERAL', '闁氨鏁ら崷鐑樻珯', 0, '0', 'admin')
on conflict (scene_code) do update set
    scene_name = excluded.scene_name,
    status = '0';

alter table if exists mining_dataset
    add column if not exists dataset_name varchar(128),
    add column if not exists scene_code varchar(64),
    add column if not exists data_type varchar(64),
    add column if not exists dataset_scene_id bigint,
    add column if not exists task_scene varchar(64),
    add column if not exists data_type_source varchar(16) not null default 'AUTO',
    add column if not exists storage_location varchar(512),
    add column if not exists api_url varchar(512),
    add column if not exists region_extent jsonb,
    add column if not exists time_start timestamp without time zone,
    add column if not exists time_end timestamp without time zone,
    add column if not exists owner varchar(64),
    add column if not exists status varchar(32) default 'DISABLED',
    add column if not exists current_version_id bigint,
    add column if not exists current_train_version_id bigint,
    add column if not exists current_test_version_id bigint,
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

create index if not exists idx_mining_dataset_task_scene
    on mining_dataset (task_scene);

create index if not exists idx_mining_dataset_current_train_version
    on mining_dataset (current_train_version_id);

create index if not exists idx_mining_dataset_current_test_version
    on mining_dataset (current_test_version_id);

create index if not exists idx_mining_dataset_custom_scene
    on mining_dataset (dataset_scene_id);

alter table if exists mining_dataset_version
    add column if not exists updated_by varchar(64),
    add column if not exists updated_time timestamp without time zone default current_timestamp,
    add column if not exists subset_type varchar(16) not null default 'TRAIN';

insert into mining_dataset_version(
    dataset_id, version_no, file_record_id, checksum, subset_type, status,
    created_by, created_time, updated_time, remark
)
select d.id,
       'v1.0',
       cast(d.storage_location as bigint),
       f.checksum,
       'TRAIN',
       'PENDING',
       coalesce(d.created_by, 'admin'),
       coalesce(d.created_time, current_timestamp),
       current_timestamp,
       '閸樺棗褰堕弫鐗堝祦閸掓繂顫愰悧鍫熸拱'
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

update mining_dataset d
set current_train_version_id = v.id
from mining_dataset_version v
where v.id = d.current_version_id
  and v.subset_type = 'TRAIN'
  and d.current_train_version_id is null;

update mining_dataset d
set current_test_version_id = v.id
from mining_dataset_version v
where v.id = d.current_version_id
  and v.subset_type = 'TEST'
  and d.current_test_version_id is null;

update sys_menu
set menu_name = '妤傛宸濋柌蹇旀殶閹诡噣娉︾粻锛勬倞',
    update_by = 'admin',
    update_time = current_timestamp
where menu_id = 2002 or perms = 'mining:dataset:list';

insert into sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
                     is_frame, is_cache, menu_type, visible, status, perms, icon,
                     create_by, create_time, update_by, update_time, remark)
values
    (2160, '閺佺増宓侀梿鍡楁簚閺咁垱鏌婃晶?, 2002, 8, '#', '', '', '', 1, 0, 'F', '0', '0',
     'mining:datasetScene:add', '#', 'admin', current_timestamp, '', null, ''),
    (2161, '閺佺増宓侀梿鍡楁簚閺咁垰鍨归梽?, 2002, 9, '#', '', '', '', 1, 0, 'F', '0', '0',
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
       '濡€崇€峰ù瀣槸閺屻儳婀?, 2004, 3, '#', '', '', '', 1, 0, 'F', '0', '0',
       'mining:modelTest:query', '#', 'admin', current_timestamp, '', null, ''
where not exists (select 1 from sys_menu where perms = 'mining:modelTest:query');

-- 4. 濡€崇€烽弸鍕紦娴犺濮熺悰顭掔礄闂冭埖顔?鐞涖儱鍘栭敍灞藉讲闁插秴顦查幍褑顢戦敍?create table if not exists mining_model_build_task (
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

-- 鐞涖儵缍?mining_task 缂傚搫銇戠€涙顔岄敍鍫濆讲闁插秴顦查幍褑顢戦敍?ALTER TABLE mining_task ADD COLUMN IF NOT EXISTS max_retry_count INT DEFAULT 3;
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
    (2006, 'Harbor闁板秶鐤?, 2000, 6, 'harbor', 'mining/harbor/index', '', 'MiningHarbor',
     1, 0, 'C', '0', '0', 'mining:harbor:login', 'lock',
     'admin', current_timestamp, '', null, 'Harbor閻ц缍嶉柊宥囩枂')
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
-- 閺呴缚鍏樻担鎾绘肠缂囥倝銆夐棃銏犳倵缁旑垱鏁幘鎴ｃ€?+ 閼挎粌宕熼弶鍐鐞涖儰绔甸妴?-- 鐎瑰鍙忛崣顖炲櫢婢跺秵澧界悰灞烩偓?
-- ============================================================
-- 1. 閸︽澘娴橀崶鎯у帗鐞?-- ============================================================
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
-- 2. 妫板嫯顒熺悰?-- ============================================================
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
-- 3. 閸︽澘娴橀崶鎯у帗缁夊秴鐡欓弫鐗堝祦
-- ============================================================
insert into mining_map_feature(layer_type, geometry_json, properties_json, scene_code)
select
    t.layer_type,
    t.geometry_json::jsonb,
    t.properties_json::jsonb,
    t.scene_code
from (
    values
    -- 閹靛墽鐔嗛棃璺哄隘
    ('PROSPECTING', '{"type":"Point","coordinates":[106.55,29.56]}'::text,
     '{"name":"濞撴繂瀵抽幍鍓х唵闂堣泛灏疉3","mineralType":"闁炬粎鐔?,"probability":0.87,"reserves":"120娑撳洤鎯?,"area":"3.2km铏?}'::text,
     'AI_PROSPECTING'),
    ('PROSPECTING', '{"type":"Point","coordinates":[106.62,29.48]}',
     '{"name":"瀹告潙宕￠幍鍓х唵闂堣泛灏疊1","mineralType":"闁垮倻鐔?,"probability":0.72,"reserves":"85娑撳洤鎯?,"area":"2.1km铏?}',
     'AI_PROSPECTING'),
    ('PROSPECTING', '{"type":"Point","coordinates":[106.38,29.71]}',
     '{"name":"閸氬牆绐涢幍鍓х唵闂堣泛灏疌2","mineralType":"闁句胶鐔?,"probability":0.65,"reserves":"200娑撳洤鎯?,"area":"4.5km铏?}',
     'AI_PROSPECTING'),
    ('PROSPECTING', '{"type":"Point","coordinates":[106.45,29.62]}',
     '{"name":"闂€鍨嚧閹靛墽鐔嗛棃璺哄隘D5","mineralType":"闁挎壆鐔?,"probability":0.58,"reserves":"60娑撳洤鎯?,"area":"1.8km铏?}',
     'AI_PROSPECTING'),
    -- 闁插洨鐔嗛弶?    ('MINING_RIGHT', '{"type":"Polygon","coordinates":[[[106.48,29.52],[106.52,29.52],[106.52,29.57],[106.48,29.57],[106.48,29.52]]]}',
     '{"name":"閸楁绐涢柌鍥╃唵閺夊儓-12","mineralType":"闁炬繂婀￠惌?,"area":"5.8km铏?,"status":"active","company":"闁插秴绨￠惌澶哥瑹闂嗗棗娲?}',
     'MINING_MONITOR'),
    ('MINING_RIGHT', '{"type":"Polygon","coordinates":[[[106.35,29.68],[106.39,29.68],[106.39,29.73],[106.35,29.73],[106.35,29.68]]]}',
     '{"name":"閸氬牆绐涢柌鍥╃唵閺夊儏-03","mineralType":"閻撱倗鍋?,"area":"7.2km铏?,"status":"suspended","company":"闁插秴绨￠懗鑺ョ爱闂嗗棗娲?}',
     'MINING_MONITOR'),
    -- 閸欐ê瀵查崶鐐瀿
    ('MINING_PATCH', '{"type":"Polygon","coordinates":[[[106.55,29.55],[106.57,29.55],[106.57,29.58],[106.55,29.58],[106.55,29.55]]]}',
     '{"name":"濞撴繂瀵抽崣妯哄閸ョ偓鏋扨-07","changeType":"濡炲秷顫﹂崙蹇撶毌","area":"0.8km铏?,"detectedAt":"2026-06-20","confidence":0.93}',
     'MINING_MONITOR'),
    ('MINING_PATCH', '{"type":"Polygon","coordinates":[[[106.60,29.49],[106.62,29.49],[106.62,29.51],[106.60,29.51],[106.60,29.49]]]}',
     '{"name":"瀹告潙宕￠崣妯哄閸ョ偓鏋扨-12","changeType":"瀵よ櫣鐡氶幍鈺佺潔","area":"1.2km铏?,"detectedAt":"2026-06-18","confidence":0.88}',
     'MINING_MONITOR'),
    -- 瀵邦噣娓挎禍瀣╂
    ('SEISMIC_EVENT', '{"type":"Point","coordinates":[106.70,29.42]}',
     '{"name":"瀵邦噣娓挎禍瀣╂#2026-089","magnitude":1.2,"depth":"3.5km","time":"2026-06-25 14:30:00","station":"3閸欓鐝悙?}',
     'SHALE_GAS_WARNING'),
    ('SEISMIC_EVENT', '{"type":"Point","coordinates":[106.68,29.40]}',
     '{"name":"瀵邦噣娓挎禍瀣╂#2026-088","magnitude":0.8,"depth":"2.8km","time":"2026-06-25 10:15:00","station":"5閸欓鐝悙?}',
     'SHALE_GAS_WARNING')
) as t(layer_type, geometry_json, properties_json, scene_code)
where not exists (select 1 from mining_map_feature where layer_type = t.layer_type);

-- ============================================================
-- 4. 妫板嫯顒熺粔宥呯摍閺佺増宓?
-- ============================================================
insert into mining_alert(scene_code, level, title, description, location_json, feature_id)
select
    t.scene_code, t.level, t.title, t.description, t.location_json, t.feature_id
from (
    values
    ('MINING_MONITOR', 'RED',
     '閸楁鍎村鍌氱埗閸ョ偓鏋掗棃銏⑿濈搾鍛存閸?,
     '閻╂垶绁撮崚鎵唵閸栧搫宕￠柈銊︽煀婢х偛绱撶敮绋垮綁閸栨牕娴橀弬鎴礉闂堛垻袧鐡掑懓绻冮張鍫濇綆闂冨牆鈧偐娈?.3閸婂稄绱濋悿鎴滄妧鏉╂繆顫夊鈧柌鍥ㄦた閸斻劊鈧?,
     '{"lng":106.55,"lat":29.55}', 'f005'),
    ('SHALE_GAS_WARNING', 'ORANGE',
     '3閸欓鐝悙鐟颁簳闂囧洭顣跺▎鈥茬瑐閸?,
     '鏉?閺冦儱鍞?閸欓鐝悙鐟颁簳闂囧洣绨ㄦ禒鍫曨暥濞喡ょ窛娑撳﹤鎳嗘晶鐐插40%閿涘矂娓堕崗铏暈妞ら潧鍗氬鏂剧俺閸﹀搫鎳嗘潏鐟版勾鐠愩劎菙鐎规碍鈧佲偓?,
     '{"lng":106.70,"lat":29.42}', 'f007'),
    ('AI_PROSPECTING', 'YELLOW',
     '濞撴繀绗㈤崠妤€灏崺鐔稿閹诲繒绮ㄩ弸婊冪窡婢跺秵鐗?,
     '閺傛澘顤?婢跺嫰鐝鍌滃芳閹存劗鐔嗙敮锔肩礉娴ｅ秳绨径宥嗘絽閸︽澘鑸伴崠鐚寸礉瀵ら缚顔呭鈧仦鏇㈠櫣婢舵牠鐛欑拠浣碘偓?,
     '{"lng":106.62,"lat":29.48}', 'f002'),
    ('MINING_MONITOR', 'YELLOW',
     '閸氬牆绐涢柌鍥╃唵閺夊儏-03閸掔増婀￠幓鎰板晪',
     '闁插洨鐔嗛弶鍍?03鐏忓棔绨?0閺冦儱鎮楅崚鐗堟埂閿涘苯缍嬮崜宥囧Ц閹椒璐熼弳鍌氫粻閿涘矂娓剁涵顔款吇閺勵垰鎯佺紒顓熸埂閵?,
     '{"lng":106.37,"lat":29.70}', 'f009')
) as t(scene_code, level, title, description, location_json, feature_id)
where not exists (select 1 from mining_alert where title = t.title);

-- ============================================================
-- 5. 閼挎粌宕熼弶鍐鐞涖儱鍘栭敍姘瀵姴娴橀弻銉ф箙
-- ============================================================
insert into sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
                     is_frame, is_cache, menu_type, visible, status, perms, icon,
                     create_by, create_time, update_by, update_time, remark)
select nextval(pg_get_serial_sequence('sys_menu', 'menu_id')),
       '娑撯偓瀵姴娴橀弻銉ф箙', 2005, 3, '#', '', '', '', 1, 0, 'F', '0', '0',
       'mining:map:view', '#', 'admin', current_timestamp, '', null, ''
where not exists (select 1 from sys_menu where perms = 'mining:map:view');

select setval(pg_get_serial_sequence('sys_menu', 'menu_id'),
              coalesce((select max(menu_id) from sys_menu), 1),
              (select count(*) > 0 from sys_menu));


-- ============================================================
-- Source: sql/postgresql/04_mining_build_task.sql
-- ============================================================

-- ============================================================
-- 濡€崇€烽弸鍕紦娴犺濮?& 鐠嬪啰鏁ら弮銉ョ箶鐞?+ 閻樿埖鈧礁鐡ч崗?+ 閼挎粌宕熼弶鍐
-- 闂冭埖顔?閿涙碍鏆熼幑顔肩氨鐞涖儵缍堥敍鍫濆讲闁插秴顦查幍褑顢戦敍?-- ============================================================

-- 1. 濡€崇€烽弸鍕紦娴犺濮熺悰?create table if not exists mining_model_build_task (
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

-- 2. 濡€崇€风拫鍐暏閺冦儱绻旂悰?create table if not exists mining_model_call_log (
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

-- 3. 閺傛澘顤冨Ο鈥崇€烽悩鑸碘偓浣哥摟閸忕鈧》绱橴PLOADED 瀹告彃鐡ㄩ崷顭掔礉鐞涖儱鍘?BUILDING / BUILD_FAILED / IMAGE_READY / RUNNING閿?insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
select '閻じ绗熷Ο鈥崇€烽悩鑸碘偓?, 'mining_model_status', '0', 'admin', current_timestamp, 'Mining model statuses'
where not exists (select 1 from sys_dict_type where dict_type = 'mining_model_status');

with new_statuses(dict_sort, dict_label, dict_value, list_class, is_default, remark) as (
    values
        (15, '閺嬪嫬缂撴稉?,     'BUILDING',     'warning', 'N', ''),
        (16, '閺嬪嫬缂撴径杈Е',   'BUILD_FAILED',  'danger',  'N', ''),
        (17, '闂€婊冨剼鐏忚京鍗?,   'IMAGE_READY',   'primary', 'N', ''),
        (18, '鏉╂劘顢戞稉?,     'RUNNING',       'success', 'N', '')
)
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select dict_sort, dict_label, dict_value, 'mining_model_status', '', list_class, is_default, '0', 'admin', current_timestamp, remark
from new_statuses ns
where not exists (
    select 1 from sys_dict_data d
    where d.dict_type = 'mining_model_status' and d.dict_value = ns.dict_value
);

-- 4. 閺傛澘顤冮梹婊冨剼閻樿埖鈧礁鐡ч崗绋库偓纭风礄鐞涖儱鍘?BUILDING / IMAGE_READY / BUILD_FAILED閿?with new_image_statuses(dict_sort, dict_label, dict_value, list_class, is_default, remark) as (
    values
        (6, '閺嬪嫬缂撴稉?,   'BUILDING',     'warning', 'N', ''),
        (7, '闂€婊冨剼鐏忚京鍗?, 'IMAGE_READY',   'success', 'N', ''),
        (8, '閺嬪嫬缂撴径杈Е', 'BUILD_FAILED',  'danger',  'N', '')
)
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select dict_sort, dict_label, dict_value, 'mining_image_status', '', list_class, is_default, '0', 'admin', current_timestamp, remark
from new_image_statuses ns
where not exists (
    select 1 from sys_dict_data d
    where d.dict_type = 'mining_image_status' and d.dict_value = ns.dict_value
);

-- 5. 閺傛澘顤冮柈銊ц閻樿埖鈧礁鐡ч崗绋库偓纭风礄鐞涖儱鍘?STOPPED 閸︺劌鍑￠張澶婄摟閸忛晲鑵戦弮鎯扮儲鏉╁浄绱?
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select 8, '瀹告彃浠犲?, 'STOPPED', 'mining_deploy_status', '', 'danger', 'N', '0', 'admin', current_timestamp, ''
where not exists (
    select 1 from sys_dict_data d
    where d.dict_type = 'mining_deploy_status' and d.dict_value = 'STOPPED'
);

-- 6. 閺傛澘顤冩禒璇插缁鐎烽敍姘舵殔閸嶅繑鐎?insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select 0, '闂€婊冨剼閺嬪嫬缂?, 'IMAGE_BUILD', 'mining_task_type', '', 'primary', 'N', '0', 'admin', current_timestamp, ''
where not exists (
    select 1 from sys_dict_data d
    where d.dict_type = 'mining_task_type' and d.dict_value = 'IMAGE_BUILD'
);

-- 7. 閺傛澘顤冮懣婊冨礋閺夊啴妾洪敍姘€娲殔閸嶅繈鈧焦膩閸ㄥ顕涢幆鍛偓浣圭叀閻鎹㈤崝掳鈧浇鐨熼悽銊︽）韫?insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2114, '閺嬪嫬缂撻梹婊冨剼', 2003, 10, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:build', '#', 'admin', current_timestamp, '', null, ''),
    (2115, '濡€崇€风拠锔藉剰', 2003, 11, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:detail', '#', 'admin', current_timestamp, '', null, ''),
    (2116, '閺屻儳婀呮禒璇插', 2003, 12, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:tasks', '#', 'admin', current_timestamp, '', null, ''),
    (2117, '鐠嬪啰鏁ら弮銉ョ箶', 2003, 13, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:model:callLog', '#', 'admin', current_timestamp, '', null, '')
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

閿?- ============================================================
-- 濡€崇€风拫鍐暏閺冦儱绻旂€涙顔岀悰銉╃秷 + 閼挎粌宕熼弶鍐
-- 闂冭埖顔?閿涙艾褰查柌宥咁槻閹笛嗩攽
-- ============================================================

-- 1. 鐞涖儵缍?mining_model_call_log 缂傚搫銇戠€涙顔?
alter table if exists mining_model_call_log
    add column if not exists request_id varchar(64),
    add column if not exists api_url varchar(512),
    add column if not exists request_body text,
    add column if not exists response_body text,
    add column if not exists status_code integer,
    add column if not exists call_source varchar(32) not null default 'PLATFORM_TEST';

create index if not exists idx_mining_model_cl_request
    on mining_model_call_log (request_id);

-- 2. 閺傛澘顤冮懣婊冨礋閺夊啴妾洪敍姘侀崹瀣殶閻劍妫╄箛妤佺叀閻?insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
     is_frame, is_cache, menu_type, visible, status, perms, icon,
     create_by, create_time, update_by, update_time, remark)
values
    (2118, '鐠嬪啰鏁ら弮銉ョ箶', 2004, 5, '#', '', '', '', 1, 0, 'F', '0', '0',
     'mining:callLog:list', '#', 'admin', current_timestamp, '', null, ''),
    (2119, '鐠嬪啰鏁ら弮銉ョ箶鐠囷附鍎?, 2004, 6, '#', '', '', '', 1, 0, 'F', '0', '0',
     'mining:callLog:query', '#', 'admin', current_timestamp, '', null, ''),
    (2120, '濡€崇€稟PI濞村鐦?, 2004, 3, '#', '', '', '', 1, 0, 'F', '0', '0',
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

-- 3. call_source 鐎涙鍚€閿涘牆顩ч弸?dict_type 娑撳秴鐡ㄩ崷銊ュ灟閸掓稑缂撻敍?insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
select '鐠嬪啰鏁ら弶銉︾爱', 'mining_call_source', '0', 'admin', current_timestamp, 'API call source'
where not exists (select 1 from sys_dict_type where dict_type = 'mining_call_source');

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select 1, '楠炲啿褰村ù瀣槸', 'PLATFORM_TEST', 'mining_call_source', '', 'primary', 'Y', '0', 'admin', current_timestamp, ''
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
    add column if not exists task_scene varchar(64),
    add column if not exists data_type_source varchar(16) not null default 'AUTO';

create index if not exists idx_mining_dataset_custom_scene
    on mining_dataset(dataset_scene_id);

create index if not exists idx_mining_dataset_task_scene
    on mining_dataset(task_scene);

insert into mining_dataset_scene(scene_code, scene_name, sort, status, created_by)
values ('GENERAL', '闁氨鏁ら崷鐑樻珯', 0, '0', 'admin')
on conflict (scene_code) do update set
    scene_name = excluded.scene_name,
    status = '0';

delete from sys_menu
where perms in ('mining:datasetCategory:add', 'mining:datasetCategory:remove');

insert into sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
                     is_frame, is_cache, menu_type, visible, status, perms, icon,
                     create_by, create_time, update_by, update_time, remark)
values
    (2160, '閺佺増宓侀梿鍡楁簚閺咁垱鏌婃晶?, 2002, 8, '#', '', '', '', 1, 0, 'F', '0', '0',
     'mining:datasetScene:add', '#', 'admin', current_timestamp, '', null, ''),
    (2161, '閺佺増宓侀梿鍡楁簚閺咁垰鍨归梽?, 2002, 9, '#', '', '', '', 1, 0, 'F', '0', '0',
     'mining:datasetScene:remove', '#', 'admin', current_timestamp, '', null, '')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    perms = excluded.perms,
    update_by = 'admin',
    update_time = current_timestamp;


-- ============================================================
-- Resource category standard management
-- ============================================================
create table if not exists resource_category_standard (
    id bigserial primary key,
    category_type varchar(32) not null,
    category_name varchar(64) not null,
    category_code varchar(64) not null,
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone,
    constraint uk_resource_category_standard unique (category_type, category_code)
);

insert into resource_category_standard(category_type, category_name, category_code, created_by, created_time)
select category_type, category_name, category_code, 'admin', current_timestamp
from (values
    ('SPECIALTY', '鍦拌川', 'GEOLOGY'),
    ('SPECIALTY', '鐭夸骇', 'MINERAL'),
    ('SCENE', '鐩爣妫€娴?, 'object_detection'),
    ('SCENE', '璇箟鍒嗗壊', 'image_segmentation'),
    ('SCENE', '鍥炲綊棰勬祴', 'regression'),
    ('SCENE', '鏂囨湰鍒嗙被', 'text_classification'),
    ('SCENE', '鍥惧儚鍒嗙被', 'image_classification'),
    ('CATEGORY', '鍥惧儚', 'IMAGE'),
    ('CATEGORY', '鍏朵粬', 'OTHER'),
    ('CATEGORY', '琛ㄦ牸', 'TABLE'),
    ('CATEGORY', '鏂囨湰', 'TEXT'),
    ('CATEGORY', '璇煶', 'AUDIO')
) as v(category_type, category_name, category_code)
where not exists (
    select 1 from resource_category_standard s
    where s.category_type = v.category_type and s.category_code = v.category_code
);

insert into mining_dataset_scene(scene_code, scene_name, sort, status, created_by)
select scene_code, scene_name, sort, '0', 'admin'
from (values
    ('GEOLOGY', '鍦拌川', 1),
    ('MINERAL', '鐭夸骇', 2),
    ('OBJECT_DETECTION', '鐩爣妫€娴?, 3)
) as v(scene_code, scene_name, sort)
where not exists (select 1 from mining_dataset_scene s where s.scene_code = v.scene_code);

grant select, insert, update, delete
on table resource_category_standard
to ry;

grant usage, select
on sequence resource_category_standard_id_seq
to ry;

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2171, '璧勬簮鍒嗙被鏍囧噯鍒楄〃', 2004, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:list', '#', 'admin', current_timestamp, '', null, ''),
    (2172, '璧勬簮鍒嗙被鏍囧噯鏌ヨ', 2004, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:query', '#', 'admin', current_timestamp, '', null, ''),
    (2173, '璧勬簮鍒嗙被鏍囧噯鏂板', 2004, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:add', '#', 'admin', current_timestamp, '', null, ''),
    (2174, '璧勬簮鍒嗙被鏍囧噯淇敼', 2004, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:edit', '#', 'admin', current_timestamp, '', null, ''),
    (2175, '璧勬簮鍒嗙被鏍囧噯鍒犻櫎', 2004, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:remove', '#', 'admin', current_timestamp, '', null, '')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    perms = excluded.perms,
    update_by = 'admin',
    update_time = current_timestamp;
commit;
-- ============================================================
-- Source: sql/postgresql/07_model_test_rename.sql
-- ============================================================

-- 鐏忓棛骞囬張澶屽箚婢у啩鑵戦惃鍕ㄢ偓婊勀侀崹瀣ゴ鐠囨洍鈧繆褰嶉崡鏇熸纯閸氬秳璐熼垾婊勀侀崹瀣槸妤犲苯婧€閳ユ縿鈧?-- 鐠侯垳鏁遍妴浣虹矋娴犺泛鎷伴弶鍐閺嶅洩鐦戞穱婵囧瘮娑撳秴褰夐妴?update sys_menu
set menu_name = '濡€崇€风拠鏇㈢崣閸?,
    update_by = 'admin',
    update_time = current_timestamp
where menu_id = 2004
   or (path = 'model-test' and component = 'mining/model-test/index');


-- ============================================================
-- Source: sql/postgresql/08_dataset_v2_migration.sql
-- ============================================================

-- ============================================================
-- 閺佺増宓侀梿鍡欘吀閻炲棙膩閸?v2 鏉╀胶些
-- 閺€鐟板З閿?--   1. 閺傛澘顤?mining_dataset_version_file_tree閿涘牏澧楅張顒佹瀮娴犺埖鐖查敍?--   2. mining_dataset_version 婢х偛濮?archive_file_id閵嗕公ile_count閵嗕辜otal_size
--   3. 閺囧瓨鏌?mining_data_type 鐎涙鍚€閺佺増宓侀敍鍦汳AGE/TEXT/TABLE/AUDIO/OTHER閿?--   4. 鐞涖儱鍘?mining_dataset_scene 缁夊秴鐡欓弫鐗堝祦
-- 閹笛嗩攽閺傜懓绱￠敍姝眘ql -U ry -d ruoyi -f 08_dataset_v2_migration.sql
-- 楠炲倻鐡戠€瑰鍙忛敍姘閺?DDL 鐢?if not exists閿涘瓕ML 鐢?on conflict
-- ============================================================

begin;

-- ============================================================
-- 1. 閺傛澘顤冮悧鍫熸拱閺傚洣娆㈤弽鎴ｃ€?
-- 娑撯偓娑擃亞澧楅張顒€鍙ч懕鏂剧濡灚鏋冩禒鑸电埐閿涘苯鐡ㄩ崒?ZIP/閺傚洣娆㈡径纭呅掗崢瀣倵閻ㄥ嫬鍙忛柈銊︽瀮娴犺泛鍘撻弫鐗堝祦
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
    object_key varchar(1024),                 -- OSS 娑擃叀顕氶弬鍥︽閻ㄥ嫬鐤勯梽鍛摠閸?key
    checksum varchar(128),
    sort_order integer not null default 0,
    constraint fk_filetree_version foreign key (version_id)
        references mining_dataset_version (id) on delete cascade,
    constraint fk_filetree_parent foreign key (parent_id)
        references mining_dataset_version_file_tree (id) on delete cascade
);

create index if not exists idx_filetree_version on mining_dataset_version_file_tree (version_id);
create index if not exists idx_filetree_parent on mining_dataset_version_file_tree (parent_id);
create index if not exists idx_filetree_version_parent_sort on mining_dataset_version_file_tree (version_id, parent_id, sort_order, id);
create index if not exists idx_filetree_ext on mining_dataset_version_file_tree (file_ext);

grant select, insert, update, delete on table mining_dataset_version_file_tree to ry;
grant usage, select on sequence mining_dataset_version_file_tree_id_seq to ry;

-- ============================================================
-- 2. 閻楀牊婀扮悰銊ヮ杻閸旂姴鐡у▓纰夌礄閸忕厧顔愰弮褎鏆熼幑顕嗙礉閺傛澘顤冪€涙顔岄崗浣筋啅 null / 姒涙顓婚崐纭风礆
-- ============================================================
alter table mining_dataset_version
    add column if not exists archive_file_id bigint,
    add column if not exists file_count   integer not null default 0,
    add column if not exists total_size   bigint  not null default 0,
    add column if not exists subset_type  varchar(16) not null default 'TRAIN';

create index if not exists idx_mining_dataset_version_subset
    on mining_dataset_version (dataset_id, subset_type);

-- ============================================================
-- 3. 濞撳懐鎮婇弮褏澧楅弫鐗堝祦缁鐎风€涙鍚€楠炶埖褰冮崗銉︽煀閻楀牞绱? 缁紮绱?
-- ============================================================
delete from sys_dict_data where dict_type = 'mining_data_type';

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
values
    (1, '閸ユ儳鍎?, 'IMAGE', 'mining_data_type', '', 'primary', 'N', '0', 'admin', current_timestamp, '閸ユ儳鍎氱猾缁樻殶閹诡噣娉﹂敍姘瀻缁眹鈧焦顥呭ù瀣ㄢ偓浣稿瀻閸撳眰鈧副CR缁?),
    (2, '閺傚洦婀?, 'TEXT',  'mining_data_type', '', 'success', 'N', '0', 'admin', current_timestamp, '閺傚洦婀?鐠囶厽鏋￠弫鐗堝祦闂嗗棴绱癗ER閵嗕礁褰炲▔鏇炲瀻閺嬫劑鈧胶鐐曠拠鎴欌偓浣稿瀻缁崵鐡?),
    (3, '鐞涖劍鐗?, 'TABLE', 'mining_data_type', '', 'warning', 'N', '0', 'admin', current_timestamp, '缂佹挻鐎崠?鐞涖劍鐗搁弫鐗堝祦闂嗗棴绱癈SV閵嗕胶澹掑浣镐紣缁嬪鈧焦妞傛惔蹇旀殶閹诡喚鐡?),
    (4, '鐠囶參鐓?, 'AUDIO', 'mining_data_type', '', 'info',   'N', '0', 'admin', current_timestamp, '闂婃娊顣?鐠囶參鐓堕弫鐗堝祦闂嗗棴绱癆SR閵嗕箑TS閵嗕浇顕╃拠婵呮眽鐠囧棗鍩嗙粵?),
    (5, '閸忔湹绮?, 'OTHER', 'mining_data_type', '', 'default','Y', '0', 'admin', current_timestamp, '婢舵碍膩閹焦鍨ㄩ崗鏈电铂缁鐎烽弫鐗堝祦闂?);

-- ============================================================
-- 4. 鐞涖儱鍘栭弫鐗堝祦闂嗗棗婧€閺咁垳顫掔€涙劖鏆熼幑?-- ============================================================
insert into mining_dataset_scene (scene_code, scene_name, sort, status, created_by)
values
    ('GEOLOGY',              '閸︽媽宸?,                1,  '0', 'admin'),
    ('MINERAL',              '閻じ楠?,                2,  '0', 'admin'),
    ('NER',                  '閸涜棄鎮曠€圭偘缍嬬拠鍡楀焼(NER)',   1,  '0', 'admin'),
    ('SYNTAX',               '閸欍儲纭堕崚鍡樼€?,            2,  '0', 'admin'),
    ('OBJECT_DETECTION',     '閻╊喗鐖ｅΛ鈧ù?,            3,  '0', 'admin'),
    ('IMAGE_CLASSIFICATION', '閸ユ儳鍎氶崚鍡欒',            4,  '0', 'admin'),
    ('TEXT_CLASSIFICATION',  '閺傚洦婀伴崚鍡欒',            5,  '0', 'admin'),
    ('ASR',                  '鐠囶參鐓剁拠鍡楀焼(ASR)',       6,  '0', 'admin'),
    ('SENTIMENT',            '閹懏鍔呴崚鍡樼€?,            7,  '0', 'admin'),
    ('MACHINE_TRANSLATION',  '閺堝搫娅掔紙鏄忕槯',            8,  '0', 'admin'),
    ('SEMANTIC_SEGMENTATION','鐠囶厺绠熼崚鍡楀',            9,  '0', 'admin'),
    ('GENERAL',              '闁氨鏁ら崷鐑樻珯',            0,  '0', 'admin')
on conflict (scene_code) do update set
    scene_name = excluded.scene_name,
    sort       = excluded.sort,
    status     = excluded.status;


-- ============================================================
-- Resource category standard management
-- ============================================================
create table if not exists resource_category_standard (
    id bigserial primary key,
    category_type varchar(32) not null,
    category_name varchar(64) not null,
    category_code varchar(64) not null,
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone,
    constraint uk_resource_category_standard unique (category_type, category_code)
);

insert into resource_category_standard(category_type, category_name, category_code, created_by, created_time)
select category_type, category_name, category_code, 'admin', current_timestamp
from (values
    ('SPECIALTY', '鍦拌川', 'GEOLOGY'),
    ('SPECIALTY', '鐭夸骇', 'MINERAL'),
    ('SCENE', '鐩爣妫€娴?, 'object_detection'),
    ('SCENE', '璇箟鍒嗗壊', 'image_segmentation'),
    ('SCENE', '鍥炲綊棰勬祴', 'regression'),
    ('SCENE', '鏂囨湰鍒嗙被', 'text_classification'),
    ('SCENE', '鍥惧儚鍒嗙被', 'image_classification'),
    ('CATEGORY', '鍥惧儚', 'IMAGE'),
    ('CATEGORY', '鍏朵粬', 'OTHER'),
    ('CATEGORY', '琛ㄦ牸', 'TABLE'),
    ('CATEGORY', '鏂囨湰', 'TEXT'),
    ('CATEGORY', '璇煶', 'AUDIO')
) as v(category_type, category_name, category_code)
where not exists (
    select 1 from resource_category_standard s
    where s.category_type = v.category_type and s.category_code = v.category_code
);

insert into mining_dataset_scene(scene_code, scene_name, sort, status, created_by)
select scene_code, scene_name, sort, '0', 'admin'
from (values
    ('GEOLOGY', '鍦拌川', 1),
    ('MINERAL', '鐭夸骇', 2),
    ('OBJECT_DETECTION', '鐩爣妫€娴?, 3)
) as v(scene_code, scene_name, sort)
where not exists (select 1 from mining_dataset_scene s where s.scene_code = v.scene_code);

grant select, insert, update, delete
on table resource_category_standard
to ry;

grant usage, select
on sequence resource_category_standard_id_seq
to ry;

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2171, '璧勬簮鍒嗙被鏍囧噯鍒楄〃', 2004, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:list', '#', 'admin', current_timestamp, '', null, ''),
    (2172, '璧勬簮鍒嗙被鏍囧噯鏌ヨ', 2004, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:query', '#', 'admin', current_timestamp, '', null, ''),
    (2173, '璧勬簮鍒嗙被鏍囧噯鏂板', 2004, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:add', '#', 'admin', current_timestamp, '', null, ''),
    (2174, '璧勬簮鍒嗙被鏍囧噯淇敼', 2004, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:edit', '#', 'admin', current_timestamp, '', null, ''),
    (2175, '璧勬簮鍒嗙被鏍囧噯鍒犻櫎', 2004, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:remove', '#', 'admin', current_timestamp, '', null, '')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    perms = excluded.perms,
    update_by = 'admin',
    update_time = current_timestamp;
commit;
-- ============================================================
-- Source: sql/postgresql/09_model_scene_resource_migration.sql
-- ============================================================

-- ============================================================
-- Model scene and deployment resource migration
-- Purpose:
--   1. Rename model menu to 閹恒劎鎮婂Ο鈥崇€风粻锛勬倞
--   2. Reuse dataset scenes as model usage scenes
--   3. Store CPU/GPU choices on deployment records
-- ============================================================

begin;

alter table mining_model
    add column if not exists dataset_scene_id bigint;

alter table mining_model
    add column if not exists task_scene varchar(64);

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

create index if not exists idx_mining_model_task_scene
    on mining_model (task_scene);

alter table mining_model_deploy
    add column if not exists cpu_limit numeric(6,2),
    add column if not exists gpu_count int not null default 0;

update sys_menu
set menu_name = '閹恒劎鎮婂Ο鈥崇€风粻锛勬倞',
    remark = '閹恒劎鎮婂Ο鈥崇€风挧鍕爱鎼?,
    update_by = 'admin',
    update_time = current_timestamp
where menu_id = 2003 or perms = 'mining:model:list';


-- ============================================================
-- Resource category standard management
-- ============================================================
create table if not exists resource_category_standard (
    id bigserial primary key,
    category_type varchar(32) not null,
    category_name varchar(64) not null,
    category_code varchar(64) not null,
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone,
    constraint uk_resource_category_standard unique (category_type, category_code)
);

insert into resource_category_standard(category_type, category_name, category_code, created_by, created_time)
select category_type, category_name, category_code, 'admin', current_timestamp
from (values
    ('SPECIALTY', '鍦拌川', 'GEOLOGY'),
    ('SPECIALTY', '鐭夸骇', 'MINERAL'),
    ('SCENE', '鐩爣妫€娴?, 'object_detection'),
    ('SCENE', '璇箟鍒嗗壊', 'image_segmentation'),
    ('SCENE', '鍥炲綊棰勬祴', 'regression'),
    ('SCENE', '鏂囨湰鍒嗙被', 'text_classification'),
    ('SCENE', '鍥惧儚鍒嗙被', 'image_classification'),
    ('CATEGORY', '鍥惧儚', 'IMAGE'),
    ('CATEGORY', '鍏朵粬', 'OTHER'),
    ('CATEGORY', '琛ㄦ牸', 'TABLE'),
    ('CATEGORY', '鏂囨湰', 'TEXT'),
    ('CATEGORY', '璇煶', 'AUDIO')
) as v(category_type, category_name, category_code)
where not exists (
    select 1 from resource_category_standard s
    where s.category_type = v.category_type and s.category_code = v.category_code
);

insert into mining_dataset_scene(scene_code, scene_name, sort, status, created_by)
select scene_code, scene_name, sort, '0', 'admin'
from (values
    ('GEOLOGY', '鍦拌川', 1),
    ('MINERAL', '鐭夸骇', 2),
    ('OBJECT_DETECTION', '鐩爣妫€娴?, 3)
) as v(scene_code, scene_name, sort)
where not exists (select 1 from mining_dataset_scene s where s.scene_code = v.scene_code);

grant select, insert, update, delete
on table resource_category_standard
to ry;

grant usage, select
on sequence resource_category_standard_id_seq
to ry;

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2171, '璧勬簮鍒嗙被鏍囧噯鍒楄〃', 2004, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:list', '#', 'admin', current_timestamp, '', null, ''),
    (2172, '璧勬簮鍒嗙被鏍囧噯鏌ヨ', 2004, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:query', '#', 'admin', current_timestamp, '', null, ''),
    (2173, '璧勬簮鍒嗙被鏍囧噯鏂板', 2004, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:add', '#', 'admin', current_timestamp, '', null, ''),
    (2174, '璧勬簮鍒嗙被鏍囧噯淇敼', 2004, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:edit', '#', 'admin', current_timestamp, '', null, ''),
    (2175, '璧勬簮鍒嗙被鏍囧噯鍒犻櫎', 2004, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:remove', '#', 'admin', current_timestamp, '', null, '')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    perms = excluded.perms,
    update_by = 'admin',
    update_time = current_timestamp;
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


-- ============================================================
-- ============================================================
-- Training algorithm management placeholder
-- ============================================================

delete from sys_role_menu where menu_id in (select menu_id from sys_menu where parent_id = 2007);
delete from sys_menu where parent_id = 2007;

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2007, 'Training Algorithm Management', 2000, 7, 'training-algorithm', 'mining/training-algorithm/index', '', 'MiningTrainingAlgorithm', 1, 0, 'C', '0', '0', 'mining:training:algorithm:list', 'education', 'admin', current_timestamp, '', null, 'Training algorithm management placeholder page')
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

select setval(pg_get_serial_sequence('sys_menu', 'menu_id'),
              coalesce((select max(menu_id) from sys_menu), 1),
              (select count(*) > 0 from sys_menu));

-- ============================================================
-- Training algorithm management real execution
-- ============================================================

create table if not exists mining_training_algorithm (
    id bigserial primary key,
    algorithm_name varchar(128) not null,
    algorithm_code varchar(64) not null unique,
    dataset_scene_id bigint not null,
    algorithm_type varchar(64),
    dataset_type varchar(64),
    framework varchar(64),
    version_no varchar(32) not null default '1.0.0',
    package_file_id bigint not null,
    training_image_ref varchar(512),
    image_status varchar(32) default 'PENDING',
    image_fail_reason varchar(1000),
    image_build_log_file_id bigint,
    entrypoint varchar(255) not null default 'python train.py',
    default_params_json jsonb,
    status varchar(32) not null default 'ENABLED',
    description text,
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone,
    remark varchar(500),
    constraint fk_mining_training_algorithm_file foreign key (package_file_id) references mining_file_record (id),
    constraint fk_mining_training_algorithm_specialty foreign key (dataset_scene_id) references resource_category_standard (id)
);

create index if not exists idx_mining_training_algorithm_status on mining_training_algorithm (status);
create index if not exists idx_mining_training_algorithm_type on mining_training_algorithm (algorithm_type, dataset_type);
create index if not exists idx_mining_training_algorithm_dataset_scene on mining_training_algorithm (dataset_scene_id);

create table if not exists mining_training_job (
    id bigserial primary key,
    job_no varchar(64) not null unique,
    algorithm_id bigint not null,
    dataset_id bigint not null,
    dataset_version_id bigint not null,
    task_id bigint,
    status varchar(32) not null default 'PENDING',
    stage varchar(64),
    progress integer not null default 0,
    params_json jsonb,
    cpu_limit numeric(6,2),
    memory_limit varchar(32),
    gpu_count int not null default 0,
    gpu_device_ids varchar(200),
    timeout_minutes int not null default 720,
    metrics_json jsonb,
    artifact_file_id bigint,
    model_file_id bigint,
    log_file_id bigint,
    output_summary text,
    local_work_dir varchar(1000),
    local_resource_status varchar(32),
    local_resource_size bigint,
    local_resource_file_count integer,
    fail_reason varchar(1000),
    started_time timestamp without time zone,
    finished_time timestamp without time zone,
    cleaned_time timestamp without time zone,
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone,
    remark varchar(500),
    constraint fk_mining_training_job_algorithm foreign key (algorithm_id) references mining_training_algorithm (id),
    constraint fk_mining_training_job_dataset foreign key (dataset_id) references mining_dataset (id),
    constraint fk_mining_training_job_version foreign key (dataset_version_id) references mining_dataset_version (id),
    constraint fk_mining_training_job_task foreign key (task_id) references mining_task (id),
    constraint fk_mining_training_job_artifact foreign key (artifact_file_id) references mining_file_record (id),
    constraint fk_mining_training_job_model foreign key (model_file_id) references mining_file_record (id),
    constraint fk_mining_training_job_log foreign key (log_file_id) references mining_file_record (id),
    constraint ck_mining_training_job_progress check (progress >= 0 and progress <= 100)
);

create index if not exists idx_mining_training_job_algorithm on mining_training_job (algorithm_id);
create index if not exists idx_mining_training_job_status on mining_training_job (status, created_time desc);
create index if not exists idx_mining_training_job_task on mining_training_job (task_id);

alter table if exists mining_training_job
    add column if not exists cpu_limit numeric(6,2),
    add column if not exists memory_limit varchar(32),
    add column if not exists gpu_count int not null default 0,
    add column if not exists gpu_device_ids varchar(200),
    add column if not exists timeout_minutes int not null default 720;

comment on column mining_training_job.cpu_limit is 'Training Docker CPU limit, maps to docker run --cpus';
comment on column mining_training_job.memory_limit is 'Training Docker memory limit, maps to docker run --memory';
comment on column mining_training_job.gpu_count is 'Training GPU count';
comment on column mining_training_job.gpu_device_ids is 'Comma-separated NVIDIA/Docker GPU device indexes';
comment on column mining_training_job.timeout_minutes is 'Training container max runtime in minutes';

grant select, insert, update, delete
on table mining_training_algorithm, mining_training_job
to ry;

grant usage, select
on sequence mining_training_algorithm_id_seq, mining_training_job_id_seq
to ry;

insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
select '璁粌绠楁硶鐘舵€?, 'mining_training_algorithm_status', '0', 'admin', current_timestamp, 'Training algorithm statuses'
where not exists (select 1 from sys_dict_type where dict_type = 'mining_training_algorithm_status');

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select dict_sort, dict_label, dict_value, dict_type, '', list_class, is_default, '0', 'admin', current_timestamp, ''
from (values
    (1, '鍚敤', 'ENABLED', 'mining_training_algorithm_status', 'success', 'Y'),
    (2, '鍋滅敤', 'DISABLED', 'mining_training_algorithm_status', 'info', 'N'),
    (3, '宸插垹闄?, 'DELETED', 'mining_training_algorithm_status', 'danger', 'N')
) as v(dict_sort, dict_label, dict_value, dict_type, list_class, is_default)
where not exists (
    select 1 from sys_dict_data d where d.dict_type = v.dict_type and d.dict_value = v.dict_value
);

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
select 11, '璁粌浠诲姟鎵ц', 'TRAINING_JOB_RUN', 'mining_task_type', '', 'primary', 'N', '0', 'admin', current_timestamp, ''
where not exists (
    select 1 from sys_dict_data d where d.dict_type = 'mining_task_type' and d.dict_value = 'TRAINING_JOB_RUN'
);

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2161, '璁粌绠楁硶鏌ョ湅', 2007, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:training:algorithm:query', '#', 'admin', current_timestamp, '', null, ''),
    (2162, '璁粌绠楁硶涓婁紶', 2007, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:training:algorithm:upload', '#', 'admin', current_timestamp, '', null, ''),
    (2163, '璁粌绠楁硶淇敼', 2007, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:training:algorithm:edit', '#', 'admin', current_timestamp, '', null, ''),
    (2164, '璁粌绠楁硶鍒犻櫎', 2007, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:training:algorithm:remove', '#', 'admin', current_timestamp, '', null, ''),
    (2165, '璁粌浠诲姟鍒楄〃', 2007, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:training:job:list', '#', 'admin', current_timestamp, '', null, ''),
    (2166, '璁粌浠诲姟鏌ョ湅', 2007, 6, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:training:job:query', '#', 'admin', current_timestamp, '', null, ''),
    (2167, '鍙戣捣璁粌浠诲姟', 2007, 7, '#', '', '', '', 1, 0, 'F', '0', '0', 'mining:training:job:add', '#', 'admin', current_timestamp, '', null, '')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    perms = excluded.perms,
    update_by = 'admin',
    update_time = current_timestamp;


-- ============================================================
-- Resource category standard management
-- ============================================================
create table if not exists resource_category_standard (
    id bigserial primary key,
    category_type varchar(32) not null,
    category_name varchar(64) not null,
    category_code varchar(64) not null,
    created_by varchar(64),
    created_time timestamp without time zone default current_timestamp,
    updated_by varchar(64),
    updated_time timestamp without time zone,
    constraint uk_resource_category_standard unique (category_type, category_code)
);

insert into resource_category_standard(category_type, category_name, category_code, created_by, created_time)
select category_type, category_name, category_code, 'admin', current_timestamp
from (values
    ('SPECIALTY', '鍦拌川', 'GEOLOGY'),
    ('SPECIALTY', '鐭夸骇', 'MINERAL'),
    ('SCENE', '鐩爣妫€娴?, 'object_detection'),
    ('SCENE', '璇箟鍒嗗壊', 'image_segmentation'),
    ('SCENE', '鍥炲綊棰勬祴', 'regression'),
    ('SCENE', '鏂囨湰鍒嗙被', 'text_classification'),
    ('SCENE', '鍥惧儚鍒嗙被', 'image_classification'),
    ('CATEGORY', '鍥惧儚', 'IMAGE'),
    ('CATEGORY', '鍏朵粬', 'OTHER'),
    ('CATEGORY', '琛ㄦ牸', 'TABLE'),
    ('CATEGORY', '鏂囨湰', 'TEXT'),
    ('CATEGORY', '璇煶', 'AUDIO')
) as v(category_type, category_name, category_code)
where not exists (
    select 1 from resource_category_standard s
    where s.category_type = v.category_type and s.category_code = v.category_code
);

insert into mining_dataset_scene(scene_code, scene_name, sort, status, created_by)
select scene_code, scene_name, sort, '0', 'admin'
from (values
    ('GEOLOGY', '鍦拌川', 1),
    ('MINERAL', '鐭夸骇', 2),
    ('OBJECT_DETECTION', '鐩爣妫€娴?, 3)
) as v(scene_code, scene_name, sort)
where not exists (select 1 from mining_dataset_scene s where s.scene_code = v.scene_code);

grant select, insert, update, delete
on table resource_category_standard
to ry;

grant usage, select
on sequence resource_category_standard_id_seq
to ry;

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values
    (2171, '璧勬簮鍒嗙被鏍囧噯鍒楄〃', 2004, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:list', '#', 'admin', current_timestamp, '', null, ''),
    (2172, '璧勬簮鍒嗙被鏍囧噯鏌ヨ', 2004, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:query', '#', 'admin', current_timestamp, '', null, ''),
    (2173, '璧勬簮鍒嗙被鏍囧噯鏂板', 2004, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:add', '#', 'admin', current_timestamp, '', null, ''),
    (2174, '璧勬簮鍒嗙被鏍囧噯淇敼', 2004, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:edit', '#', 'admin', current_timestamp, '', null, ''),
    (2175, '璧勬簮鍒嗙被鏍囧噯鍒犻櫎', 2004, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'resource:categoryStandard:remove', '#', 'admin', current_timestamp, '', null, '')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    perms = excluded.perms,
    update_by = 'admin',
    update_time = current_timestamp;
commit;


