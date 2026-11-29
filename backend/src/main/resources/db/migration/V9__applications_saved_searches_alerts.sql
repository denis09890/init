-- Milestone 3: the application tracker, saved searches and email alerts. Everything here belongs to a
-- user and is deleted with the account (on delete cascade).

-- Postings a user follows, and how far their application got.
create table applications (
    id         bigint generated always as identity primary key,
    user_id    bigint        not null references users (id) on delete cascade,
    posting_id bigint        not null references postings (id) on delete cascade,
    status     varchar(16)   not null,
    note       varchar(1000),
    created_at timestamptz   not null default now(),
    updated_at timestamptz   not null default now(),
    constraint uq_applications_user_posting unique (user_id, posting_id),
    constraint ck_applications_status check (status in ('SAVED', 'APPLIED', 'INTERVIEW', 'OFFER', 'REJECTED'))
);

-- Filters a user saved, as the query string of the postings API (q=java&city=cluj&type=INTERNSHIP).
create table saved_searches (
    id              bigint generated always as identity primary key,
    user_id         bigint        not null references users (id) on delete cascade,
    name            varchar(100)  not null,
    query           varchar(1000) not null,
    email_alerts    boolean       not null default false,
    -- postings first seen after this are "new" on the saved searches page
    last_viewed_at  timestamptz   not null default now(),
    -- postings first seen after this go into the next alert email
    last_alerted_at timestamptz   not null default now(),
    created_at      timestamptz   not null default now()
);

create index ix_saved_searches_user on saved_searches (user_id);
create index ix_saved_searches_alerts on saved_searches (user_id) where email_alerts;

-- Transactional outbox: an alert email is written here in the same transaction that advances
-- last_alerted_at, then sent by a separate job, so a failed send is retried and never lost.
create table email_outbox (
    id         bigint generated always as identity primary key,
    user_id    bigint        not null references users (id) on delete cascade,
    recipient  varchar(320)  not null,
    subject    varchar(200)  not null,
    html_body  varchar(20000) not null,
    created_at timestamptz   not null default now(),
    sent_at    timestamptz,
    attempts   integer       not null default 0,
    last_error varchar(500)
);

create index ix_email_outbox_unsent on email_outbox (created_at) where sent_at is null;
