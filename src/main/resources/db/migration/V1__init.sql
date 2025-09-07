-- =============================================================================
-- Shopee-Like E-Commerce Platform Database Schema
-- Version: 1.0
-- Description: A comprehensive PostgreSQL schema designed for a modern,
--              feature-rich marketplace similar to Shopee. It includes
--              core commerce functionality, marketing tools, social features,
--              analytics, and performance optimizations.
-- =============================================================================

BEGIN;

-- =========================
-- GLOBAL EXTENSIONS
-- =========================
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS ltree;

-- =========================
-- FORWARD DECLARATIONS & DOMAINS
-- =========================
-- Forward declare tables that are referenced before definition to avoid dependency issues.
-- (This is often not needed if tables are created in the correct order, but is good practice)

-- =========================
-- CORE: USERS, SHOPS, AUTH, RBAC
-- =========================

-- Membership tiers for customer loyalty programs
CREATE TABLE IF NOT EXISTS membership_tiers (
                                                id            uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                                name          text NOT NULL UNIQUE,
                                                min_spending  bigint NOT NULL DEFAULT 0,
                                                benefits_json jsonb NOT NULL DEFAULT '{}', -- e.g., {"shipping_discount_percent": 10, "coin_multiplier": 1.2}
                                                color         text DEFAULT '#666666',
                                                icon_url      text,
                                                display_order int DEFAULT 0
);

-- Main users table with profile enhancements
CREATE TABLE IF NOT EXISTS users (
                                     id                 uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                     email              text NOT NULL UNIQUE,
                                     phone              text UNIQUE,
                                     password_hash      text NOT NULL,
                                     full_name          text,
                                     avatar_url         text,
                                     status             text NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'BLOCKED', 'DELETED')),
                                     is_seller          boolean NOT NULL DEFAULT false,
                                     date_of_birth      date,
                                     gender             text CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
                                     bio                text,
                                     total_orders       int DEFAULT 0,
                                     total_spent        bigint DEFAULT 0,
                                     membership_tier_id uuid REFERENCES membership_tiers(id),
                                     email_verified     boolean DEFAULT false,
                                     phone_verified     boolean DEFAULT false,
                                     last_login_at      timestamptz,
                                     created_at         timestamptz NOT NULL DEFAULT now(),
                                     updated_at         timestamptz NOT NULL DEFAULT now(),
                                     deleted_at         timestamptz
);
CREATE INDEX IF NOT EXISTS idx_users_status ON users(status) WHERE deleted_at IS NULL;

-- Marketplace shops
CREATE TABLE IF NOT EXISTS shops (
                                     id                 uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                     owner_user_id      uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
                                     name               text NOT NULL,
                                     slug               text NOT NULL,
                                     description        text,
                                     logo_url           text,
                                     banner_url         text,
                                     theme_color        text DEFAULT '#ee4d2d',
                                     announcement       text,
                                     rating_avg         numeric(3,2) NOT NULL DEFAULT 0.0,
                                     rating_count       int NOT NULL DEFAULT 0,
                                     status             text NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'SUSPENDED', 'DELETED')),
                                     shop_type          text DEFAULT 'NORMAL' CHECK (shop_type IN ('NORMAL', 'MALL', 'PREFERRED')),
                                     response_rate      decimal(5,4) DEFAULT 0.0,
                                     response_time_hours int DEFAULT 24,
                                     join_date          date DEFAULT CURRENT_DATE,
                                     followers_count    int DEFAULT 0,
                                     created_at         timestamptz NOT NULL DEFAULT now(),
                                     updated_at         timestamptz NOT NULL DEFAULT now(),
                                     deleted_at         timestamptz
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_shops_slug_live ON shops(slug) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_shops_owner ON shops(owner_user_id);
CREATE INDEX IF NOT EXISTS idx_shops_fulltext ON shops USING gin(to_tsvector('english', name || ' ' || COALESCE(description, ''))) WHERE deleted_at IS NULL;

-- User addresses
CREATE TABLE IF NOT EXISTS addresses (
                                         id                 uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                         user_id            uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                         label              text,
                                         receiver_name      text NOT NULL,
                                         phone              text NOT NULL,
                                         country_code       text NOT NULL DEFAULT 'VN',
                                         province           text NOT NULL,
                                         district           text NOT NULL,
                                         ward               text,
                                         line1              text NOT NULL,
                                         line2              text,
                                         postal_code        text,
                                         is_default         boolean NOT NULL DEFAULT false,
                                         created_at         timestamptz NOT NULL DEFAULT now(),
                                         updated_at         timestamptz NOT NULL DEFAULT now(),
                                         deleted_at         timestamptz
);
CREATE INDEX IF NOT EXISTS idx_addresses_user ON addresses(user_id) WHERE deleted_at IS NULL;

