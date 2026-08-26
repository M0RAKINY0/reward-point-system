create table users (
    id uuid primary key,
    display_name varchar(100) not null,
    status varchar(20) not null,
    created_at timestamp with time zone not null
);

create table point_accounts (
    user_id uuid primary key references users(id),
    available_points bigint not null default 0,
    version bigint not null default 0,
    constraint ck_point_accounts_non_negative check (available_points >= 0)
);

create table wallet_accounts (
    user_id uuid primary key references users(id),
    currency varchar(3) not null,
    balance_kobo bigint not null default 0,
    version bigint not null default 0,
    constraint ck_wallet_accounts_non_negative check (balance_kobo >= 0)
);

create table purchase_rewards (
    id uuid primary key,
    user_id uuid not null references users(id),
    purchase_id varchar(100) not null,
    amount_kobo bigint not null,
    currency varchar(3) not null,
    points_awarded bigint not null,
    points_balance_after bigint not null,
    created_at timestamp with time zone not null,
    constraint uk_purchase_user_purchase unique (user_id, purchase_id),
    constraint ck_purchase_rewards_positive_amount check (amount_kobo > 0),
    constraint ck_purchase_rewards_non_negative_points check (points_awarded >= 0)
);

create table redemptions (
    id uuid primary key,
    user_id uuid not null references users(id),
    idempotency_key varchar(100) not null,
    points bigint not null,
    amount_kobo bigint not null,
    currency varchar(3) not null,
    status varchar(20) not null,
    point_balance_after bigint not null,
    wallet_balance_after_kobo bigint not null,
    created_at timestamp with time zone not null,
    constraint uk_redemption_user_idempotency unique (user_id, idempotency_key),
    constraint ck_redemptions_positive_points check (points > 0),
    constraint ck_redemptions_positive_amount check (amount_kobo > 0)
);

create table point_ledger (
    id uuid primary key,
    user_id uuid not null references users(id),
    type varchar(20) not null,
    points_delta bigint not null,
    balance_after bigint not null,
    reference_type varchar(30) not null,
    reference_id varchar(100) not null,
    description varchar(255),
    created_at timestamp with time zone not null,
    constraint ck_point_ledger_balance_non_negative check (balance_after >= 0)
);

create table wallet_ledger (
    id uuid primary key,
    user_id uuid not null references users(id),
    type varchar(20) not null,
    amount_kobo bigint not null,
    currency varchar(3) not null,
    balance_after_kobo bigint not null,
    reference_type varchar(30) not null,
    reference_id varchar(100) not null,
    description varchar(255),
    created_at timestamp with time zone not null,
    constraint ck_wallet_ledger_positive_amount check (amount_kobo > 0),
    constraint ck_wallet_ledger_balance_non_negative check (balance_after_kobo >= 0)
);

create table outbox_events (
    id uuid primary key,
    aggregate_type varchar(50) not null,
    aggregate_id uuid not null,
    event_type varchar(100) not null,
    event_version integer not null,
    payload text not null,
    status varchar(20) not null,
    attempts integer not null default 0,
    next_attempt_at timestamp with time zone not null,
    created_at timestamp with time zone not null,
    published_at timestamp with time zone
);

create index idx_point_ledger_user_created on point_ledger(user_id, created_at desc);
create index idx_wallet_ledger_user_created on wallet_ledger(user_id, created_at desc);
create index idx_outbox_pending on outbox_events(status, next_attempt_at, created_at);
