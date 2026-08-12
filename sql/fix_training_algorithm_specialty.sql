-- 训练算法接入资源分类标准中的专业字段。
-- 历史训练算法默认归属到“矿产(MINERAL)”专业。

insert into resource_category_standard(category_type, category_name, category_code, created_by, created_time)
select 'SPECIALTY', '矿产', 'MINERAL', 'admin', current_timestamp
where not exists (
    select 1
    from resource_category_standard
    where category_type = 'SPECIALTY'
      and category_code = 'MINERAL'
);

alter table if exists mining_training_algorithm
    add column if not exists dataset_scene_id bigint;

update mining_training_algorithm
set dataset_scene_id = (
    select id
    from resource_category_standard
    where category_type = 'SPECIALTY'
      and category_code = 'MINERAL'
    limit 1
)
where dataset_scene_id is null;

alter table if exists mining_training_algorithm
    alter column dataset_scene_id set not null;

create index if not exists idx_mining_training_algorithm_dataset_scene
    on mining_training_algorithm (dataset_scene_id);

do $$
begin
    if not exists (
        select 1
        from pg_constraint
        where conname = 'fk_mining_training_algorithm_specialty'
    ) then
        alter table mining_training_algorithm
            add constraint fk_mining_training_algorithm_specialty
            foreign key (dataset_scene_id) references resource_category_standard (id);
    end if;
end $$;
