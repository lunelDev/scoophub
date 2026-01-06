create table refresh_tokens (
                                id bigserial primary key,
                                user_id bigint not null,
                                token_hash varchar(255) not null,
                                expires_at timestamptz not null,
                                revoked boolean not null default false,
                                created_at timestamptz not null default now(),
                                replaced_by_token_hash varchar(255),

                                constraint uq_refresh_token_hash unique(token_hash)
);

create index idx_refresh_tokens_user_id on refresh_tokens(user_id);
create index idx_refresh_tokens_expires_at on refresh_tokens(expires_at);
