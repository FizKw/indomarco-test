-- The whitelist is per user, so it becomes a plain join table instead of a
-- global resource with its own CRUD endpoints.

drop table if exists mt_whitelist_store;

create table tr_user_whitelist_store (
    user_id  bigint not null references mt_user (id) on delete cascade,
    store_id bigint not null references mt_store (id) on delete cascade,
    primary key (user_id, store_id)
);

create index idx_user_whitelist_store_store on tr_user_whitelist_store (store_id);

-- No privilege is needed for a user's own whitelist; drop the retired ones.
delete from tr_role_privilege
where privilege_id in (select id from mt_privilege where name like '%WHITELIST%');

delete from mt_privilege where name like '%WHITELIST%';
