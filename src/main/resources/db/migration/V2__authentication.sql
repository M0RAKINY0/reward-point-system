create table user_credentials (
    user_id uuid primary key references users(id) on delete cascade,
    email varchar(320) not null unique,
    password_hash varchar(255) not null,
    failed_login_attempts integer not null default 0,
    locked_until timestamp with time zone,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint ck_user_credentials_failed_attempts_non_negative check (failed_login_attempts >= 0)
);

create table auth_sessions (
    id uuid primary key,
    user_id uuid not null references users(id) on delete cascade,
    created_at timestamp with time zone not null,
    expires_at timestamp with time zone not null,
    last_seen_at timestamp with time zone not null,
    revoked_at timestamp with time zone,
    revoke_reason varchar(80),
    user_agent varchar(512),
    ip_address varchar(64)
);

create table refresh_tokens (
    id uuid primary key,
    session_id uuid not null references auth_sessions(id) on delete cascade,
    user_id uuid not null references users(id) on delete cascade,
    token_hash varchar(64) not null unique,
    created_at timestamp with time zone not null,
    expires_at timestamp with time zone not null,
    used_at timestamp with time zone,
    revoked_at timestamp with time zone,
    revoke_reason varchar(80),
    replaced_by_id uuid references refresh_tokens(id)
);

create index idx_auth_sessions_user_active on auth_sessions(user_id, revoked_at, expires_at);
create index idx_refresh_tokens_session on refresh_tokens(session_id, created_at desc);
create index idx_refresh_tokens_user on refresh_tokens(user_id, created_at desc);
