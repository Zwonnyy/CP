create table if not exists categories (
    id bigserial primary key,
    name varchar(100) not null,
    slug varchar(150) not null unique,
    description varchar(500),
    created_at timestamp not null,
    updated_at timestamp not null
);

create table if not exists products (
    id bigserial primary key,
    category_id bigint not null references categories(id),
    name varchar(200) not null,
    brand varchar(100),
    image_url varchar(1000),
    price numeric(12, 2),
    coupang_product_id varchar(100),
    created_at timestamp not null,
    updated_at timestamp not null
);

create table if not exists affiliate_links (
    id bigserial primary key,
    product_id bigint not null references products(id),
    provider varchar(30) not null,
    original_url varchar(1500) not null,
    tracking_url varchar(1500) not null,
    active boolean not null,
    created_at timestamp not null,
    updated_at timestamp not null
);

create table if not exists review_articles (
    id bigserial primary key,
    product_id bigint not null references products(id),
    category_id bigint not null references categories(id),
    title varchar(250) not null,
    slug varchar(200) not null unique,
    summary varchar(500) not null,
    content text not null,
    meta_title varchar(250) not null,
    meta_description varchar(300) not null,
    target_keyword varchar(150) not null,
    tistory_url varchar(1000),
    tistory_tags varchar(500),
    hero_image_url varchar(1000),
    content_type varchar(40),
    operation_status varchar(40),
    noindex_enabled boolean,
    status varchar(30) not null,
    published_at timestamp,
    created_at timestamp not null,
    updated_at timestamp not null
);

create table if not exists article_stats (
    id bigserial primary key,
    review_article_id bigint not null unique references review_articles(id),
    view_count bigint not null,
    click_count bigint not null,
    last_viewed_at timestamp,
    last_clicked_at timestamp,
    created_at timestamp not null,
    updated_at timestamp not null
);

create index if not exists idx_products_category_id on products(category_id);
create index if not exists idx_affiliate_links_product_id on affiliate_links(product_id);
create index if not exists idx_review_articles_product_id on review_articles(product_id);
create index if not exists idx_review_articles_category_id on review_articles(category_id);
create index if not exists idx_review_articles_status_published_at on review_articles(status, published_at);
