-- V1: 초기 스키마

create table users (
                       id bigserial primary key,
                       email varchar(255) not null unique,
                       password_hash varchar(255) not null,
                       role varchar(30) not null,
                       created_at timestamptz not null default now()
);

create table products (
                          id bigserial primary key,
                          name varchar(255) not null,
                          brand varchar(255) not null,
                          flavor_category varchar(100),
                          flavor_text varchar(255),
                          price integer not null default 0,

                          calories integer not null default 0,
                          protein integer not null default 0,
                          carbs integer not null default 0,
                          fat integer not null default 0,
                          sugar integer not null default 0,
                          sodium integer not null default 0,

                          status varchar(30) not null,
                          rejected_reason varchar(500),
                          created_by bigint,
                          created_at timestamptz not null default now(),
                          updated_at timestamptz not null default now()
);

create index idx_products_status on products(status);
create index idx_products_brand on products(brand);
create index idx_products_flavor_category on products(flavor_category);

create table comments (
                          id bigserial primary key,
                          product_id bigint not null,
                          user_id bigint not null,
                          content varchar(1000) not null,
                          created_at timestamptz not null default now(),
                          updated_at timestamptz not null default now()
);

create index idx_comments_product_id on comments(product_id);
