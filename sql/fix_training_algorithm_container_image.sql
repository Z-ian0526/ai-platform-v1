alter table if exists mining_training_algorithm
    add column if not exists training_image_ref varchar(512),
    add column if not exists image_status varchar(32) default 'PENDING',
    add column if not exists image_fail_reason varchar(1000),
    add column if not exists image_build_log_file_id bigint;

comment on column mining_training_algorithm.training_image_ref is 'Docker image ref built from the uploaded training algorithm package';
comment on column mining_training_algorithm.image_status is 'Training image build status: PENDING, BUILDING, READY, FAILED';
comment on column mining_training_algorithm.image_fail_reason is 'Training image build failure reason';
comment on column mining_training_algorithm.image_build_log_file_id is 'Optional build log file record id';
