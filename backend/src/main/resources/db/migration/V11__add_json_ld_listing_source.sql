-- A new source type: schema.org JobPosting JSON-LD read from the job pages a career site links from its
-- listing pages (docs/adr/0012-json-ld-listing-connector.md). Enum-like columns are varchar + CHECK, so
-- adding a value means replacing the three constraints that list the source types.

alter table company_sources drop constraint ck_company_sources_source_type;
alter table company_sources add constraint ck_company_sources_source_type
    check (source_type in ('GREENHOUSE', 'LEVER', 'SMARTRECRUITERS', 'JSON_LD', 'ASHBY', 'PERSONIO',
                           'JSON_LD_LISTING'));

alter table postings drop constraint ck_postings_source_type;
alter table postings add constraint ck_postings_source_type
    check (source_type in ('GREENHOUSE', 'LEVER', 'SMARTRECRUITERS', 'JSON_LD', 'ASHBY', 'PERSONIO',
                           'JSON_LD_LISTING'));

alter table ingestion_runs drop constraint ck_ingestion_runs_source_type;
alter table ingestion_runs add constraint ck_ingestion_runs_source_type
    check (source_type in ('GREENHOUSE', 'LEVER', 'SMARTRECRUITERS', 'JSON_LD', 'ASHBY', 'PERSONIO',
                           'JSON_LD_LISTING'));