-- User device and token management for security and push notifications
CREATE TABLE IF NOT EXISTS device_tokens (
                                             id                 uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                             user_id            uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                             token              text NOT NULL UNIQUE,
                                             platform           text NOT NULL CHECK (platform IN ('iOS', 'Android', 'Web')),
                                             device_model       text,
                                             app_version        text,
                                             active             boolean DEFAULT true,
                                             last_ip            inet,
                                             last_seen_at       timestamptz,
                                             created_at         timestamptz NOT NULL DEFAULT now(),
                                             updated_at         timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_device_tokens_user ON device_tokens(user_id);

-- Role-Based Access Control
CREATE TABLE IF NOT EXISTS roles (
                                     id   uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                     code text NOT NULL UNIQUE,
                                     name text NOT NULL
);

CREATE TABLE IF NOT EXISTS permissions (
                                           id   uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                           code text NOT NULL UNIQUE,
                                           name text NOT NULL
);

CREATE TABLE IF NOT EXISTS role_permissions (
                                                role_id uuid NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
                                                perm_id uuid NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
                                                PRIMARY KEY (role_id, perm_id)
);

CREATE TABLE IF NOT EXISTS user_roles (
                                          user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                          role_id uuid NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
                                          PRIMARY KEY (user_id, role_id)
);


-- =========================
-- CATALOG: CATEGORIES, PRODUCTS, VARIANTS
-- =========================

-- Hierarchical categories using ltree
CREATE TABLE IF NOT EXISTS categories (
                                          id         uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                          name       text NOT NULL,
                                          slug       text NOT NULL,
                                          parent_id  uuid REFERENCES categories(id),
                                          path       ltree,
                                          position   int NOT NULL DEFAULT 0,
                                          created_at timestamptz NOT NULL DEFAULT now(),
                                          updated_at timestamptz NOT NULL DEFAULT now(),
                                          deleted_at timestamptz
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_categories_slug_live ON categories(slug) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_categories_path ON categories USING gist(path);
CREATE INDEX IF NOT EXISTS idx_categories_parent ON categories(parent_id);

-- Core product table with detailed attributes
CREATE TABLE IF NOT EXISTS products (
                                        id              uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                        shop_id         uuid NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
                                        slug            text NOT NULL,
                                        name            text NOT NULL,
                                        description     text,
                                        status          text NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ACTIVE', 'ARCHIVED')),
                                        brand           text,
                                        condition       text DEFAULT 'NEW' CHECK (condition IN ('NEW', 'USED', 'REFURBISHED')),
                                        origin_country  text,
                                        warranty_months int DEFAULT 0,
                                        weight_grams    int DEFAULT 0,
                                        dimensions_json jsonb DEFAULT '{}', -- {length, width, height, unit}
                                        created_at      timestamptz NOT NULL DEFAULT now(),
                                        updated_at      timestamptz NOT NULL DEFAULT now(),
                                        deleted_at      timestamptz,
                                        version         bigint NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_products_slug_live ON products(slug) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_products_status ON products(status) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_products_shop_status_created ON products(shop_id, status, created_at) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_products_fulltext ON products USING gin(to_tsvector('english', name || ' ' || COALESCE(description, ''))) WHERE deleted_at IS NULL;

-- Linking products to categories
CREATE TABLE IF NOT EXISTS product_categories (
                                                  product_id  uuid NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                                                  category_id uuid NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
                                                  is_primary  boolean NOT NULL DEFAULT false,
                                                  position    int NOT NULL DEFAULT 0,
                                                  PRIMARY KEY(product_id, category_id)
);
CREATE INDEX IF NOT EXISTS idx_prodcat_category ON product_categories(category_id);

-- Product options like "Size", "Color"
CREATE TABLE IF NOT EXISTS product_options (
                                               id            uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                               product_id    uuid NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                                               name          text NOT NULL,
                                               display_order int DEFAULT 0,
                                               created_at    timestamptz NOT NULL DEFAULT now()
);

-- Values for options, e.g., "Small", "Red"
CREATE TABLE IF NOT EXISTS product_option_values (
                                                     id            uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                                     option_id     uuid NOT NULL REFERENCES product_options(id) ON DELETE CASCADE,
                                                     value         text NOT NULL,
                                                     display_order int DEFAULT 0,
                                                     image_url     text,
                                                     extra_cost    bigint DEFAULT 0,
                                                     created_at    timestamptz NOT NULL DEFAULT now()
);

-- Specific product variations (SKUs)
CREATE TABLE IF NOT EXISTS product_variants (
                                                id                 uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                                product_id         uuid NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                                                sku                text NOT NULL,
                                                price              bigint NOT NULL CHECK (price >= 0),
                                                compare_at_price   bigint CHECK (compare_at_price >= 0),
                                                barcode            text,
                                                weight_grams       int DEFAULT 0,
                                                stock_threshold    int DEFAULT 5,
                                                status             text NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'ARCHIVED', 'HIDDEN')),
                                                created_at         timestamptz NOT NULL DEFAULT now(),
                                                updated_at         timestamptz NOT NULL DEFAULT now(),
                                                deleted_at         timestamptz
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_variants_sku_live ON product_variants(sku) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_variants_product ON product_variants(product_id) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_variants_status ON product_variants(status) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_variants_product_status_price ON product_variants(product_id, status, price) WHERE deleted_at IS NULL;


-- Link variants to their specific option values
CREATE TABLE IF NOT EXISTS variant_option_values (
                                                     variant_id      uuid NOT NULL REFERENCES product_variants(id) ON DELETE CASCADE,
                                                     option_value_id uuid NOT NULL REFERENCES product_option_values(id) ON DELETE CASCADE,
                                                     PRIMARY KEY (variant_id, option_value_id)
);

-- Product media (images, videos)
CREATE TABLE IF NOT EXISTS product_media (
                                             id         uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                             product_id uuid NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                                             url        text NOT NULL,
                                             media_type text NOT NULL DEFAULT 'IMAGE' CHECK (media_type IN ('IMAGE', 'VIDEO')),
                                             alt        text,
                                             position   int NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_media_product ON product_media(product_id, position);

-- Product tags for filtering and marketing
CREATE TABLE IF NOT EXISTS product_tags (
                                            id         uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                            name       text NOT NULL UNIQUE,
                                            color      text DEFAULT '#666666',
                                            type       text DEFAULT 'NORMAL' CHECK (type IN ('NORMAL', 'HOT', 'NEW', 'SALE', 'BESTSELLER')),
                                            created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS product_tag_relations (
                                                     product_id uuid NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                                                     tag_id     uuid NOT NULL REFERENCES product_tags(id) ON DELETE CASCADE,
                                                     PRIMARY KEY (product_id, tag_id)
);

-- =========================
-- INVENTORY & WAREHOUSING
-- =========================
CREATE TABLE IF NOT EXISTS warehouses (
                                          id           uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                          code         text NOT NULL UNIQUE,
                                          name         text NOT NULL,
                                          address_json jsonb,
                                          created_at   timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS inventories (
                                           id                uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                           variant_id        uuid NOT NULL REFERENCES product_variants(id) ON DELETE CASCADE,
                                           warehouse_id      uuid NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
                                           on_hand           int NOT NULL DEFAULT 0 CHECK (on_hand >= 0),
                                           reserved          int NOT NULL DEFAULT 0 CHECK (reserved >= 0),
                                           reorder_point     int DEFAULT 0,
                                           max_stock         int,
                                           last_restocked_at timestamptz,
                                           updated_at        timestamptz NOT NULL DEFAULT now(),
                                           UNIQUE(variant_id, warehouse_id)
);
CREATE INDEX IF NOT EXISTS idx_inventory_variant ON inventories(variant_id);

-- =========================
-- ORDERS, CARTS, PAYMENTS
-- =========================

-- Carts table (can be backed by Redis in production for performance)
CREATE TABLE IF NOT EXISTS carts (
                                     id           uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                     user_id      uuid REFERENCES users(id) ON DELETE CASCADE,
                                     session_id   text,
                                     currency     text NOT NULL DEFAULT 'VND',
                                     total_amount bigint DEFAULT 0,
                                     abandoned_at timestamptz,
                                     recovered_at timestamptz,
                                     created_at   timestamptz NOT NULL DEFAULT now(),
                                     updated_at   timestamptz NOT NULL DEFAULT now(),
                                     CONSTRAINT user_or_session_check CHECK (user_id IS NOT NULL OR session_id IS NOT NULL)
);
CREATE INDEX IF NOT EXISTS idx_carts_user ON carts(user_id);
CREATE INDEX IF NOT EXISTS idx_carts_session ON carts(session_id);

CREATE TABLE IF NOT EXISTS cart_items (
                                          id         uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                          cart_id    uuid NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
                                          variant_id uuid NOT NULL REFERENCES product_variants(id) ON DELETE CASCADE,
                                          qty        int NOT NULL CHECK (qty > 0),
                                          unit_price bigint NOT NULL CHECK (unit_price >= 0),
                                          added_at   timestamptz NOT NULL DEFAULT now(),
                                          UNIQUE(cart_id, variant_id)
);

-- Core orders table
CREATE TABLE IF NOT EXISTS orders (
                                      id               uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                      user_id          uuid REFERENCES users(id) ON DELETE SET NULL,
                                      shop_id          uuid NOT NULL REFERENCES shops(id) ON DELETE RESTRICT,
                                      status           text NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'CONFIRMED', 'PACKED', 'SHIPPING', 'COMPLETED', 'CANCELLED', 'REFUNDED')),
                                      currency         text NOT NULL DEFAULT 'VND',
                                      subtotal         bigint NOT NULL DEFAULT 0,
                                      shipping_fee     bigint NOT NULL DEFAULT 0,
                                      tax              bigint NOT NULL DEFAULT 0,
                                      discount         bigint NOT NULL DEFAULT 0,
                                      total            bigint NOT NULL DEFAULT 0,
                                      shipping_address jsonb,
                                      billing_address  jsonb,
                                      placed_at        timestamptz,
                                      idempotency_key  text,
                                      created_at       timestamptz NOT NULL DEFAULT now(),
                                      updated_at       timestamptz NOT NULL DEFAULT now(),
                                      deleted_at       timestamptz
);
CREATE INDEX IF NOT EXISTS idx_orders_user_status_date ON orders(user_id, status, created_at) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_orders_shop_status ON orders(shop_id, status) WHERE deleted_at IS NULL;

CREATE TABLE IF NOT EXISTS order_items (
                                           id               uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                           order_id         uuid NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                                           variant_id       uuid REFERENCES product_variants(id) ON DELETE SET NULL,
                                           sku              text NOT NULL,
                                           name             text NOT NULL,
                                           qty              int NOT NULL CHECK (qty > 0),
                                           unit_price       bigint NOT NULL CHECK (unit_price >= 0),
                                           discount         bigint NOT NULL DEFAULT 0,
                                           product_snapshot jsonb,
                                           UNIQUE(order_id, sku)
);
CREATE INDEX IF NOT EXISTS idx_order_items_order ON order_items(order_id);

CREATE TABLE IF NOT EXISTS order_status_history (
                                                    id         uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                                    order_id   uuid NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                                                    old_status text,
                                                    new_status text NOT NULL,
                                                    reason     text,
                                                    created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_order_status_hist ON order_status_history(order_id, created_at);

-- Payments table
CREATE TABLE IF NOT EXISTS payments (
                                        id         uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                        order_id   uuid NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                                        gateway    text NOT NULL, -- vnpay, stripe, payos,...
                                        amount     bigint NOT NULL,
                                        status     text NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'REQUIRES_ACTION', 'SUCCEEDED', 'FAILED', 'CANCELLED', 'REFUNDED')),
                                        txn_id     text,
                                        raw_response jsonb,
                                        created_at timestamptz NOT NULL DEFAULT now(),
                                        updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_payments_order ON payments(order_id);
CREATE INDEX IF NOT EXISTS idx_payments_status ON payments(status);
CREATE INDEX IF NOT EXISTS idx_payments_failed_recent ON payments(created_at) WHERE status = 'FAILED';

-- =========================
-- LOGISTICS & SHIPPING
-- =========================

CREATE TABLE IF NOT EXISTS carriers (
                                        id   uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                        code text NOT NULL UNIQUE,
                                        name text NOT NULL
);

CREATE TABLE IF NOT EXISTS shipments (
                                         id              uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                         order_id        uuid NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                                         carrier_id      uuid REFERENCES carriers(id),
                                         tracking_number text,
                                         status          text NOT NULL DEFAULT 'CREATED' CHECK (status IN ('CREATED', 'PICKED', 'IN_TRANSIT', 'DELIVERED', 'FAILED', 'RETURNED')),
                                         fee             bigint NOT NULL DEFAULT 0,
                                         address_to      jsonb,
                                         created_at      timestamptz NOT NULL DEFAULT now(),
                                         updated_at      timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_shipments_order ON shipments(order_id);
CREATE INDEX IF NOT EXISTS idx_shipments_status ON shipments(status);

CREATE TABLE IF NOT EXISTS shipment_tracking (
                                                 id          uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                                 shipment_id uuid NOT NULL REFERENCES shipments(id) ON DELETE CASCADE,
                                                 status      text NOT NULL,
                                                 location    text,
                                                 description text,
                                                 occurred_at timestamptz NOT NULL,
                                                 created_at  timestamptz NOT NULL DEFAULT now()
);

-- =========================
-- CUSTOMER INTERACTION: REVIEWS, Q&A
-- =========================

-- Enhanced reviews table
CREATE TABLE IF NOT EXISTS reviews (
                                       id                uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                       product_id        uuid NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                                       user_id           uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                       order_id          uuid REFERENCES orders(id) ON DELETE SET NULL, -- to verify purchase
                                       rating            int NOT NULL CHECK (rating BETWEEN 1 AND 5),
                                       title             text,
                                       body              text,
                                       status            text NOT NULL DEFAULT 'PUBLISHED' CHECK (status IN ('PUBLISHED', 'HIDDEN', 'DELETED')),
                                       helpful_count     int DEFAULT 0,
                                       variant_info_json jsonb DEFAULT '{}', -- {size: "M", color: "Red"}
                                       verified_purchase boolean DEFAULT false,
                                       created_at        timestamptz NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_review_user_product ON reviews(user_id, product_id) WHERE status <> 'DELETED';
CREATE INDEX IF NOT EXISTS idx_reviews_product_rating_created ON reviews(product_id, rating, created_at) WHERE status = 'PUBLISHED';

CREATE TABLE IF NOT EXISTS review_media (
                                            id         uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                            review_id  uuid NOT NULL REFERENCES reviews(id) ON DELETE CASCADE,
                                            media_url  text NOT NULL,
                                            media_type text DEFAULT 'IMAGE' CHECK (media_type IN ('IMAGE', 'VIDEO')),
                                            position   int DEFAULT 0,
                                            created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS review_helpful_votes (
                                                    review_id  uuid NOT NULL REFERENCES reviews(id) ON DELETE CASCADE,
                                                    user_id    uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                                    is_helpful boolean NOT NULL,
                                                    created_at timestamptz NOT NULL DEFAULT now(),
                                                    PRIMARY KEY(review_id, user_id)
);

-- Product Questions & Answers
CREATE TABLE IF NOT EXISTS product_questions (
                                                 id         uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                                 product_id uuid NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                                                 user_id    uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                                 question   text NOT NULL,
                                                 status     text DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'HIDDEN', 'DELETED')),
                                                 created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_questions_product ON product_questions(product_id, status);

CREATE TABLE IF NOT EXISTS product_answers (
                                               id            uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                               question_id   uuid NOT NULL REFERENCES product_questions(id) ON DELETE CASCADE,
                                               user_id       uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                               answer        text NOT NULL,
                                               is_seller     boolean DEFAULT false,
                                               helpful_count int DEFAULT 0,
                                               created_at    timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_answers_question ON product_answers(question_id);


-- =========================
-- SOCIAL & ENGAGEMENT
-- =========================

-- User and shop following system
CREATE TABLE IF NOT EXISTS shop_follows (
                                            user_id    uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                            shop_id    uuid NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
                                            created_at timestamptz NOT NULL DEFAULT now(),
                                            PRIMARY KEY (user_id, shop_id)
);

-- User wishlist
CREATE TABLE IF NOT EXISTS favorites (
                                         user_id         uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                         product_id      uuid NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                                         collection_name text DEFAULT 'default',
                                         notes           text,
                                         created_at      timestamptz NOT NULL DEFAULT now(),
                                         PRIMARY KEY(user_id, product_id)
);

-- Price drop alerts for wishlist items
CREATE TABLE IF NOT EXISTS price_alerts (
                                            id            uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                            user_id       uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                            variant_id    uuid NOT NULL REFERENCES product_variants(id) ON DELETE CASCADE,
                                            target_price  bigint NOT NULL,
                                            current_price bigint NOT NULL,
                                            status        text DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'TRIGGERED', 'CANCELLED')),
                                            triggered_at  timestamptz,
                                            created_at    timestamptz NOT NULL DEFAULT now(),
                                            UNIQUE(user_id, variant_id)
);

-- Shopee Coins system
CREATE TABLE IF NOT EXISTS user_coins (
                                          user_id          uuid PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
                                          balance          int NOT NULL DEFAULT 0 CHECK (balance >= 0),
                                          lifetime_balance int NOT NULL DEFAULT 0,
                                          updated_at       timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS coin_transactions (
                                                 id           uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                                 user_id      uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                                 type         text NOT NULL CHECK (type IN ('EARN', 'SPEND', 'EXPIRE', 'REFUND')),
                                                 amount       int NOT NULL,
                                                 source       text NOT NULL, -- ORDER, CHECKIN, GAME, REVIEW, REFUND
                                                 reference_id text,
                                                 description  text,
                                                 expires_at   timestamptz,
                                                 created_at   timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_coin_transactions_user ON coin_transactions(user_id, created_at);

-- Daily check-in for rewards
CREATE TABLE IF NOT EXISTS daily_checkins (
                                              user_id       uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                              check_date    date NOT NULL,
                                              coins_earned  int NOT NULL DEFAULT 0,
                                              streak_count  int NOT NULL DEFAULT 1,
                                              bonus_applied boolean DEFAULT false,
                                              PRIMARY KEY (user_id, check_date)
);

-- Chat system
CREATE TABLE IF NOT EXISTS conversations (
                                             id              uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                             type            text NOT NULL CHECK (type IN ('BUYER_SELLER', 'BUYER_SUPPORT')),
                                             participants    uuid[] NOT NULL,
                                             last_message_at timestamptz,
                                             created_at      timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_conversations_participants ON conversations USING GIN (participants);

CREATE TABLE IF NOT EXISTS messages (
                                        id              uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                        conversation_id uuid NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
                                        sender_id       uuid NOT NULL REFERENCES users(id),
                                        message_type    text DEFAULT 'TEXT' CHECK (message_type IN ('TEXT', 'IMAGE', 'PRODUCT_LINK', 'SYSTEM')),
                                        content         text NOT NULL,
                                        metadata_json   jsonb DEFAULT '{}',
                                        read_by         uuid[] DEFAULT '{}',
                                        created_at      timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_messages_conversation ON messages(conversation_id, created_at DESC);


-- =========================
-- MARKETING & PROMOTIONS
-- =========================

-- Flash sales
CREATE TABLE IF NOT EXISTS flash_sales (
                                           id          uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                           name        text NOT NULL,
                                           description text,
                                           start_time  timestamptz NOT NULL,
                                           end_time    timestamptz NOT NULL,
                                           status      text DEFAULT 'UPCOMING' CHECK (status IN ('UPCOMING', 'ACTIVE', 'ENDED', 'CANCELLED')),
                                           banner_url  text,
                                           created_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS flash_sale_items (
                                                id             uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                                flash_sale_id  uuid NOT NULL REFERENCES flash_sales(id) ON DELETE CASCADE,
                                                variant_id     uuid NOT NULL REFERENCES product_variants(id) ON DELETE CASCADE,
                                                original_price bigint NOT NULL,
                                                sale_price     bigint NOT NULL,
                                                stock_limit    int NOT NULL,
                                                sold_count     int DEFAULT 0,
                                                max_per_user   int DEFAULT 1,
                                                display_order  int DEFAULT 0
);

-- Promotions and vouchers
CREATE TABLE IF NOT EXISTS promotions (
                                          id           uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                          code         text NOT NULL UNIQUE,
                                          description  text,
                                          scope        text NOT NULL DEFAULT 'ORDER' CHECK (scope IN ('ORDER', 'ITEM', 'SHIPPING')),
                                          type         text NOT NULL, -- PERCENT/FIXED/BUY_X_GET_Y
                                          rule_json    jsonb NOT NULL DEFAULT '{}',
                                          max_discount bigint,
                                          start_at     timestamptz,
                                          end_at       timestamptz,
                                          usage_limit  int,
                                          used_count   int NOT NULL DEFAULT 0,
                                          status       text NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'PAUSED', 'EXPIRED')),
                                          created_at   timestamptz NOT NULL DEFAULT now()
);

-- User's collected vouchers
CREATE TABLE IF NOT EXISTS user_vouchers (
                                             id           uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                             user_id      uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                             promotion_id uuid NOT NULL REFERENCES promotions(id) ON DELETE CASCADE,
                                             code         text NOT NULL,
                                             status       text DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'USED', 'EXPIRED')),
                                             expires_at   timestamptz,
                                             collected_at timestamptz NOT NULL DEFAULT now(),
                                             used_at      timestamptz,
                                             order_id     uuid REFERENCES orders(id)
);
CREATE INDEX IF NOT EXISTS idx_user_vouchers_user ON user_vouchers(user_id, status);

-- Live streaming
CREATE TABLE IF NOT EXISTS live_streams (
                                            id            uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                            shop_id       uuid NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
                                            title         text NOT NULL,
                                            thumbnail_url text,
                                            stream_url    text,
                                            status        text DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'LIVE', 'ENDED', 'CANCELLED')),
                                            scheduled_at  timestamptz,
                                            started_at    timestamptz,
                                            ended_at      timestamptz,
                                            peak_viewers  int DEFAULT 0,
                                            created_at    timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS live_stream_products (
                                                    stream_id  uuid NOT NULL REFERENCES live_streams(id) ON DELETE CASCADE,
                                                    product_id uuid NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                                                    display_order int DEFAULT 0,
                                                    PRIMARY KEY(stream_id, product_id)
);

-- Mini games for engagement
CREATE TABLE IF NOT EXISTS mini_games (
                                          id                uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                          name              text NOT NULL UNIQUE,
                                          type              text NOT NULL CHECK (type IN ('WHEEL', 'SCRATCH', 'QUIZ')),
                                          config_json       jsonb NOT NULL DEFAULT '{}',
                                          max_plays_per_day int DEFAULT 3,
                                          coin_rewards_json jsonb NOT NULL DEFAULT '[]', -- [10, 20, 50]
                                          active            boolean DEFAULT true,
                                          start_date        date,
                                          end_date          date
);

CREATE TABLE IF NOT EXISTS game_plays (
                                          id         uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                          user_id    uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                          game_id    uuid NOT NULL REFERENCES mini_games(id) ON DELETE CASCADE,
                                          result_json jsonb NOT NULL DEFAULT '{}',
                                          coins_won  int DEFAULT 0,
                                          play_date  date NOT NULL DEFAULT CURRENT_DATE,
                                          created_at timestamptz NOT NULL DEFAULT now()
);
-- This unique index enforces the daily play limit
CREATE UNIQUE INDEX IF NOT EXISTS idx_game_plays_daily_plays ON game_plays (user_id, game_id, play_date);


-- =========================
-- ANALYTICS & TRACKING
-- =========================

-- Product views tracking
CREATE TABLE IF NOT EXISTS product_views (
                                             id         uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                             product_id uuid NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                                             user_id    uuid REFERENCES users(id) ON DELETE SET NULL,
                                             session_id text,
                                             ip_address inet,
                                             referrer   text,
                                             viewed_at  timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_product_views_product ON product_views(product_id, viewed_at DESC);
CREATE INDEX IF NOT EXISTS idx_product_views_user ON product_views(user_id, viewed_at DESC);

-- Search query tracking
CREATE TABLE IF NOT EXISTS search_queries (
                                              id              uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                              query           text NOT NULL,
                                              user_id         uuid REFERENCES users(id) ON DELETE SET NULL,
                                              session_id      text,
                                              results_count   int DEFAULT 0,
                                              filters_json    jsonb DEFAULT '{}',
                                              created_at      timestamptz NOT NULL DEFAULT now()
);

-- Product recommendations engine output
CREATE TABLE IF NOT EXISTS product_recommendations (
                                                       id           uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                                       user_id      uuid REFERENCES users(id) ON DELETE CASCADE,
                                                       product_id   uuid NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                                                       score        decimal(3,2) NOT NULL DEFAULT 0.0,
                                                       reason       text NOT NULL, -- 'viewed_similar', 'bought_together', 'trending'
                                                       algorithm    text DEFAULT 'collaborative_filtering',
                                                       generated_at timestamptz NOT NULL DEFAULT now(),
                                                       expires_at   timestamptz DEFAULT (now() + interval '7 days')
);
CREATE INDEX IF NOT EXISTS idx_recommendations_user ON product_recommendations(user_id, score DESC, expires_at);

-- =========================
-- SYSTEM & NOTIFICATIONS
-- =========================

-- General notifications
CREATE TABLE IF NOT EXISTS notifications (
                                             id           uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
                                             user_id      uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                             title        text NOT NULL,
                                             message      text NOT NULL,
                                             image_url    text,
                                             action_url   text,
                                             category     text DEFAULT 'GENERAL',
                                             read_at      timestamptz,
                                             created_at   timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_notifications_user ON notifications(user_id, created_at DESC);

-- User preferences for notifications
CREATE TABLE IF NOT EXISTS notification_preferences (
                                                        user_id   uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                                        channel   text NOT NULL CHECK (channel IN ('EMAIL', 'SMS', 'PUSH', 'INAPP')),
                                                        category  text NOT NULL, -- e.g., 'PROMOTIONS', 'ORDER_UPDATES', 'SOCIAL'
                                                        enabled   boolean DEFAULT true,
                                                        PRIMARY KEY (user_id, channel, category)
);

-- General system settings
CREATE TABLE IF NOT EXISTS system_settings (
                                               key         text PRIMARY KEY,
                                               value_json  jsonb NOT NULL DEFAULT '{}',
                                               description text,
                                               updated_at  timestamptz NOT NULL DEFAULT now()
);

-- =========================
-- VIEWS FOR COMMON QUERIES
-- =========================

CREATE OR REPLACE VIEW popular_products AS
SELECT
    p.id,
    p.name,
    p.slug,
    s.name AS shop_name,
    COUNT(DISTINCT oi.order_id) as order_count,
    SUM(oi.qty) as total_sold,
    AVG(r.rating) as avg_rating,
    COUNT(r.id) as review_count,
    MIN(pv.price) as min_price,
    MAX(pv.price) as max_price
FROM products p
         JOIN shops s ON p.shop_id = s.id
         LEFT JOIN product_variants pv ON p.id = pv.product_id AND pv.deleted_at IS NULL
         LEFT JOIN order_items oi ON pv.id = oi.variant_id
         LEFT JOIN reviews r ON p.id = r.product_id AND r.status = 'PUBLISHED'
WHERE p.status = 'ACTIVE' AND p.deleted_at IS NULL
GROUP BY p.id, s.name
ORDER BY total_sold DESC NULLS LAST;

CREATE OR REPLACE VIEW shop_performance AS
SELECT
    s.id,
    s.name,
    s.slug,
    s.rating_avg,
    s.rating_count,
    s.followers_count,
    COUNT(DISTINCT p.id) as product_count,
    COUNT(DISTINCT o.id) as total_orders,
    COALESCE(SUM(CASE WHEN o.status = 'COMPLETED' THEN o.total ELSE 0 END), 0) as total_revenue,
    AVG(EXTRACT(EPOCH FROM (osh.created_at - o.placed_at))/3600) FILTER (WHERE osh.new_status = 'SHIPPING') as avg_processing_hours
FROM shops s
         LEFT JOIN products p ON s.id = p.shop_id AND p.deleted_at IS NULL
         LEFT JOIN orders o ON s.id = o.shop_id AND o.deleted_at IS NULL AND o.placed_at IS NOT NULL
         LEFT JOIN order_status_history osh ON o.id = osh.order_id
WHERE s.deleted_at IS NULL
GROUP BY s.id;


-- =========================
-- TRIGGERS FOR MAINTAINING COUNTERS
-- =========================

-- Update shop followers count
CREATE OR REPLACE FUNCTION update_shop_followers_count()
    RETURNS trigger AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        UPDATE shops SET followers_count = followers_count + 1 WHERE id = NEW.shop_id;
        RETURN NEW;
    ELSIF TG_OP = 'DELETE' THEN
        UPDATE shops SET followers_count = GREATEST(0, followers_count - 1) WHERE id = OLD.shop_id;
        RETURN OLD;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_shop_followers_count
    AFTER INSERT OR DELETE ON shop_follows
    FOR EACH ROW EXECUTE FUNCTION update_shop_followers_count();

-- Update review helpful count
CREATE OR REPLACE FUNCTION update_review_helpful_count()
    RETURNS trigger AS $$
DECLARE
    vote_change int;
BEGIN
    IF TG_OP = 'INSERT' THEN
        vote_change := CASE WHEN NEW.is_helpful THEN 1 ELSE -1 END;
        UPDATE reviews SET helpful_count = helpful_count + vote_change WHERE id = NEW.review_id;
        RETURN NEW;
    ELSIF TG_OP = 'UPDATE' THEN
        IF OLD.is_helpful <> NEW.is_helpful THEN
            vote_change := CASE WHEN NEW.is_helpful THEN 2 ELSE -2 END;
            UPDATE reviews SET helpful_count = helpful_count + vote_change WHERE id = NEW.review_id;
        END IF;
        RETURN NEW;
    ELSIF TG_OP = 'DELETE' THEN
        vote_change := CASE WHEN OLD.is_helpful THEN -1 ELSE 1 END;
        UPDATE reviews SET helpful_count = helpful_count + vote_change WHERE id = OLD.review_id;
        RETURN OLD;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_review_helpful_count
    AFTER INSERT OR UPDATE OR DELETE ON review_helpful_votes
    FOR EACH ROW EXECUTE FUNCTION update_review_helpful_count();

-- =========================
-- SAMPLE DATA FOR TESTING
-- =========================
INSERT INTO membership_tiers (name, min_spending, benefits_json, color, display_order) VALUES
                                                                                           ('Bronze', 0, '{"shipping_discount_percent": 0, "coin_multiplier": 1.0}', '#CD7F32', 1),
                                                                                           ('Silver', 5000000, '{"shipping_discount_percent": 10, "coin_multiplier": 1.2}', '#C0C0C0', 2),
                                                                                           ('Gold', 15000000, '{"shipping_discount_percent": 20, "coin_multiplier": 1.5}', '#FFD700', 3),
                                                                                           ('Diamond', 50000000, '{"shipping_discount_percent": 30, "coin_multiplier": 2.0}', '#B9F2FF', 4)
ON CONFLICT (name) DO NOTHING;

INSERT INTO product_tags (name, color, type) VALUES
                                                 ('Hot', '#FF4444', 'HOT'),
                                                 ('New', '#00AA00', 'NEW'),
                                                 ('Sale', '#FF6600', 'SALE'),
                                                 ('Best Seller', '#9900FF', 'BESTSELLER'),
                                                 ('Limited Edition', '#FFD700', 'NORMAL'),
                                                 ('Eco-Friendly', '#22AA22', 'NORMAL')
ON CONFLICT (name) DO NOTHING;

INSERT INTO mini_games (name, type, config_json, max_plays_per_day, coin_rewards_json) VALUES
                                                                                           ('Lucky Wheel', 'WHEEL', '{"segments": 8, "colors": ["#FF4444", "#44FF44", "#4444FF"]}', 3, '[5, 10, 20, 50, 100]'),
                                                                                           ('Scratch Card', 'SCRATCH', '{"grid_size": "3x3"}', 5, '[10, 25, 50]'),
                                                                                           ('Daily Quiz', 'QUIZ', '{"topic": "general", "questions": 5}', 1, '[50, 100, 200]')
ON CONFLICT (name) DO NOTHING;


COMMIT;
