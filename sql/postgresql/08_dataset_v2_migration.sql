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
