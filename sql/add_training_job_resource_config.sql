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
