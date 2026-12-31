-- Only adds columns, so the previous release can still run on this schema.
alter table reservations add column decided_by varchar(40);
alter table reservations add column decided_at timestamp;
