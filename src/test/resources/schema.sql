create sequence bookmark_id_seq start with 1 increment by 50;

create table bookmarks
(
    id         bigint       not null default nextval('bookmark_id_seq'),
    title      varchar(200) not null,
    url        varchar(500) not null,
    created_at timestamp    not null default now(),
    updated_at timestamp,
    primary key (id)
);