create table coupons (
    id uuid primary key,
    code text not null,
    created_at timestamp not null,
    max_usage integer not null,
    current_usage integer not null default 0,
    country text not null,
    constraint uq_coupons_code unique (code)
);

create table coupon_redemptions (
    id uuid primary key,
    coupon_id uuid not null references coupons (id) on delete cascade,
    user_id uuid not null,
    redeemed_at timestamp not null,
    constraint uq_coupon_redemptions_coupon_user unique (coupon_id, user_id)
);

create index idx_coupon_redemptions_coupon_id on coupon_redemptions (coupon_id);
