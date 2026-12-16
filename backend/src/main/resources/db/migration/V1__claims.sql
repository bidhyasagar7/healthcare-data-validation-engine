create table upload(id bigserial primary key,filename text not null,amount_limit numeric not null,status text not null,created_at timestamptz default now());
create table claim_row(row_id bigserial primary key,upload_id bigint not null references upload(id),claim_id text not null,member_id text not null,service_date text not null,amount text not null,status text not null default 'PENDING',errors text not null default '',reviewed boolean not null default false);
create index claim_upload_row on claim_row(upload_id,row_id);
create index claim_duplicate on claim_row(upload_id,claim_id,row_id);
create index claim_status on claim_row(upload_id,status,row_id);
create table audit(id bigserial primary key,upload_id bigint references upload(id),actor text not null,action text not null,created_at timestamptz default now());
