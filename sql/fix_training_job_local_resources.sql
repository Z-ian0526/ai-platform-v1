-- Training job local resource explorer fields
alter table if exists mining_training_job
    add column if not exists local_work_dir varchar(1000),
    add column if not exists local_resource_status varchar(32),
    add column if not exists local_resource_size bigint,
    add column if not exists local_resource_file_count integer,
    add column if not exists cleaned_time timestamp without time zone;

comment on column mining_training_job.local_work_dir is 'Backend local temporary training workspace path';
comment on column mining_training_job.local_resource_status is 'Local resource status: RUNNING, AVAILABLE, MISSING, CLEANED, UNKNOWN';
comment on column mining_training_job.local_resource_size is 'Local training workspace total file size in bytes';
comment on column mining_training_job.local_resource_file_count is 'Local training workspace file count';
comment on column mining_training_job.cleaned_time is 'Local training workspace cleanup time';
