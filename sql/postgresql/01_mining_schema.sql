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
    updated_time timestamp without time zone
);

create index if not exists idx_mining_model_status on mining_model (status);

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
