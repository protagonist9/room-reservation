create table app_users (
    username      varchar(40)  primary key,
    display_name  varchar(80)  not null,
    password_hash varchar(120) not null,
    role          varchar(20)  not null
);
