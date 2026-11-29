-- Accounts (docs/adr/0008-accounts-with-oauth2-login.md). A user signs in with GitHub or Google; Init
-- keeps only what it needs: who they are at the provider, a display name, an email if the provider
-- shares one, and the profile they fill in. No passwords. Deleting the account deletes the row.

create table users (
    id               bigint generated always as identity primary key,
    provider         varchar(16)  not null,
    provider_user_id varchar(100) not null,
    display_name     varchar(200),
    email            varchar(320),
    field_of_study   varchar(100),
    study_year       integer,
    skills           text[]       not null default '{}',
    cities           text[]       not null default '{}',
    created_at       timestamptz  not null default now(),
    updated_at       timestamptz  not null default now(),
    constraint uq_users_provider_user unique (provider, provider_user_id),
    constraint ck_users_provider check (provider in ('GITHUB', 'GOOGLE')),
    constraint ck_users_study_year check (study_year between 1 and 6)
);
