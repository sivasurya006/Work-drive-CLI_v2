drop database if exists WorkDrive;
create database WorkDrive;
use WorkDrive;

create table users (
    user_id int primary key auto_increment,
    email varchar(255) unique not null,
    name varchar(50) not null,
    password_hash varchar(60) not null
);

create table resources (
    resource_id int primary key auto_increment,
    name varchar(255) not null,
    type enum('file','folder') not null,
    owner_id int not null,
    last_modifier_id int,
    created_at timestamp default current_timestamp,
    parent_id int,
    
    constraint uq_resource_name unique (name, parent_id, owner_id),

    constraint fk_resource_owner
        foreign key (owner_id)
        references users(user_id)
        on delete cascade,

    constraint fk_resource_modifier foreign key (last_modifier_id)
        references users(user_id)
        on delete set null,

    constraint fk_resource_parent foreign key (parent_id)
        references resources(resource_id)
        on delete cascade
);

create table shared_resources (
    resource_id int not null,
    shared_with int not null,
    shared_by int not null,
    permission enum('view', 'write', 'share') not null,

    primary key (resource_id, shared_with),

    constraint fk_shared_resource
        foreign key (resource_id)
        references resources(resource_id)
        on delete cascade,

    constraint fk_shared_by
        foreign key (shared_by)
        references users(user_id)
        on delete cascade,

    constraint fk_shared_with
        foreign key (shared_with)
        references users(user_id)
        on delete cascade
);


create index idx_resources_owner on resources(owner_id);
create index idx_resources_parent on resources(parent_id);
create index idx_resources_last_modifier on resources(last_modifier_id);
create index idx_resources_parent_owner on resources(parent_id, owner_id);
create index idx_resources_owner_type on resources(owner_id, type);
create index idx_email_password on users(email,password_hash);
create index idx_shared_shared_with on shared_resources(shared_with);
create index idx_shared_shared_by on shared_resources(shared_by);

