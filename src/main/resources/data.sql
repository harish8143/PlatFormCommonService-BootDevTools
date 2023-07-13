CREATE SCHEMA ##SCHEMA_NAME##;

ALTER SCHEMA ##SCHEMA_NAME## OWNER to postgres;

GRANT ALL ON SCHEMA ##SCHEMA_NAME## TO postgres WITH GRANT OPTION;




CREATE TABLE ##SCHEMA_NAME##.rpa_bot_main_scheduler
(
    schedular_id bigserial NOT NULL,
    version character varying(255) ,
    bot_name character varying(255) ,
    bot_scheduler_status character varying(255) ,
    current_running_interval integer,
    next_run_interval integer,
    numberof_repetitions integer,
    occurence_repetations integer,
    bot_id character varying(255) ,
    last_run_time character varying(255),
    next_run_time character varying(255),
    created_at timestamp without time zone,
modified_at timestamp without time zone,
modified_by character varying(255),
created_by character varying(255),
    CONSTRAINT rpa_bot_main_scheduler_pkey PRIMARY KEY (schedular_id)
);


CREATE TABLE ##SCHEMA_NAME##.rpa_config_bot_environment_active_version
(
   bot_version_env_id bigserial NOT NULL ,
    bot_id integer NOT NULL,
    bot_name character varying(255),
    bot_run_status_id integer,
    created_by character varying(255),
    created_at timestamp without time zone,
   last_submitted_by character varying(255) ,
    last_submitted_at timestamp without time zone,
    version integer,
    version_new character varying COLLATE pg_catalog."default",
    version_type character varying COLLATE pg_catalog."default",
    comments character varying COLLATE pg_catalog."default",
    bot_schedular_id integer,
    is_predefined boolean,
    botschedularid integer,
	rpa_bot_diagram character varying COLLATE pg_catalog."default",
    cateogry_id bigint,
    process_intelligence_id bigint,
    bpmn_process_name character varying COLLATE pg_catalog."default",
    bpmn_process_id bigint,
    category_id integer,
    execution_mode character varying(2) COLLATE pg_catalog."default" NOT NULL DEFAULT 'v2'::character varying,
    start_stop_coordinate text COLLATE pg_catalog."default",
    CONSTRAINT rpa_config_bot_environment_active_version_pkey PRIMARY KEY (bot_version_env_id),
    CONSTRAINT uk_4y2ak4a9blk4h6nwj3g5fw5g2 UNIQUE (bot_id),
    CONSTRAINT fkoufbwd3gru88i8fdxwpfx868t FOREIGN KEY (bot_schedular_id)
        REFERENCES ##SCHEMA_NAME##.rpa_bot_main_scheduler (schedular_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT fsdvsafdves FOREIGN KEY (bot_id)
        REFERENCES public.rpa_meta_bot_master (bot_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);

ALTER TABLE ##SCHEMA_NAME##.rpa_config_bot_environment_active_version
ADD COLUMN is_bot_compiled boolean;

CREATE TABLE ##SCHEMA_NAME##.rpa_config_environment
(
    environment_id bigserial NOT NULL,
    active_status integer,
    active_timestamp timestamp without time zone,
    agent_path character varying(255),
    comments character varying(255),
    connection_type character varying(255),
    created_timestamp timestamp without time zone,
    deploy_status boolean,
    environment_name character varying(255),
    environment_type character varying(255),
    host_address character varying(255),
    org_id integer,
    password character varying(255),
    port_number integer,
    username character varying(255),
    tenant_id character varying(255),
    created_by character varying(255),
    modified_by character varying(255),
    modified_timestamp timestamp without time zone,
    category_id integer,
    CONSTRAINT rpa_config_environment_pkey PRIMARY KEY (environment_id)
);


CREATE TABLE ##SCHEMA_NAME##.rpa_config_bot_environment_mapping
(
    mapper_id bigserial NOT NULL ,
    bot_id integer,
    environment_id integer,
    version integer,
    created_at timestamp without time zone,
modified_at timestamp without time zone,
modified_by character varying(255),
created_by character varying(255),
agent_token character varying(1000),
    CONSTRAINT rpa_config_bot_environment_mapping_pkey PRIMARY KEY (mapper_id),
    CONSTRAINT eargaesrfwsdfa FOREIGN KEY (environment_id)
        REFERENCES ##SCHEMA_NAME##.rpa_config_environment (environment_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT ergfsadrgferte FOREIGN KEY (bot_id)
        REFERENCES ##SCHEMA_NAME##.rpa_config_bot_environment_active_version (bot_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);

CREATE SEQUENCE  ##SCHEMA_NAME##.rpa_config_connections_connection_id_seq
INCREMENT 1
START 1
MINVALUE 1
MAXVALUE 9223372036854775807
CACHE 1;


ALTER SEQUENCE  ##SCHEMA_NAME##.rpa_config_connections_connection_id_seq
OWNER TO postgres;

CREATE TABLE ##SCHEMA_NAME##.rpa_config_connections
(
    connection_id integer NOT NULL,
    connection_name character varying(255) COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    database_type character varying(255) COLLATE pg_catalog."default",
    databasename character varying(255) COLLATE pg_catalog."default",
    host_address character varying(255) COLLATE pg_catalog."default",
    modified_by character varying(255) COLLATE pg_catalog."default",
    modified_timestamp timestamp without time zone,
    password character varying(255) COLLATE pg_catalog."default",
    port_number integer,
    schema character varying(255) COLLATE pg_catalog."default",
    username character varying(255) COLLATE pg_catalog."default",
    active_status integer,
    tenant_id character varying(255) COLLATE pg_catalog."default",
    category_id integer,
    role character varying(255) COLLATE pg_catalog."default",
    warehouse character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT rpa_config_connections_pkey PRIMARY KEY (connection_id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

 

ALTER TABLE ##SCHEMA_NAME##.rpa_config_connections
    OWNER to postgres;


CREATE TABLE ##SCHEMA_NAME##.rpa_config_bot_version
(
    bot_version_id bigserial NOT NULL,
    bot_id integer,
    created_by character varying(255),
    created_timestamp timestamp without time zone,
    version_id integer,
    version_status integer,
    bot_active_version_id integer NOT NULL,
    CONSTRAINT rpa_config_bot_version_pkey PRIMARY KEY (bot_version_id),
    CONSTRAINT fkqkx6j1xwfq9e27k5bioqqies5 FOREIGN KEY (bot_active_version_id)
        REFERENCES ##SCHEMA_NAME##.rpa_config_bot_environment_active_version (bot_version_env_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);


CREATE TABLE ##SCHEMA_NAME##.rpa_config_sequence
(
    bot_sequence_id bigserial NOT NULL,
    bot_id integer,
    incoming_task_id character varying(255),
    outgoing_task_id character varying(255),
    sequence_name character varying(255),
    bot_active_version_id integer NOT NULL,
    version integer,
    CONSTRAINT rpa_config_sequence_pkey PRIMARY KEY (bot_sequence_id),
    CONSTRAINT fk3o8rxnjjjwrkqw68rus542q9g FOREIGN KEY (bot_active_version_id)
        REFERENCES ##SCHEMA_NAME##.rpa_config_bot_environment_active_version (bot_version_env_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);



CREATE TABLE ##SCHEMA_NAME##.rpa_config_task
(
    bot_task_id bigserial NOT NULL ,
    bot_id integer,
    incoming_sequence_id character varying(255),
    outgoing_sequence_id character varying(255),
    task_meta_id integer,
    task_name character varying(255),
    version integer,
    version_new character varying(255),
    bot_active_version_id integer NOT NULL,
    task_sub_category_id character varying(255),
    x_coordinate character varying(255),
    task_configuration character varying(25000),
    y_coordinate character varying(255),
    node_id character varying(255),
    action_uuid character varying(255),
    is_connectionmanagertask boolean DEFAULT false,
    CONSTRAINT rpa_config_task_pkey PRIMARY KEY (bot_task_id),
    CONSTRAINT fk7b3hrnm45agwu4rkif6xhsnua FOREIGN KEY (bot_active_version_id)
        REFERENCES ##SCHEMA_NAME##.rpa_config_bot_environment_active_version (bot_version_env_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);



CREATE TABLE ##SCHEMA_NAME##.rpa_config_task_attr
(
    bot_task_attr_id bigserial NOT NULL ,
    attr_value text ,
    bot_task_id integer,
    meta_attr_id integer,
    meta_attr_value character varying(255),
    CONSTRAINT rpa_config_task_attr_pkey PRIMARY KEY (bot_task_attr_id),
    CONSTRAINT fkbcgd7wbadt0nd0pfdxjm7tr8l FOREIGN KEY (bot_task_id)
        REFERENCES ##SCHEMA_NAME##.rpa_config_task (bot_task_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);



CREATE TABLE ##SCHEMA_NAME##.rpa_each_bot_schedule_intervals
(
      interval_id bigserial NOT NULL ,
    bot_action_status character varying(255),
    bot_name character varying(255),
    bot_version character varying(255),
    bot_completed_runs character varying(255),
    end_date character varying(255),
    execution_status character varying(255),
    next_run_time character varying(255),
    schedule_interval character varying(255),
    schedular_interval_id integer,
    start_date character varying(255),
    time_zone character varying(255),
    bot_id character varying(255),
    last_run_time character varying(255),
    created_at timestamp without time zone,
modified_at timestamp without time zone,
modified_by character varying(255),
created_by character varying(255),
bot_source character varying(255),
    CONSTRAINT rpa_each_bot_schedule_intervals_pkey PRIMARY KEY (interval_id)
);



CREATE TABLE ##SCHEMA_NAME##.so_process_logs 
(
process_log_id  bigserial not null,
end_timestamp timestamp,
process_id integer,
process_run_id integer,
start_timestamp timestamp,
execution_status varchar(255),
env_id integer,
approved_status varchar(255),
 assigned_user_id character varying,
    task_id bigint,
primary key (process_log_id)
);


CREATE TABLE ##SCHEMA_NAME##.rpa_logs_level_1
(
    rpa_log_id bigserial NOT NULL ,
    bot_id integer,
    end_task character varying(255),
    end_timestamp timestamp without time zone,
    system_env_id integer,
    log_statement character varying(255),
    run_id integer,
    run_status integer,
    start_task character varying(255) ,
    start_timestamp timestamp without time zone,
    version integer,
    version_new character varying(255) ,
    process_id integer,
    process_run_id integer,
   CONSTRAINT rpa_logs_level_1_pkey PRIMARY KEY (rpa_log_id)
);



CREATE TABLE ##SCHEMA_NAME##.rpa_logs_level_2
(
    log_id bigserial NOT NULL ,
    bot_id integer,
    end_timestamp timestamp without time zone,
    error_message text,
    error_timestamp timestamp without time zone,
    run_id integer,
    start_timestamp timestamp without time zone,
    status integer,
    task_id integer,
    version integer,
    version_new character varying(255),
    iteration_id integer,
    CONSTRAINT rpa_logs_level_2_pkey PRIMARY KEY (log_id)
);

ALTER TABLE ##SCHEMA_NAME##.rpa_logs_level_2
ADD COLUMN parent_log_id INTEGER REFERENCES ##SCHEMA_NAME##.rpa_logs_level_2(log_id);

ALTER TABLE ##SCHEMA_NAME##.rpa_logs_level_2
ADD COLUMN iteration_stack TEXT;



CREATE TABLE ##SCHEMA_NAME##.rpa_outputbox
(
    id bigserial NOT NULL ,
    bot_id integer,
    input_ref_name character varying(255) ,
    output json,
    run_id integer,
    version integer,
    view_type character varying(255) ,
    CONSTRAINT rpa_outputbox_pkey PRIMARY KEY (id)
);

 

CREATE TABLE ##SCHEMA_NAME##.so_config_human_tasks
(
    task_id bigserial NOT NULL ,
    process_id integer NOT NULL,
    task_name character varying ,
    assigned_user_id character varying ,
    bot_id character varying COLLATE pg_catalog."default",
    success_task character varying ,
    failure_task character varying ,
    status character varying ,
    created_at timestamp without time zone,
    modified_at timestamp without time zone,
    modified_by character varying(255),
    created_by character varying(255),
    task_type character varying(255),
    source_type character varying(255),
    file_name character varying(255),
    file_type character varying(255),
    task_owner character varying(255),
    seq_num integer,
    enable_task boolean,
    CONSTRAINT so_config_human_tasks_pkey PRIMARY KEY (task_id)
);
 /*
     * Adding taskOwner field
     */

CREATE TABLE ##SCHEMA_NAME##.so_config_process_scheduler
(
process_schedular_id bigserial not null,
schedular_action_status varchar(255),
end_date varchar(255),
last_execution_status varchar(255),
schedule_interval varchar(255),
last_run_time varchar(255),
next_run_time varchar(255),
process_id int4,
process_name varchar(255),
start_date varchar(255),
timezone varchar(255),
env_id integer,
primary key (process_schedular_id)
);

CREATE TABLE ##SCHEMA_NAME##.SO_SLAConfig 
( 
  bot_name character varying(255) COLLATE pg_catalog."default", 
  bot_source character varying COLLATE pg_catalog."default", 
  breach_actual_alerts character varying COLLATE pg_catalog."default", 
  cascading_impact boolean, 
  expected_executiontime date, 
  process_name character varying(255) COLLATE pg_catalog."default", 
  retries_interval integer, 
  sla_config_id integer, 
  system_impacted character varying(255) COLLATE pg_catalog."default", 
  task_owner character varying(255) COLLATE pg_catalog."default", 
  threshold_limit integer, 
  total_retries integer, 
  notification_type character varying COLLATE pg_catalog."default", 
  bot_id integer,
  notification_status integer,
  config_id integer NOT NULL,
  CONSTRAINT "SO_SLAConfig_pkey" PRIMARY KEY (config_id) )
  WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

CREATE TABLE ##SCHEMA_NAME##.blue_prism_config
(
    blue_prism_id bigserial NOT NULL,
    active_timestamp timestamp without time zone,
    created_timestamp timestamp without time zone,
    blue_prism_username character varying(255),
    blue_prism_password character varying(255),
    config_name character varying(255),
    host_address character varying(255),
    password character varying(255),
    username character varying(255),
    port_number integer,
    tenant_id character varying(255),
    created_by character varying(255),
    modified_by character varying(255),
    status integer,
    modified_timestamp timestamp without time zone,
    category_id integer,
    CONSTRAINT blue_prism_config_pkey PRIMARY KEY (blue_prism_id)
);

CREATE TABLE ##SCHEMA_NAME##.blue_prism_bot_details
(
    blue_prism_bot_id bigserial NOT NULL,
    active_timestamp timestamp without time zone,
    created_timestamp timestamp without time zone,
    bot_name character varying(255),
    host_name character varying(255),
    description character varying(255),
    created_by character varying(255),
    CONSTRAINT blue_prism_bot_details_pkey PRIMARY KEY (blue_prism_bot_id)
);

CREATE TABLE ##SCHEMA_NAME##.blue_prism_bot_sessionids
(
    blue_prism_bot_sessionid character varying(255) NOT NULL,
    created_timestamp timestamp without time zone,
    bot_name character varying(255),
    host_name character varying(255),
   CONSTRAINT blue_prism_bot_sessionids_pkey PRIMARY KEY (blue_prism_bot_sessionid)
);

CREATE TABLE ##SCHEMA_NAME##.rpa_blueprism_bot_logs
(
    blue_prism_bot_sessionid character varying(255) COLLATE pg_catalog."default" NOT NULL,
    bot_name character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    end_timestamp timestamp without time zone,
    error character varying(255) COLLATE pg_catalog."default",
    host_name character varying(255) COLLATE pg_catalog."default",
    start_timestamp timestamp without time zone,
    status character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT rpa_blueprism_bot_logs_pkey PRIMARY KEY (blue_prism_bot_sessionid)
)WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

CREATE TABLE ##SCHEMA_NAME##.rpa_config_bot_source_login_details
(
    source_acc_id bigint NOT NULL,
    account_name character varying(255) COLLATE pg_catalog."default",
    source_type character varying(255) COLLATE pg_catalog."default",
    tenant_name character varying(255) COLLATE pg_catalog."default",
    client_id character varying(255) COLLATE pg_catalog."default",
    user_key character varying(255) COLLATE pg_catalog."default",
    active boolean,
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    modified_by character varying(255) COLLATE pg_catalog."default",
    modified_timestamp timestamp without time zone,
    category_id integer,
    CONSTRAINT rpa_config_bot_source_login_details_pkey PRIMARY KEY (source_acc_id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

CREATE TABLE ##SCHEMA_NAME##.rpa_ui_path_logs
(
    rpa_ui_path_logs_id integer NOT NULL,
    active_timestamp timestamp without time zone,
    bot_key character varying(255) COLLATE pg_catalog."default",
    bot_name character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    creation_time character varying(255) COLLATE pg_catalog."default",
    end_time character varying(255) COLLATE pg_catalog."default",
    id character varying(255) COLLATE pg_catalog."default",
    message text COLLATE pg_catalog."default",
    modified_timestamp timestamp without time zone,
    run_id character varying(255) COLLATE pg_catalog."default",
    start_time character varying(255) COLLATE pg_catalog."default",
    status character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT rpa_ui_path_logs_pkey PRIMARY KEY (rpa_ui_path_logs_id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

CREATE SEQUENCE ##SCHEMA_NAME##.rpa_config_credentials_credential_id_seq
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;

ALTER SEQUENCE ##SCHEMA_NAME##.rpa_config_credentials_credential_id_seq
    OWNER TO postgres;
    

CREATE TABLE ##SCHEMA_NAME##.rpa_config_credentials
(
    credential_id integer NOT NULL,
    username character varying(255) COLLATE pg_catalog."default",
    active_timestamp timestamp without time zone,
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    modified_by character varying(255) COLLATE pg_catalog."default",
    modified_timestamp timestamp without time zone,
    password character varying(255) COLLATE pg_catalog."default",
    tenant_id character varying COLLATE pg_catalog."default",
    server_name character varying(255) COLLATE pg_catalog."default",
    inbound_address character varying(255) COLLATE pg_catalog."default",
    inbound_address_port character varying(255) COLLATE pg_catalog."default",
    outbound_address character varying(255) COLLATE pg_catalog."default",
    outbound_address_port character varying(255) COLLATE pg_catalog."default",
    category_id integer,
    office_tenant character varying COLLATE pg_catalog."default",
    client_id character varying COLLATE pg_catalog."default",
    client_secret character varying COLLATE pg_catalog."default",
    host character varying COLLATE pg_catalog."default",
    port character varying COLLATE pg_catalog."default",
    CONSTRAINT rpa_config_credentials_pkey PRIMARY KEY (credential_id)
);

	
CREATE TABLE ##SCHEMA_NAME##.pi_connector_configurations
(
    id  bigserial NOT NULL ,
    created_by bigint,
    created_time timestamp without time zone,
    pi_id character varying(255),
    pi_name character varying(255),
    tenant_id character varying(255),
    category_name character varying(255),
    configuration text,
    name character varying(255),
    status character varying(255),
    updated_by bigint,
    is_kafka_con_fail character varying(2),
    updated_time timestamp without time zone,
    CONSTRAINT pi_connector_configurations_pkey PRIMARY KEY (id)
);

CREATE TABLE ##SCHEMA_NAME##.pi_metrics_edge
(
dtype character varying(31) COLLATE pg_catalog."default",
id bigserial NOT NULL,
absolute_frequency integer NOT NULL,
case_frequency integer NOT NULL,
count bigint NOT NULL,
max_repetitions integer NOT NULL,
max_duration bigint NOT NULL,
mean_duration bigint NOT NULL,
median_duration bigint NOT NULL,
min_duration bigint NOT NULL,
pi_id character varying(255) COLLATE pg_catalog."default",
times oid,
total_duration bigint NOT NULL,
destination_node_name character varying(255) COLLATE pg_catalog."default",
source_node_name character varying(255) COLLATE pg_catalog."default",
trace_number integer,
activity_slider double precision,
path_slider double precision,
created_by bigint,
created_time timestamp without time zone,
updated_by bigint,
updated_time timestamp without time zone,
CONSTRAINT pi_metrics_edge_pkey PRIMARY KEY (id)
)
WITH (
OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.pi_metrics_edge
OWNER to postgres;


CREATE TABLE ##SCHEMA_NAME##.pi_metrics_node
(
dtype character varying(31) COLLATE pg_catalog."default",
id bigserial NOT NULL,
absolute_frequency integer NOT NULL,
case_frequency integer NOT NULL,
count bigint NOT NULL,
max_repetitions integer NOT NULL,
max_duration bigint NOT NULL,
mean_duration bigint NOT NULL,
median_duration bigint NOT NULL,
min_duration bigint NOT NULL,
pi_id character varying(255) COLLATE pg_catalog."default",
times oid,
total_duration bigint NOT NULL,
activity character varying(255) COLLATE pg_catalog."default",
end_frequency integer NOT NULL,
start_frequency integer NOT NULL,
activity_slider double precision,
path_slider double precision,
trace_number integer,
created_by bigint,
created_time timestamp without time zone,
updated_by bigint,
updated_time timestamp without time zone,
CONSTRAINT pi_metrics_node_pkey PRIMARY KEY (id)
)
WITH (
OIDS = FALSE
)
TABLESPACE pg_default;

 

ALTER TABLE ##SCHEMA_NAME##.pi_metrics_node
OWNER to postgres;


CREATE TABLE ##SCHEMA_NAME##.pi_process_graph
(
dtype character varying(31) COLLATE pg_catalog."default" NOT NULL,
id bigserial NOT NULL,
created_by character varying(255) COLLATE pg_catalog."default",
created_time timestamp without time zone,
model oid,
name character varying(255) COLLATE pg_catalog."default",
numberoftraces integer NOT NULL,
pi_id character varying(255) COLLATE pg_catalog."default",
status text COLLATE pg_catalog."default",
version integer NOT NULL,
activityslider double precision,
pathslider double precision,
updatedby bigint,
updatedtime timestamp without time zone,
CONSTRAINT pi_process_graph_pkey PRIMARY KEY (id)
)
WITH (
OIDS = FALSE
)
TABLESPACE pg_default;

 

ALTER TABLE ##SCHEMA_NAME##.pi_process_graph
OWNER to postgres;


CREATE TABLE ##SCHEMA_NAME##.pi_variants
(
    id bigserial NOT NULL,
    medianduration double precision NOT NULL,
    model oid,
    numofevents integer NOT NULL,
    percentage double precision NOT NULL,
    pi_id character varying(255) COLLATE pg_catalog."default",
    timesbytes oid,
    traceinstances integer NOT NULL,
    tracenumber integer NOT NULL,
    version integer NOT NULL,
    createdby bigint,
    createdtime timestamp without time zone,
    updatedby bigint,
    updatedtime timestamp without time zone,
    meanduration double precision NOT NULL,
    totalduration double precision NOT NULL,
    CONSTRAINT pi_variants_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

 

ALTER TABLE ##SCHEMA_NAME##.pi_variants
    OWNER to postgres;

CREATE TABLE ##SCHEMA_NAME##.category
(
    category_id bigserial NOT NULL,
    category_name character varying(255),
	created_at timestamp without time zone,
	created_by varchar(255),
	modified_by varchar(255),
	active varchar(255),
	modified_at timestamp without time zone,
	owner character varying(255),
    CONSTRAINT category_pkey PRIMARY KEY (category_id),
    CONSTRAINT uk_lroeo5fvfdeg4hpicn4lw7x9b UNIQUE (category_name)
);

INSERT INTO ##SCHEMA_NAME##.category(category_name, active, created_by, created_at)
VALUES ('Engineering','true','Admin', '2020-12-28 06:58:00.746'),
    ('HR','true', 'Admin', '2020-12-28 06:58:00.746'),
    ('Finance','true', 'Admin', '2020-12-28 06:58:00.746'),
    ('Infra','true', 'Admin', '2020-12-28 06:58:00.746'),
 	('Admin','true','Admin','2020-12-28 06:58:00.746');

CREATE TABLE ##SCHEMA_NAME##.testin
(
    id bigserial NOT NULL,
    operation character varying(255),
    caseid character varying(255),
    created_by bigint,
    created_time timestamp without time zone,
    end_time timestamp without time zone,
    piid character varying(255),
    pi_name character varying(255),
    agent character varying(255),
    start_time timestamp without time zone,
    updated_by bigint,
    updated_time timestamp without time zone,
    CONSTRAINT testin_pkey PRIMARY KEY (id)
);

CREATE TABLE ##SCHEMA_NAME##.pi_bpmn_process
(
id bigserial NOT NULL,
created_by bigint,
created_time timestamp without time zone,
pi_id character varying(255) COLLATE pg_catalog."default",
pi_name character varying(255) COLLATE pg_catalog."default",
tenant_id character varying(255) COLLATE pg_catalog."default",
data text COLLATE pg_catalog."default",
updated_by bigint,
updated_time timestamp without time zone,
CONSTRAINT pi_bpmn_process_pkey PRIMARY KEY (id)
)
WITH (
OIDS = FALSE
)
TABLESPACE pg_default;
ALTER TABLE ##SCHEMA_NAME##.pi_bpmn_process
OWNER to postgres;


CREATE TABLE ##SCHEMA_NAME##.bpmn_process_info
(
    id bigserial NOT NULL ,
    approver_email character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    modified_timestamp timestamp without time zone,
    user_email character varying(255) COLLATE pg_catalog."default",
    version integer,
    approver_name character varying(255) COLLATE pg_catalog."default",
    bpmn_conf_process_meta text COLLATE pg_catalog."default",
    bpmn_model_id character varying(255) COLLATE pg_catalog."default",
    bpmn_process_is_approved integer,
    bpmn_process_name character varying(255) COLLATE pg_catalog."default",
    bpmn_process_status character varying(255) COLLATE pg_catalog."default",
    bpmn_temp_id bigint,
    bpmn_notation_xml text COLLATE pg_catalog."default",
    category character varying(255) COLLATE pg_catalog."default",
    has_conformance boolean,
    notation_frompi boolean,
    process_intelligence_id bigint,
    program_id integer,
    project_id integer,
    task_id integer,
    process_owner character varying(255),
    review_comments character varying(255) COLLATE pg_catalog."default",
    tenant_id character varying(255) COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    active boolean,
    bpmn_temp_modified_by_mailid character varying(255) ,
    bpmn_temp_modified_by character varying(255) ,
    processowner_name character varying(40),
    CONSTRAINT bpmn_process_info_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.bpmn_process_info
    OWNER to postgres;
    
    ALTER TABLE ##SCHEMA_NAME##.bpmn_process_info ADD ntype VARCHAR (255) ;


CREATE TABLE ##SCHEMA_NAME##.bpmn_approval_workflow
(
    bpmn_approval_id bigserial NOT NULL ,
    approval_status character varying(255) COLLATE pg_catalog."default",
    approved_by character varying(255) COLLATE pg_catalog."default",
    is_editable integer,
    modified_timestamp timestamp without time zone,
    rejected_by character varying(255) COLLATE pg_catalog."default",
    remarks character varying(255) COLLATE pg_catalog."default",
    role character varying(255) COLLATE pg_catalog."default",
    bpmn_process_info_id bigint,
    approver_email character varying(255),
    active boolean,
    CONSTRAINT bpmn_approval_workflow_pkey PRIMARY KEY (bpmn_approval_id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.bpmn_approval_workflow
    OWNER to postgres;


CREATE TABLE ##SCHEMA_NAME##.bpmn_process_temp_info
(
    bpmn_temp_model_id bigserial NOT NULL ,
    approver_email character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    modified_timestamp timestamp without time zone,
    user_email character varying(255) COLLATE pg_catalog."default",
    version integer,
    bpmn_model_id character varying(255) COLLATE pg_catalog."default",
    bpmn_temp_status character varying(255) COLLATE pg_catalog."default",
    bpmn_process_meta bytea,
    process_intelligence_id bigint,
    project_id integer,
    program_id integer,
    task_id integer,
    process_owner character varying(255),
    bpmn_temp_modified_by_mailid character varying(255) ,
    bpmn_temp_modified_by character varying(255) ,
    processowner_name character varying(40),
    CONSTRAINT bpmn_process_temp_info_pkey PRIMARY KEY (bpmn_temp_model_id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.bpmn_process_temp_info
    OWNER to postgres;
    
 ALTER TABLE ##SCHEMA_NAME##.bpmn_process_temp_info ADD ntype VARCHAR (255) ;

CREATE TABLE ##SCHEMA_NAME##.pi_trace
(
    case_primary_id bigserial NOT NULL,
    case_duration bigint NOT NULL,
    case_id character varying(255) COLLATE pg_catalog."default",
    case_utilization double precision NOT NULL,
    complete_time timestamp without time zone,
    mean_activity_duration double precision NOT NULL,
    mean_waiting_time double precision NOT NULL,
    median_activity_duration bigint NOT NULL,
    median_waiting_time bigint NOT NULL,
    number_of_events integer NOT NULL,
    pi_id character varying(255) COLLATE pg_catalog."default",
    start_time timestamp without time zone,
    trace_number integer NOT NULL,
    trace_sequence text COLLATE pg_catalog."default",
    CONSTRAINT pi_trace_pkey PRIMARY KEY (case_primary_id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

 

ALTER TABLE ##SCHEMA_NAME##.pi_trace
    OWNER to postgres;
    
    
CREATE TABLE ##SCHEMA_NAME##.pi_edge
(
    id bigserial NOT NULL,
    attenuation double precision NOT NULL,
    end_activity character varying(255) COLLATE pg_catalog."default",
    end_resource character varying(255) COLLATE pg_catalog."default",
    end_time timestamp without time zone,
    pi_id character varying(255) COLLATE pg_catalog."default",
    start_activity character varying(255) COLLATE pg_catalog."default",
    start_resource character varying(255) COLLATE pg_catalog."default",
    start_time timestamp without time zone,
    time_elapsed bigint NOT NULL,
    case_primary_id bigint,
    CONSTRAINT pi_edge_pkey PRIMARY KEY (id),
    CONSTRAINT fk4da2bbl9hr3m8etn1xyfdvmbm FOREIGN KEY (case_primary_id)
        REFERENCES ##SCHEMA_NAME##.pi_trace (case_primary_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

 

ALTER TABLE ##SCHEMA_NAME##.pi_edge
    OWNER to postgres;

 


CREATE TABLE ##SCHEMA_NAME##.pi_activity
(
    id bigserial NOT NULL,
    end_time timestamp without time zone,
    name character varying(255) COLLATE pg_catalog."default",
    pi_name character varying(255) COLLATE pg_catalog."default",
    pi_id character varying(255) COLLATE pg_catalog."default",
    resource character varying(255) COLLATE pg_catalog."default",
    start_time timestamp without time zone,
    time_elapsed bigint NOT NULL,
    case_primary_id bigint,
    CONSTRAINT pi_activity_pkey PRIMARY KEY (id),
    CONSTRAINT fk9i34fbpkiup1vifitn30cpok3 FOREIGN KEY (case_primary_id)
        REFERENCES ##SCHEMA_NAME##.pi_trace (case_primary_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

 

ALTER TABLE ##SCHEMA_NAME##.pi_activity
    OWNER to postgres;
	
	
CREATE SEQUENCE ##SCHEMA_NAME##.hibernate_sequence
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;

 

ALTER SEQUENCE ##SCHEMA_NAME##.hibernate_sequence
    OWNER TO postgres;
	
	
	
CREATE SEQUENCE ##SCHEMA_NAME##.program_id
    INCREMENT 1
    START 2
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;

ALTER SEQUENCE ##SCHEMA_NAME##.program_id
    OWNER TO postgres;
	
CREATE TABLE ##SCHEMA_NAME##.programs
(
    id bigint NOT NULL,
    program_name character varying COLLATE pg_catalog."default",
    initiatives character varying COLLATE pg_catalog."default",
    purpose character varying COLLATE pg_catalog."default",
    priority character varying COLLATE pg_catalog."default",
    measurable_metrics character varying COLLATE pg_catalog."default",
    description character varying COLLATE pg_catalog."default",
    access character varying COLLATE pg_catalog."default",
    "lastUpdatedDate" character varying COLLATE pg_catalog."default",
    process character varying COLLATE pg_catalog."default",
    owner character varying COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    last_modified_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    last_modified_timestamp timestamp without time zone,
    status character varying(255) COLLATE pg_catalog."default",
    program_value_chain character varying(255) COLLATE pg_catalog."default",
    program_health character varying(255) COLLATE pg_catalog."default",
    efforts_spent character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT programs_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.programs
    OWNER to postgres;
	
	
CREATE SEQUENCE ##SCHEMA_NAME##.project_id
    INCREMENT 1
    START 2
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;

ALTER SEQUENCE ##SCHEMA_NAME##.project_id
    OWNER TO postgres;
	

CREATE TABLE ##SCHEMA_NAME##.projects
(
    id bigint NOT NULL,
    project_name character varying COLLATE pg_catalog."default",
    initiatives character varying COLLATE pg_catalog."default",
    resources text COLLATE pg_catalog."default",
    owner character varying COLLATE pg_catalog."default",
    start_date timestamp without time zone,
    end_date timestamp without time zone,
    priority character varying COLLATE pg_catalog."default",
    measurable_metrics character varying COLLATE pg_catalog."default",
    map_value_chain character varying COLLATE pg_catalog."default",
    process character varying COLLATE pg_catalog."default",
    description character varying COLLATE pg_catalog."default",
    access character varying COLLATE pg_catalog."default",
    program_id bigint,
    status character varying(255) COLLATE pg_catalog."default",
    last_modified_timestamp timestamp without time zone,
    created_timestamp timestamp without time zone,
    created_by character varying(255) COLLATE pg_catalog."default",
    last_modified_by character varying(255) COLLATE pg_catalog."default",
    project_percentage integer,
    project_health character varying(255) COLLATE pg_catalog."default",
    project_purpose character varying COLLATE pg_catalog."default",
    efforts_spent character varying(255) COLLATE pg_catalog."default",
    process_owner character varying(255) COLLATE pg_catalog."default",
    correlation_id character varying(255) COLLATE pg_catalog."default",
    last_modified_by_email character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT projects_pkey PRIMARY KEY (id),
    CONSTRAINT program_project_fk FOREIGN KEY (program_id)
        REFERENCES ##SCHEMA_NAME##.programs (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
        NOT VALID
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.projects
    OWNER to postgres;
-- Index: fki_program_project_fk

-- DROP INDEX ##SCHEMA_NAME##.fki_program_project_fk;

CREATE INDEX fki_program_project_fk
    ON ##SCHEMA_NAME##.projects USING btree
    (program_id ASC NULLS LAST)
    TABLESPACE pg_default;

	
	
	
	
CREATE TABLE ##SCHEMA_NAME##.project_resources
(
    id bigint NOT NULL,
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    project_id bigint,
    resource character varying(255) COLLATE pg_catalog."default",
    task_id bigint,
    last_modified_by character varying(255) COLLATE pg_catalog."default",
    access character varying(255) COLLATE pg_catalog."default",
    last_modified_timestamp timestamp without time zone,
    CONSTRAINT project_resources_pkey PRIMARY KEY (id),
    CONSTRAINT fk1ah885txq30jh1uy20akeytps FOREIGN KEY (project_id)
        REFERENCES ##SCHEMA_NAME##.projects (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.project_resources
    OWNER to postgres;
	
	
CREATE SEQUENCE ##SCHEMA_NAME##.tasks_sequence
    INCREMENT 50
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;

ALTER SEQUENCE ##SCHEMA_NAME##.tasks_sequence
    OWNER TO postgres;
	
CREATE TABLE ##SCHEMA_NAME##.tasks
(
    id bigint NOT NULL,
    approvers character varying(255) COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    description character varying COLLATE pg_catalog."default",
    end_date timestamp without time zone,
    last_modified_by character varying(255) COLLATE pg_catalog."default",
    last_modified_timestamp timestamp without time zone,
    priority character varying(255) COLLATE pg_catalog."default",
    project_id bigint,
    resources character varying(255) COLLATE pg_catalog."default",
    start_date timestamp without time zone,
    status character varying(255) COLLATE pg_catalog."default",
    task_category character varying(255) COLLATE pg_catalog."default",
    task_name character varying(255) COLLATE pg_catalog."default",
    time_estimate integer,
    percentage integer,
    correlation_id character varying(255) COLLATE pg_catalog."default",
    summary character varying(255) COLLATE pg_catalog."default",
    process character varying(40),
    CONSTRAINT tasks_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.tasks
    OWNER to postgres;
	
	
CREATE TABLE ##SCHEMA_NAME##.task_categories
(
    id bigint NOT NULL,
    category character varying(255) COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    last_modified_by character varying(255) COLLATE pg_catalog."default",
    last_modified_timestamp timestamp without time zone,
     email_id character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT task_categories_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.task_categories
    OWNER to postgres;
	
	
INSERT INTO ##SCHEMA_NAME##.task_categories(
	id, category, created_by, created_timestamp, last_modified_by, last_modified_timestamp,email_id)
	VALUES (1, 'Analysis', 'Admin', '2021-07-21 11:37:55.766', 'Admin', '2021-07-21 11:37:55.766', null),
	       (2, 'RPA Implementation', 'Admin', '2021-07-21 11:37:55.766', 'Admin', '2021-07-21 11:37:55.766', null),
		   (3, 'BPMN Design', 'Admin', '2021-07-21 11:37:55.766', 'Admin', '2021-07-21 11:37:55.766', null),
		   (4, 'Task Mining', 'Admin', '2021-07-21 11:37:55.766', 'Admin', '2021-07-21 11:37:55.766', null),
		   (5, 'RPA Design', 'Admin', '2021-07-21 11:37:55.766', 'Admin', '2021-07-21 11:37:55.766', null),
                   (6, 'As-Is Process', 'Admin', '2021-07-21 11:37:55.766', 'Admin', '2021-07-21 11:37:55.766', null),
                   (7, 'To-Be Process', 'Admin', '2021-07-21 11:37:55.766', 'Admin', '2021-07-21 11:37:55.766', null);

		 

	
CREATE TABLE ##SCHEMA_NAME##.task_comments
(
    id bigint NOT NULL,
    comments text COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    last_modified_by character varying(255) COLLATE pg_catalog."default",
    last_modified_timestamp timestamp without time zone,
    task_id bigint,
    created_user_mail character varying(255) COLLATE pg_catalog."default",
    last_modified_user_mail character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT task_comments_pkey PRIMARY KEY (id),
    CONSTRAINT fk9517viwn2geh1gpivj6l9y64u FOREIGN KEY (task_id)
        REFERENCES ##SCHEMA_NAME##.tasks (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.task_comments
    OWNER to postgres;
	
	
CREATE TABLE ##SCHEMA_NAME##.task_history
(
    id bigint NOT NULL,
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    last_modified_by character varying(255) COLLATE pg_catalog."default",
    last_modified_timestamp timestamp without time zone,
    message text COLLATE pg_catalog."default",
    task_id bigint,
    created_user_mail character varying(255) COLLATE pg_catalog."default",
    last_modified_user_mail character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT task_history_pkey PRIMARY KEY (id),
    CONSTRAINT fkjqraeud129avhcva579fhioj3 FOREIGN KEY (task_id)
        REFERENCES ##SCHEMA_NAME##.tasks (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.task_history
    OWNER to postgres;
	
	
CREATE TABLE ##SCHEMA_NAME##.file_categories
(
    id bigint NOT NULL,
    category character varying(255) COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    last_modified_by character varying(255) COLLATE pg_catalog."default",
    last_modified_timestamp timestamp without time zone,
    CONSTRAINT file_categories_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.file_categories
    OWNER to postgres;
	
	
INSERT INTO ##SCHEMA_NAME##.file_categories(
	id, category, created_by, created_timestamp, last_modified_by, last_modified_timestamp)
	VALUES (1, 'Analysis', 'Admin', '2021-07-26 05:36:03.515', 'Admin', '2021-07-26 05:36:03.515'),
	       (2, 'Design', 'Admin', '2021-07-26 05:36:03.515', 'Admin', '2021-07-26 05:36:03.515');
		   
		   


CREATE TABLE ##SCHEMA_NAME##.files_metadata
(
    id bigint NOT NULL,
    category character varying COLLATE pg_catalog."default",
    file_name character varying COLLATE pg_catalog."default",
    file_size bigint,
    uploaded_date timestamp without time zone,
    uploaded_by character varying COLLATE pg_catalog."default",
    comments character varying COLLATE pg_catalog."default",
    project_id bigint,
    request_from character varying COLLATE pg_catalog."default",
    request_to character varying COLLATE pg_catalog."default",
    status character varying COLLATE pg_catalog."default",
    task_id bigint,
    CONSTRAINT files_metadata_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.files_metadata
    OWNER to postgres;	
	


ALTER TABLE ##SCHEMA_NAME##.pi_metrics_node
    ADD COLUMN normalizedunary_significance double precision;
ALTER TABLE ##SCHEMA_NAME##.pi_metrics_node
    ADD COLUMN unaryfrequency_significance double precision;
ALTER TABLE ##SCHEMA_NAME##.pi_metrics_node
    ADD COLUMN routing_significance double precision;
ALTER TABLE ##SCHEMA_NAME##.pi_metrics_edge
    ADD COLUMN proximity double precision;
ALTER TABLE ##SCHEMA_NAME##.pi_metrics_edge
    ADD COLUMN end_point double precision;
ALTER TABLE ##SCHEMA_NAME##.pi_metrics_edge
    ADD COLUMN originator double precision;
ALTER TABLE ##SCHEMA_NAME##.pi_metrics_edge
    ADD COLUMN distance_significance double precision;
ALTER TABLE ##SCHEMA_NAME##.pi_metrics_edge
    ADD COLUMN binary_frequency_significance double precision;
ALTER TABLE ##SCHEMA_NAME##.pi_metrics_edge
    ADD COLUMN normalized_binary_correlation double precision;
ALTER TABLE ##SCHEMA_NAME##.pi_metrics_edge
    ADD COLUMN normalized_binary_significance double precision;

 

ALTER TABLE ##SCHEMA_NAME##.pi_edge
    ADD COLUMN  absolute_frequency bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_edge
    ADD COLUMN  case_frequency bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_edge
    ADD COLUMN  count bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_edge
    ADD COLUMN  max_repetitions bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_edge
    ADD COLUMN  max_duration bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_edge
    ADD COLUMN  mean_duration bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_edge
    ADD COLUMN  median_duration bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_edge
    ADD COLUMN  min_duration bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_edge
    ADD COLUMN  total_duration bigint;
    
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  absolute_frequency bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  case_frequency bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  count bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  max_repetitions bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  max_duration bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  mean_duration bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  median_duration bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  min_duration bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  total_duration bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  start_frequency bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  end_frequency bigint;
ALTER TABLE ##SCHEMA_NAME##.pi_activity
    ADD COLUMN  sequence bigint;

CREATE TABLE ##SCHEMA_NAME##.vcm_approval_workflow
(
    vcm_approval_id integer NOT NULL,
    approval_status character varying(255) COLLATE pg_catalog."default",
    approved_by character varying(255) COLLATE pg_catalog."default",
    is_editable integer,
    modified_timestamp timestamp without time zone,
    rejected_by character varying(255) COLLATE pg_catalog."default",
    remarks character varying(255) COLLATE pg_catalog."default",
    role character varying(255) COLLATE pg_catalog."default",
    vcm_process_info_id bigint,
    CONSTRAINT vcm_approval_workflow_pkey PRIMARY KEY (vcm_approval_id)
);

CREATE TABLE ##SCHEMA_NAME##.vcm_master
(
    master_id bigserial NOT NULL,
    vcm_xml_data text COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default" NOT NULL,
    created_timestamp timestamp without time zone DEFAULT now(),
    modified_by character varying(255) COLLATE pg_catalog."default",
    modified_timestamp timestamp without time zone,
    description character varying COLLATE pg_catalog."default",
    CONSTRAINT vcm_master_pkey PRIMARY KEY (master_id),
    CONSTRAINT vcm_master_master_id_key UNIQUE (master_id)
);

CREATE TABLE ##SCHEMA_NAME##.vcm_process_grp_master
(
    process_master_id bigserial NOT NULL,
    process_name character varying(255) COLLATE pg_catalog."default" NOT NULL,
    created_by character varying(255) COLLATE pg_catalog."default" NOT NULL,
    created_timestamp timestamp without time zone DEFAULT now(),
    is_active boolean DEFAULT true,
    master_id integer,
    pg_xml_data text COLLATE pg_catalog."default",
    master_process_type character varying COLLATE pg_catalog."default",
    process_owner character varying COLLATE pg_catalog."default",
    description character varying COLLATE pg_catalog."default",
    CONSTRAINT vcm_process_grp_master_process_master_id_key UNIQUE (process_master_id)
);


CREATE TABLE ##SCHEMA_NAME##.vcm_notation_type
(
    process_type_id integer NOT NULL,
    process_type character varying(255) COLLATE pg_catalog."default" NOT NULL,
    is_active boolean DEFAULT true,
    created_timestamp timestamp without time zone DEFAULT now(),
    CONSTRAINT vcm_process_type_process_type_id_key UNIQUE (process_type_id)
);
CREATE TABLE ##SCHEMA_NAME##.vcm_process_grp
(
    id bigserial NOT NULL,
    project_id integer,
    process_grp_id bigint,
    task_id integer,
    approver_email character varying(255) COLLATE pg_catalog."default",
    user_email character varying(255) COLLATE pg_catalog."default",
    version integer,
    tenant_id character varying(255) COLLATE pg_catalog."default",
    approver_name character varying(255) COLLATE pg_catalog."default",
    vcm_process_grp_conf_meta text COLLATE pg_catalog."default",
    vcm_process_grp_model_id character varying(255) COLLATE pg_catalog."default",
    vcm_process_grp_is_approved integer,
    vcm_process_grp_name character varying(255) COLLATE pg_catalog."default",
    vcm_process_grp_status character varying(255) COLLATE pg_catalog."default",
    vcm_process_grp_temp_id bigint,
    vcm_process_grp_notation_xml text COLLATE pg_catalog."default",
    category character varying(255) COLLATE pg_catalog."default",
    has_conformance boolean,
    review_comments character varying(255) COLLATE pg_catalog."default",
    ntype character varying(255) COLLATE pg_catalog."default",
    l1_path text COLLATE pg_catalog."default",
    l3_path text COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    modified_by character varying(255) COLLATE pg_catalog."default",
    modified_timestamp timestamp without time zone,
    program_id integer,
    CONSTRAINT vcm_process_grp_id_key UNIQUE (id),
    CONSTRAINT project_id3fkey FOREIGN KEY (project_id)
        REFERENCES ##SCHEMA_NAME##.projects (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT task_id3fkey FOREIGN KEY (task_id)
        REFERENCES ##SCHEMA_NAME##.tasks (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);

CREATE TABLE ##SCHEMA_NAME##.vcm_process_grp_approval_workflow
(
    vcm_process_grp_approval_id integer NOT NULL,
    approval_status character varying(255) COLLATE pg_catalog."default",
    approved_by character varying(255) COLLATE pg_catalog."default",
    is_editable integer,
    modified_timestamp timestamp without time zone,
    rejected_by character varying(255) COLLATE pg_catalog."default",
    remarks character varying(255) COLLATE pg_catalog."default",
    role character varying(255) COLLATE pg_catalog."default",
    vcm_process_grp_info_id bigint,
    CONSTRAINT vcm_process_group_approval_workflow_pkey PRIMARY KEY (vcm_process_grp_approval_id)
);

CREATE TABLE ##SCHEMA_NAME##.vcm_process_grp_info
(
    process_info_id bigserial NOT NULL,
    process_master_id integer NOT NULL,
    process_info_name character varying(255) COLLATE pg_catalog."default" NOT NULL,
    description character varying(255) COLLATE pg_catalog."default",
    next_level_pg_xml_data text COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default" NOT NULL,
    created_timestamp timestamp without time zone DEFAULT now(),
    modified_by character varying(255) COLLATE pg_catalog."default",
    modified_timestamp timestamp without time zone,
    is_active boolean DEFAULT true,
    CONSTRAINT vcm_process_grp_info_process_info_id_key UNIQUE (process_info_id),
    CONSTRAINT process_master_idfkey FOREIGN KEY (process_master_id)
        REFERENCES ##SCHEMA_NAME##.vcm_process_grp_master (process_master_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);


CREATE TABLE ##SCHEMA_NAME##.vcm_process_grp_sub_process
(
    sub_process_id bigserial NOT NULL,
    process_info_id integer NOT NULL,
    notation_type_id integer NOT NULL,
    notation_type character varying(255) COLLATE pg_catalog."default" NOT NULL,
    sp_xml_data text COLLATE pg_catalog."default",
    parent_key integer,
    has_child boolean DEFAULT false,
    CONSTRAINT vcm_process_grp_sub_process_sub_process_id_key UNIQUE (sub_process_id),
    CONSTRAINT process_type_id2fkey FOREIGN KEY (notation_type_id)
        REFERENCES ##SCHEMA_NAME##.vcm_notation_type (process_type_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT sub_process_idfkey FOREIGN KEY (parent_key)
        REFERENCES ##SCHEMA_NAME##.vcm_process_grp_sub_process (sub_process_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);

CREATE TABLE ##SCHEMA_NAME##.vcm_process_grp_temp
(
    vcm_process_grp_temp_model_id bigserial NOT NULL,
    project_id integer,
    process_grp_id bigint,
    task_id integer,
    vcm_process_grp_model_id character varying(255) COLLATE pg_catalog."default",
    vcm_process_grp_temp_modified_by character varying(255) COLLATE pg_catalog."default",
    vcm_process_grp_temp_status character varying(255) COLLATE pg_catalog."default",
    vcm_process_grp_meta bytea,
    approver_email character varying(255) COLLATE pg_catalog."default",
    user_email character varying(255) COLLATE pg_catalog."default",
    version integer,
    ntype character varying(255) COLLATE pg_catalog."default",
    l1_path text COLLATE pg_catalog."default",
    l3_path text COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    modified_by character varying(255) COLLATE pg_catalog."default",
    modified_timestamp timestamp without time zone,
    program_id integer,
    CONSTRAINT vcm_process_grp_temp_vcm_process_grp_temp_model_id_key UNIQUE (vcm_process_grp_temp_model_id),
    CONSTRAINT project_id5fkey FOREIGN KEY (project_id)
        REFERENCES ##SCHEMA_NAME##.projects (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT task_id4fkey FOREIGN KEY (task_id)
        REFERENCES ##SCHEMA_NAME##.tasks (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);

CREATE TABLE ##SCHEMA_NAME##.vcm_process_info
(
    id bigserial NOT NULL,
    project_id integer,
    process_master_id bigint,
    process_intelligence_id bigint,
    approver_email character varying(255) COLLATE pg_catalog."default",
    user_email character varying(255) COLLATE pg_catalog."default",
    version integer,
    tenant_id character varying(255) COLLATE pg_catalog."default",
    approver_name character varying(255) COLLATE pg_catalog."default",
    vcm_conf_process_meta text COLLATE pg_catalog."default",
    vcm_model_id character varying(255) COLLATE pg_catalog."default",
    vcm_process_is_approved integer,
    vcm_process_name character varying(255) COLLATE pg_catalog."default",
    vcm_process_status character varying(255) COLLATE pg_catalog."default",
    vcm_temp_id bigint,
    vcm_notation_xml text COLLATE pg_catalog."default",
    category character varying(255) COLLATE pg_catalog."default",
    has_conformance boolean,
    notation_frompi boolean,
    review_comments character varying(255) COLLATE pg_catalog."default",
    ntype character varying(255) COLLATE pg_catalog."default",
    l2_path character varying(255) COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    modified_by character varying(255) COLLATE pg_catalog."default",
    modified_timestamp timestamp without time zone,
    program_id integer,
    task_id integer,
    CONSTRAINT vcm_process_info_id_key UNIQUE (id)
);

CREATE TABLE ##SCHEMA_NAME##.vcm_process_temp_info
(
    vcm_temp_model_id bigserial NOT NULL,
    project_id integer,
    process_master_id bigint,
    task_id integer,
    approver_email character varying(255) COLLATE pg_catalog."default",
    user_email character varying(255) COLLATE pg_catalog."default",
    version integer,
    vcm_model_id character varying(255) COLLATE pg_catalog."default",
    vcm_temp_modified_by character varying(255) COLLATE pg_catalog."default",
    vcm_temp_status character varying(255) COLLATE pg_catalog."default",
    vcm_process_meta bytea,
    ntype character varying(255) COLLATE pg_catalog."default",
    l2_path text COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    modified_by character varying(255) COLLATE pg_catalog."default",
    modified_timestamp timestamp without time zone,
    program_id integer,
    CONSTRAINT vcm_process_temp_info_vcm_temp_model_id_key UNIQUE (vcm_temp_model_id),
    CONSTRAINT process_grp_idtempfkey FOREIGN KEY (process_master_id)
        REFERENCES ##SCHEMA_NAME##.vcm_process_grp_master (process_master_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT project_id1fkey FOREIGN KEY (project_id)
        REFERENCES ##SCHEMA_NAME##.projects (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT task_id2fkey FOREIGN KEY (task_id)
        REFERENCES ##SCHEMA_NAME##.tasks (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);


CREATE SEQUENCE ##SCHEMA_NAME##.user_category_id_seq
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;

ALTER SEQUENCE ##SCHEMA_NAME##.user_category_id_seq
    OWNER TO postgres;

CREATE TABLE ##SCHEMA_NAME##.user_category
(
    category_id integer NOT NULL,
    user_id character varying(255) COLLATE pg_catalog."default" NOT NULL,
    id integer NOT NULL DEFAULT nextval('##SCHEMA_NAME##.user_category_id_seq'::regclass),
    CONSTRAINT user_category_pkey PRIMARY KEY (id)
);

ALTER TABLE ##SCHEMA_NAME##.user_category
    OWNER to postgres;

CREATE TABLE ##SCHEMA_NAME##.rpa_meta_bot_task_categories
(
    task_category_id integer NOT NULL,
    task_category_name character varying(255) COLLATE pg_catalog."default"
);


CREATE TABLE ##SCHEMA_NAME##.rpa_meta_bot_task_sub_categories
(
    task_sub_category_id integer NOT NULL,
    task_sub_category_name character varying(255) COLLATE pg_catalog."default",
    task_category_id integer,
    task_icon bytea,
    connector_uid character varying(255) COLLATE pg_catalog."default"
);


CREATE TABLE ##SCHEMA_NAME##.rpa_meta_task_master
(
    task_id integer NOT NULL,
    task_category integer,
    task_icon_id bytea,
    task_name character varying(255) COLLATE pg_catalog."default",
    task_sub_category_id integer,
    task_visibility boolean,
    task_category_id integer NOT NULL,
    action_uid character varying(255) COLLATE pg_catalog."default",
    task_configuration character varying(25000) COLLATE pg_catalog."default",
    is_connectionmanagertask boolean DEFAULT false
);

ALTER TABLE ##SCHEMA_NAME##.rpa_meta_task_master
ADD is_custom boolean DEFAULT true;

CREATE SEQUENCE ##SCHEMA_NAME##.rpa_config_bot_audit_logs_audit_logs_seq
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;


ALTER SEQUENCE ##SCHEMA_NAME##.rpa_config_bot_audit_logs_audit_logs_seq
    OWNER TO postgres;

CREATE TABLE ##SCHEMA_NAME##.rpa_config_bot_audit_logs
(
    bot_id integer,
    bot_name character varying(255) COLLATE pg_catalog."default",
    change_activity character varying(255) COLLATE pg_catalog."default",
    change_by character varying(255) COLLATE pg_catalog."default",
    new_value character varying(255) COLLATE pg_catalog."default",
    previous_value character varying(255) COLLATE pg_catalog."default",
    task_name character varying(255) COLLATE pg_catalog."default",
    version character varying(255) COLLATE pg_catalog."default",
    version_new character varying(255) COLLATE pg_catalog."default",
    comments character varying(255) COLLATE pg_catalog."default",
    change_date timestamp without time zone,
    audit_log integer NOT NULL DEFAULT nextval('##SCHEMA_NAME##.rpa_config_bot_audit_logs_audit_logs_seq'::regclass),
    CONSTRAINT rpa_config_bot_audit_logs_pkey PRIMARY KEY (audit_log)
);

CREATE SEQUENCE ##SCHEMA_NAME##.rpa_config_bot_source_login_details_source_acc_id_seq
    INCREMENT 1
    START 13
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;

ALTER SEQUENCE ##SCHEMA_NAME##.rpa_config_bot_source_login_details_source_acc_id_seq
    OWNER TO postgres;

CREATE SEQUENCE IF NOT EXISTS ##SCHEMA_NAME##.rpa_loop_logs_log_id_seq
INCREMENT 1
START 1
MINVALUE 1
MAXVALUE 9223372036854775807
CACHE 1;



ALTER SEQUENCE ##SCHEMA_NAME##.rpa_loop_logs_log_id_seq
OWNER TO postgres;

CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.rpa_loop_logs
(
loop_log_id integer NOT NULL DEFAULT nextval('##SCHEMA_NAME##.rpa_loop_logs_log_id_seq'::regclass),
CONSTRAINT rpa_loop_logs_pkey PRIMARY KEY (loop_log_id),
bot_id integer,
run_id integer,
task_id integer,
iteration_id integer,
start_timestamp timestamp without time zone,
end_timestamp timestamp without time zone,
status integer,
error_message character varying(2000) COLLATE pg_catalog."default",
error_timestamp timestamp without time zone,
env_id integer,
version integer,
task_name character varying(255) COLLATE pg_catalog."default",
task_meta_id integer
);

ALTER TABLE ##SCHEMA_NAME##.rpa_loop_logs
ADD COLUMN version_new character varying;

create index pi_connector_configurations_pi_id_index
   on ##SCHEMA_NAME##.pi_connector_configurations (pi_id);
create index pi_trace_pi_id_index
   on ##SCHEMA_NAME##.pi_trace (pi_id);
create index pi_variants_pi_id_index
   on ##SCHEMA_NAME##.pi_variants (pi_id);
create index pi_bpmn_process_pi_id_index
   on ##SCHEMA_NAME##.pi_bpmn_process (pi_id);
create index bpmn_process_info_bpmn_model_id_index
   on ##SCHEMA_NAME##.bpmn_process_info (bpmn_model_id desc);
create index bpmn_approval_workflow_approver_email_index
   on ##SCHEMA_NAME##.bpmn_approval_workflow (approver_email);
create index bpmn_process_info_tenant_id
   on ##SCHEMA_NAME##.bpmn_process_info (tenant_id desc);
create index pi_connector_configurations_tenant_id
   on ##SCHEMA_NAME##.pi_connector_configurations (tenant_id desc);





CREATE TABLE ##SCHEMA_NAME##.rpa_design
(
    id bigint NOT NULL,
    project_id bigint,
    program_id bigint,
    task_id bigint,
    step_no integer,
    steps character varying COLLATE pg_catalog."default",
    description character varying COLLATE pg_catalog."default",
    configuration character varying COLLATE pg_catalog."default",
    created_by character varying(40) COLLATE pg_catalog."default",
    created_userid character varying(40) COLLATE pg_catalog."default",
    created_at timestamp without time zone,
    modified_at timestamp without time zone,
    CONSTRAINT rpa_design_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.rpa_design
    OWNER to postgres;


CREATE INDEX rpa_design_id_index
    ON ##SCHEMA_NAME##.rpa_design USING btree
    (id ASC NULLS LAST)
    TABLESPACE pg_default;


CREATE INDEX rpa_design_task_id_index
    ON ##SCHEMA_NAME##.rpa_design USING btree
    (task_id ASC NULLS LAST)
    TABLESPACE pg_default;




CREATE TABLE ##SCHEMA_NAME##.process_questionnaire
(
    question_id bigint NOT NULL,
    project_id bigint,
    question character varying COLLATE pg_catalog."default",
    created_by character varying(40) COLLATE pg_catalog."default",
    created_userid character varying(50) COLLATE pg_catalog."default",
    answer character varying COLLATE pg_catalog."default",
    answered_by character varying(40) COLLATE pg_catalog."default",
    answeredby_userid character varying(50) COLLATE pg_catalog."default",
    created_at timestamp without time zone,
    modified_at timestamp without time zone,
    program_id bigint,
    answered_at timestamp without time zone,
    CONSTRAINT process_questionnaire_pkey PRIMARY KEY (question_id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.process_questionnaire
    OWNER to postgres;


CREATE INDEX process_questionnaire_id_index
    ON ##SCHEMA_NAME##.process_questionnaire USING btree
    (question_id ASC NULLS LAST)
    TABLESPACE pg_default;


CREATE INDEX process_questionnaire_project_id_index
    ON ##SCHEMA_NAME##.process_questionnaire USING btree
    (project_id ASC NULLS LAST)
    TABLESPACE pg_default;


CREATE TABLE ##SCHEMA_NAME##.process_understanding
(
    processunderstanding_id bigint NOT NULL,
    project_id bigint,
    business_challenge character varying COLLATE pg_catalog."default",
    purpose character varying COLLATE pg_catalog."default",
    created_by character varying(40) COLLATE pg_catalog."default",
    created_userid character varying(40) COLLATE pg_catalog."default",
    created_at timestamp without time zone,
    modified_at timestamp without time zone,
    program_id bigint,
    benefits character varying COLLATE pg_catalog."default",
    CONSTRAINT process_understanding_pkey PRIMARY KEY (processunderstanding_id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.process_understanding
    OWNER to postgres;

CREATE INDEX process_understanding_id_index
    ON ##SCHEMA_NAME##.process_understanding USING btree
    (processunderstanding_id ASC NULLS LAST)
    TABLESPACE pg_default;

CREATE INDEX process_understanding_project_id_index
    ON ##SCHEMA_NAME##.process_understanding USING btree
    (project_id ASC NULLS LAST)
    TABLESPACE pg_default;


CREATE TABLE ##SCHEMA_NAME##.rpa_itsm_config
(
    itsm_id integer NOT NULL,
    itsm_type character varying(255) COLLATE pg_catalog."default",
    itsm_url character varying(255) COLLATE pg_catalog."default",
    itsm_username character varying(255) COLLATE pg_catalog."default",
    itsm_password character varying(255) COLLATE pg_catalog."default",
    itsm_host character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT itsm_config_pkey PRIMARY KEY (itsm_id)
   
);

CREATE SEQUENCE IF NOT EXISTS ##SCHEMA_NAME##.rpa_config_agent_machine_monitoring_id_seq
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;

ALTER SEQUENCE ##SCHEMA_NAME##.rpa_config_agent_machine_monitoring_id_seq
    OWNER TO postgres;

CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.rpa_config_agent_machine_monitoring
(
    id integer NOT NULL,
    user_id character varying(255) COLLATE pg_catalog."default",
    password character varying(255) COLLATE pg_catalog."default",
    url character varying(255) COLLATE pg_catalog."default",
    client_id character varying(255) COLLATE pg_catalog."default",
    client_secret character varying(255) COLLATE pg_catalog."default",
    granttype character varying(255) COLLATE pg_catalog."default",
    grant_token character varying(255) COLLATE pg_catalog."default",
    monitor_tool character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT rpa_config_agent_machine_monitoring_pkey PRIMARY KEY (id)
);


ALTER TABLE IF EXISTS ##SCHEMA_NAME##.rpa_config_agent_machine_monitoring
    OWNER to postgres;


CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.rpa_group_nodes
(
    id bigint NOT NULL,
    node_id character varying(255) COLLATE pg_catalog."default",
    group_id character varying(255) COLLATE pg_catalog."default",
    bot_id integer,
    version integer,
    CONSTRAINT rpa_group_nodes_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.rpa_group_nodes
    OWNER to postgres;

CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.rpa_groups
(
    id bigint NOT NULL,
    x character varying(255) COLLATE pg_catalog."default",
    y character varying(255) COLLATE pg_catalog."default",
    height character varying(255) COLLATE pg_catalog."default",
    width character varying(255) COLLATE pg_catalog."default",
    bot_active_version_id integer NOT NULL,
    bot_id integer,
    group_name character varying(255) COLLATE pg_catalog."default",
    group_id character varying(255) COLLATE pg_catalog."default",
    version integer,
    color character varying(225) COLLATE pg_catalog."default"
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.rpa_groups
    OWNER to postgres;

    
    
    
   
--  Screen_generation and tenant_navigation tables creation 
    
--CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.org_tenant
--(
--    id integer NOT NULL,
--    created_by character varying(255) COLLATE pg_catalog."default",
--    created_ts timestamp without time zone,
--    tenant_name character varying(255) COLLATE pg_catalog."default",
--    updated_by character varying(255) COLLATE pg_catalog."default",
--    updated_ts timestamp without time zone,
--    tenant_id character varying(255) COLLATE pg_catalog."default",
--    CONSTRAINT org_tenant_pkey PRIMARY KEY (id)
--)
--WITH (
--    OIDS = FALSE
--)
--TABLESPACE pg_default;
--
--ALTER TABLE ##SCHEMA_NAME##.org_tenant
--    OWNER to postgres;
    
  
    
--ScreenTable 
CREATE SEQUENCE ##SCHEMA_NAME##.ScreenTable_Screen_ID_seq START 1;
    
CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##."ScreenTable"
(
    "Screen_ID" integer NOT NULL DEFAULT nextval('##SCHEMA_NAME##.ScreenTable_Screen_ID_seq'::regclass),
    "Screen_Name" character varying(255) COLLATE pg_catalog."default",
    "Table_Name" character varying(100) COLLATE pg_catalog."default",
    "Allow_Insert" boolean,
    "Allow_Edit" boolean,
    "Allow_Delete" boolean,
    "Show_As_Child" boolean,
    "Default_Sort" character varying(100) COLLATE pg_catalog."default",
    "Default_Filter_Clause" character varying(100) COLLATE pg_catalog."default",
    "Row_Count" integer,
    "Preferences" character varying(50) COLLATE pg_catalog."default",
    "Fields" character varying(100) COLLATE pg_catalog."default",
    "Status" boolean,
    "Insights" character varying(150) COLLATE pg_catalog."default",
    "FormType" character varying(150) COLLATE pg_catalog."default",
    "ScreenType" character varying(150) COLLATE pg_catalog."default",
    CONSTRAINT "ScreenTable_pkey" PRIMARY KEY ("Screen_ID")
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##."ScreenTable"
    OWNER to postgres;
 
    
--    ElementTable 
CREATE SEQUENCE ##SCHEMA_NAME##.ElementTable_ElementId_seq START 1;

CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##."ElementTable"
(
    "ElementId" integer NOT NULL DEFAULT nextval('##SCHEMA_NAME##.ElementTable_ElementId_seq'::regclass),
    "ScreenId" integer,
    "Active" boolean DEFAULT false,
    "ColumnName" character varying(100) COLLATE pg_catalog."default",
    "DisplayName" character varying(100) COLLATE pg_catalog."default",
    "ColumnOrder" character varying(100) COLLATE pg_catalog."default",
    "ShowGrid" boolean DEFAULT false,
    "ShowSearch" boolean DEFAULT false,
    "ShowForm" boolean DEFAULT false,
    "Hidden" boolean DEFAULT false,
    "DefaultValue" character varying(100) COLLATE pg_catalog."default",
    "CreateBy" character varying(150) COLLATE pg_catalog."default",
    "CreateDatetime" character varying(150) COLLATE pg_catalog."default",
    "UpdateBy" character varying(150) COLLATE pg_catalog."default",
    "UpdateDatetime" character varying(150) COLLATE pg_catalog."default",
    "Status" boolean DEFAULT false,
    data_type character varying(250) COLLATE pg_catalog."default",
    widget_type character varying(250) COLLATE pg_catalog."default",
    read_only boolean DEFAULT false,
    mandatory boolean DEFAULT false,
    length character varying COLLATE pg_catalog."default",
    default_type character varying COLLATE pg_catalog."default",
    text_align character varying COLLATE pg_catalog."default",
    width character varying COLLATE pg_catalog."default",
    tooltip character varying COLLATE pg_catalog."default",
    placeholder character varying COLLATE pg_catalog."default",
    CONSTRAINT "ElementTable_pkey" PRIMARY KEY ("ElementId")
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##."ElementTable"
    OWNER to postgres; 
    
    
   -- project documents master   
CREATE SEQUENCE ##SCHEMA_NAME##.project_documents_master_id_seq
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;

ALTER SEQUENCE ##SCHEMA_NAME##.project_documents_master_id_seq
    OWNER TO postgres;

GRANT SELECT, USAGE ON SEQUENCE ##SCHEMA_NAME##.project_documents_master_id_seq TO dbaro;
GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.project_documents_master_id_seq TO devrw;
GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.project_documents_master_id_seq TO postgres;


CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.project_documents_master
(
    id bigint NOT NULL DEFAULT nextval('##SCHEMA_NAME##.project_documents_master_id_seq'::regclass),
    project_id bigint,
    label character varying COLLATE pg_catalog."default",
    file_size bigint,
    uploaded_date timestamp without time zone,
    uploaded_by character varying COLLATE pg_catalog."default",
    task_id bigint,
    key character varying COLLATE pg_catalog."default",
    data_type character varying COLLATE pg_catalog."default",
    child_id bigint,
    CONSTRAINT project_documents_master_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.project_documents_master
    OWNER to postgres;
    
    
--chat message
CREATE SEQUENCE ##SCHEMA_NAME##.chat_message_id_seq
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;

ALTER SEQUENCE ##SCHEMA_NAME##.chat_message_id_seq
    OWNER TO postgres;

GRANT SELECT, USAGE ON SEQUENCE ##SCHEMA_NAME##.chat_message_id_seq TO dbaro;
GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.chat_message_id_seq TO devrw;
GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.chat_message_id_seq TO postgres;

    
CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.chat_message
(
    id bigint NOT NULL DEFAULT nextval('##SCHEMA_NAME##.chat_message_id_seq'::regclass),
    message character varying COLLATE pg_catalog."default",
    project_id integer,
    user_id character varying COLLATE pg_catalog."default",
    rm_id integer,
    created_timestamp timestamp without time zone,
    first_name character varying COLLATE pg_catalog."default",
    last_name character varying COLLATE pg_catalog."default",
    reply_message character varying COLLATE pg_catalog."default",
    pinned_message boolean,
    CONSTRAINT chat_message_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.chat_message
    OWNER to postgres;
    
    
-- dashboard-list
CREATE SEQUENCE ##SCHEMA_NAME##.dashboard_list_id_seq
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;
ALTER SEQUENCE ##SCHEMA_NAME##.dashboard_list_id_seq
    OWNER TO postgres;
GRANT SELECT, USAGE ON SEQUENCE ##SCHEMA_NAME##.dashboard_list_id_seq TO dbaro;
GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.dashboard_list_id_seq TO devrw;
GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.dashboard_list_id_seq TO postgres;

    
    
CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.dashboard_list
(
    id bigint NOT NULL DEFAULT nextval('##SCHEMA_NAME##.dashboard_list_id_seq'::regclass),
    dashboard_name character varying(255) COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    last_modified_timestamp timestamp without time zone,
    default_dashboard boolean,
    first_name character varying(255) COLLATE pg_catalog."default",
    last_name character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT dashboard_list_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.dashboard_list
    OWNER to postgres;
	
	
    
-- dashboard-metrics-widgets
CREATE SEQUENCE ##SCHEMA_NAME##.dashboard_metrics_widgets_id_seq
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;
    
ALTER SEQUENCE ##SCHEMA_NAME##.dashboard_metrics_widgets_id_seq
    OWNER TO postgres;
GRANT SELECT, USAGE ON SEQUENCE ##SCHEMA_NAME##.dashboard_metrics_widgets_id_seq TO dbaro;
GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.dashboard_metrics_widgets_id_seq TO devrw;
GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.dashboard_metrics_widgets_id_seq TO postgres;

    
CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.dashboard_metrics_widgets
(
    id bigint NOT NULL DEFAULT nextval('##SCHEMA_NAME##.dashboard_metrics_widgets_id_seq'::regclass),
    screen_id bigint,
    type character varying COLLATE pg_catalog."default",
    child_id bigint,
    widget_type character varying COLLATE pg_catalog."default",
    created_timestamp timestamp without time zone,
    last_modified_timestamp timestamp without time zone,
    name character varying COLLATE pg_catalog."default",
    department character varying COLLATE pg_catalog."default",
    CONSTRAINT dashboard_metrics_widgets_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.dashboard_metrics_widgets
    OWNER to postgres;

    
    
-- project-recent-activites 
CREATE SEQUENCE ##SCHEMA_NAME##.project_recent_activities_id_seq
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;
ALTER SEQUENCE ##SCHEMA_NAME##.project_recent_activities_id_seq
    OWNER TO postgres;
GRANT SELECT, USAGE ON SEQUENCE ##SCHEMA_NAME##.project_recent_activities_id_seq TO dbaro;
GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.project_recent_activities_id_seq TO devrw;
GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.project_recent_activities_id_seq TO postgres;


    
CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.project_recent_activities
(
    id bigint NOT NULL DEFAULT nextval('##SCHEMA_NAME##.project_recent_activities_id_seq'::regclass),
    project_id bigint,
    activity text COLLATE pg_catalog."default",
    last_modified_by_email character varying COLLATE pg_catalog."default",
    last_modified_timestamp timestamp without time zone,
    last_modified_username character varying COLLATE pg_catalog."default",
    CONSTRAINT project_recent_activities_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.project_recent_activities
    OWNER to postgres;
 

    
/*connection manager*/
    
CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.configured_connection
(
    id character varying(255) NOT NULL,
    connector_name character varying(255) COLLATE pg_catalog."default",
    connection_logo bytea,
    created_by character varying(255) COLLATE pg_catalog."default",
    modified_by character varying(255) COLLATE pg_catalog."default",
    created_at timestamp with time zone,
    modified_at timestamp with time zone,
    CONSTRAINT configured_connection_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.configured_connection
    OWNER to postgres;
    
CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.configured_action
(
    id character varying(255) NOT NULL,
    fk_connection_id character varying(255) COLLATE pg_catalog."default",
    connector_name character varying(255) COLLATE pg_catalog."default",
    description character varying(255) COLLATE pg_catalog."default",
    action_type character varying(255) COLLATE pg_catalog."default",
    configuration character varying(25000) COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    modified_by character varying(255) COLLATE pg_catalog."default",
    created_at timestamp with time zone,
    modified_at timestamp with time zone,
    action_logo bytea,
    CONSTRAINT configured_action_pkey PRIMARY KEY (id),
    CONSTRAINT fk_configured_connection FOREIGN KEY (fk_connection_id)
        REFERENCES ##SCHEMA_NAME##.configured_connection (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.configured_action
    OWNER to postgres;
    
    
   
-- connection manganger related table  

 CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.rpa_meta_task_attributes
(
    attribute_id integer NOT NULL,
    atrribute_type character varying(255) COLLATE pg_catalog."default",
    attribute_max integer,
    attribute_min integer,
    attribute_name character varying(255) COLLATE pg_catalog."default",
    attribute_order integer,
    task_id integer,
    attribute_label character varying(255) COLLATE pg_catalog."default",
    attribute_value character varying(255) COLLATE pg_catalog."default",
    placeholder character varying(255) COLLATE pg_catalog."default",
    attribute_required boolean,
    attribute_visibility boolean,
    dependency character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT rpa_meta_task_attributes_pkey PRIMARY KEY (attribute_id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.rpa_meta_task_attributes
    OWNER to postgres;
    
CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.rpa_meta_task_attributes_kv
(
    key_id integer NOT NULL,
    attribute_id integer,
    key character varying(255) COLLATE pg_catalog."default",
    label character varying(255) COLLATE pg_catalog."default",
    hide_attributes character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT rpa_meta_task_attributes_kv_pkey PRIMARY KEY (key_id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.rpa_meta_task_attributes_kv
    OWNER to postgres;
    
    
CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.configured_association
(
    id serial,
    source_name character varying(255) COLLATE pg_catalog."default",
    target_name character varying(255) COLLATE pg_catalog."default",
    depricated boolean DEFAULT false,
    source_type character varying(255) COLLATE pg_catalog."default",
    target_type character varying(255) COLLATE pg_catalog."default",
    target_modified_by character varying(255) COLLATE pg_catalog."default",
    target_modified_date timestamp with time zone,
    source_id integer,
    target_id character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT configured_association_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.configured_association
    OWNER to postgres;
    
/*INSERT INTO ##SCHEMA_NAME##.rpa_config_environment(
	 active_status, active_timestamp, agent_path, comments, connection_type, created_timestamp, deploy_status, environment_name, environment_type, host_address,  password, port_number, username,tenant_id, created_by, modified_by, modified_timestamp, category_id)
	VALUES ( 7, '2020-12-28 06:58:00.746', 12, null, 'SSH', '2020-12-28 06:58:00.746', false, 'Test_env', 'Windows', '10.11.0.156', 'kjxbN1E/IkEQiwEc3k1ADg==', 44, 'sample_123','bottenantid', 'User', 'User', '2020-12-28 06:58:00.746',5);
	

INSERT INTO public.rpa_meta_bot_master(
	 bot_delete_status, bot_name, bot_org_id, bot_type_id,  bot_run_status, is_predefined,  description, department, tenant_id)
	VALUES (false, 'Test_Bot', 0, 0,  7, false,  'test-bot', 5,'bottenantid');
	
	
	
INSERT INTO ##SCHEMA_NAME##.rpa_config_bot_environment_active_version(
	bot_version_env_id, bot_id, bot_name, bot_run_status_id, created_by, created_at, last_submitted_by,
	last_submitted_at, version, bot_schedular_id, is_predefined, botschedularid, rpa_bot_diagram, 
	cateogry_id, process_intelligence_id, bpmn_process_name, bpmn_process_id, category_id)
	VALUES (1, (select MAX(bot_id) FROM public.rpa_meta_bot_master), 'Test_Bot', 1, 'Karthik Peddinti', '2021-11-16 09:53:02.86323', 
			'User', '2021-11-16 09:53:02.86323', 1, null, false, null, null, 0, 
			0, 'test', 0, 5);*/

/*CREATE TABLE IF NOT EXISTS public.deleted_users_archive
(
    id character varying(255) COLLATE pg_catalog."default" NOT NULL,
    city character varying(255) COLLATE pg_catalog."default",
    company character varying(255) COLLATE pg_catalog."default",
    country character varying(255) COLLATE pg_catalog."default",
    created_at timestamp without time zone,
    department character varying(255) COLLATE pg_catalog."default",
    designation character varying(255) COLLATE pg_catalog."default",
    enabled character varying(255) COLLATE pg_catalog."default",
    first_name character varying(255) COLLATE pg_catalog."default",
    profile_image bytea,
    last_name character varying(255) COLLATE pg_catalog."default",
    password character varying(255) COLLATE pg_catalog."default",
    phone_numer character varying(255) COLLATE pg_catalog."default",
    state character varying(255) COLLATE pg_catalog."default",
    user_id character varying(255) COLLATE pg_catalog."default",
    zipcode character varying(255) COLLATE pg_catalog."default",
    tenant_id character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT fkqbxxmn67w62shmpl3crbj6md6 FOREIGN KEY (tenant_id)
        REFERENCES public.tenant (tenant_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);	

		


INSERT INTO public.initiatives(
	id, initiatives)
	VALUES (1, 'Business Improvement');
	
	
INSERT INTO public.initiatives(
	id, initiatives)
	VALUES (2, 'Process Improvement');*/
	
	CREATE SEQUENCE ##SCHEMA_NAME##.rpa_inbox_id_seq
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;

ALTER SEQUENCE ##SCHEMA_NAME##.rpa_inbox_id_seq
    OWNER TO postgres;

GRANT SELECT, USAGE ON SEQUENCE ##SCHEMA_NAME##.rpa_inbox_id_seq TO dbaro;

GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.rpa_inbox_id_seq TO devrw;

GRANT ALL ON SEQUENCE ##SCHEMA_NAME##.rpa_inbox_id_seq TO postgres;

CREATE TABLE IF NOT EXISTS ##SCHEMA_NAME##.rpa_inbox
(
    id bigint NOT NULL DEFAULT nextval('##SCHEMA_NAME##.rpa_inbox_id_seq'::regclass),
    bot_id integer,
    run_id integer,
    approver_name character varying(255) COLLATE pg_catalog."default",
    status character varying(255) COLLATE pg_catalog."default",
    comments character varying COLLATE pg_catalog."default",
    created_at timestamp without time zone,
    modified_at timestamp without time zone,
    modified_by character varying(255) COLLATE pg_catalog."default",
    created_by character varying(255) COLLATE pg_catalog."default",
    approval_info character varying COLLATE pg_catalog."default",
    unique_id character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT rpa_inbox_pkey PRIMARY KEY (id)
)
WITH (
    OIDS = FALSE
)
TABLESPACE pg_default;

ALTER TABLE ##SCHEMA_NAME##.rpa_inbox
    OWNER to postgres;

GRANT SELECT ON TABLE ##SCHEMA_NAME##.rpa_inbox TO dbaro;

GRANT ALL ON TABLE ##SCHEMA_NAME##.rpa_inbox TO devrw;

GRANT ALL ON TABLE ##SCHEMA_NAME##.rpa_inbox TO postgres;