-- The language a user reads Init in (the site keeps it in the browser too); alert emails are written in it.
alter table users
    add column language varchar(2) not null default 'en',
    add constraint ck_users_language check (language in ('en', 'ro'));
