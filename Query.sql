DROP DATABASE IF EXISTS order_tracking_v3;

CREATE DATABASE IF NOT EXISTS `order_tracking_v3`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE `order_tracking_v3`;

-- =========================================================================
-- 1. USERS
-- =========================================================================
CREATE TABLE `users` (
                         `id` varchar(36) NOT NULL DEFAULT (uuid()),
                         `email` varchar(255) NOT NULL,
                         `password` varchar(255) NOT NULL,
                         `full_name` varchar(255) NOT NULL,
                         `phone` varchar(20) DEFAULT NULL,
                         `avatar_url` varchar(500) DEFAULT NULL COMMENT 'URL ảnh đại diện trên Cloudinary',
                         `avatar_public_id` varchar(255) DEFAULT NULL COMMENT 'Cloudinary public_id để xóa/cập nhật ảnh',
                         `role` varchar(50) NOT NULL DEFAULT 'USER' COMMENT 'ADMIN, USER, SHIPPER',
                         `status` varchar(50) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE, INACTIVE',
                         `reset_token` varchar(255) DEFAULT NULL COMMENT 'Token/OTP phục vụ chức năng quên mật khẩu',
                         `reset_token_expired_at` datetime DEFAULT NULL,
                         `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                         `created_by` varchar(255) DEFAULT NULL,
                         `updated_by` varchar(255) DEFAULT NULL,
                         `deleted` tinyint(1) NOT NULL DEFAULT '0',
                         PRIMARY KEY (`id`),
                         UNIQUE KEY `uk_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 2. ADDRESSES
-- =========================================================================
CREATE TABLE `addresses` (
                             `id` varchar(36) NOT NULL DEFAULT (uuid()),
                             `user_id` varchar(36) NOT NULL,
                             `recipient_name` varchar(255) NOT NULL,
                             `recipient_phone` varchar(20) NOT NULL,
                             `province_city` varchar(100) NOT NULL,
                             `ward_commune` varchar(100) NOT NULL,
                             `detail` varchar(255) NOT NULL,
                             `is_default` tinyint(1) NOT NULL DEFAULT '0',
                             `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             `created_by` varchar(255) DEFAULT NULL,
                             `updated_by` varchar(255) DEFAULT NULL,
                             `deleted` tinyint(1) NOT NULL DEFAULT '0',
                             PRIMARY KEY (`id`),
                             KEY `idx_addresses_user_default` (`user_id`, `is_default`, `deleted`),
                             CONSTRAINT `fk_addresses_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 3. CATEGORIES
-- =========================================================================
CREATE TABLE `categories` (
                              `id` varchar(36) NOT NULL DEFAULT (uuid()),
                              `name` varchar(255) NOT NULL,
                              `parent_id` varchar(36) DEFAULT NULL,
                              `image_url` varchar(500) DEFAULT NULL COMMENT 'URL ảnh danh mục trên Cloudinary',
                              `image_public_id` varchar(255) DEFAULT NULL COMMENT 'Cloudinary public_id để xóa/cập nhật ảnh',
                              `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                              `created_by` varchar(255) DEFAULT NULL,
                              `updated_by` varchar(255) DEFAULT NULL,
                              `deleted` tinyint(1) NOT NULL DEFAULT '0',
                              PRIMARY KEY (`id`),
                              KEY `fk_categories_parent` (`parent_id`),
                              CONSTRAINT `fk_categories_parent` FOREIGN KEY (`parent_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 4. PRODUCTS
-- =========================================================================
CREATE TABLE `products` (
                            `id` varchar(36) NOT NULL DEFAULT (uuid()),
                            `category_id` varchar(36) DEFAULT NULL,
                            `name` varchar(255) NOT NULL,
                            `description` text,
                            `image_url` varchar(500) DEFAULT NULL COMMENT 'Ảnh đại diện chính của sản phẩm trên Cloudinary',
                            `image_public_id` varchar(255) DEFAULT NULL COMMENT 'Cloudinary public_id của ảnh đại diện',
                            `gallery_urls` text DEFAULT NULL COMMENT 'Tùy chọn: lưu mảng JSON URL ảnh phụ nếu cần',
                            `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            `created_by` varchar(255) DEFAULT NULL,
                            `updated_by` varchar(255) DEFAULT NULL,
                            `deleted` tinyint(1) NOT NULL DEFAULT '0',
                            PRIMARY KEY (`id`),
                            KEY `idx_products_category` (`category_id`, `deleted`),
                            CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 5. PRODUCT_VARIANTS (Tồn kho khóa bằng Pessimistic Lock, lưu ảnh Cloudinary)
-- =========================================================================
CREATE TABLE `product_variants` (
                                    `id` varchar(36) NOT NULL DEFAULT (uuid()),
                                    `product_id` varchar(36) NOT NULL,
                                    `variant_name` varchar(255) NOT NULL,
                                    `sku` varchar(100) NOT NULL,
                                    `price` decimal(15,2) NOT NULL,
                                    `weight_gram` int NOT NULL DEFAULT '0' COMMENT 'Trọng lượng biến thể (gram) để tính phí ship',
                                    `quantity_in_stock` int NOT NULL DEFAULT '0',
                                    `image_url` varchar(500) DEFAULT NULL COMMENT 'Ảnh riêng của biến thể (NULL thì fallback ảnh product)',
                                    `image_public_id` varchar(255) DEFAULT NULL COMMENT 'Cloudinary public_id của ảnh biến thể',
                                    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                    `created_by` varchar(255) DEFAULT NULL,
                                    `updated_by` varchar(255) DEFAULT NULL,
                                    `deleted` tinyint(1) NOT NULL DEFAULT '0',
                                    PRIMARY KEY (`id`),
                                    UNIQUE KEY `uk_variants_sku` (`sku`),
                                    KEY `idx_variants_product` (`product_id`, `deleted`),
                                    CONSTRAINT `fk_variants_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
                                    CONSTRAINT `chk_variants_values` CHECK ((`price` >= 0) AND (`weight_gram` >= 0) AND (`quantity_in_stock` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 6. CARTS
-- =========================================================================
CREATE TABLE `carts` (
                         `id` varchar(36) NOT NULL DEFAULT (uuid()),
                         `user_id` varchar(36) NOT NULL,
                         `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                         `created_by` varchar(255) DEFAULT NULL,
                         `updated_by` varchar(255) DEFAULT NULL,
                         `deleted` tinyint(1) NOT NULL DEFAULT '0',
                         PRIMARY KEY (`id`),
                         UNIQUE KEY `uk_carts_user` (`user_id`),
                         CONSTRAINT `fk_carts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 7. CART_ITEMS
-- =========================================================================
CREATE TABLE `cart_items` (
                              `id` varchar(36) NOT NULL DEFAULT (uuid()),
                              `cart_id` varchar(36) NOT NULL,
                              `product_variant_id` varchar(36) NOT NULL,
                              `quantity` int NOT NULL,
                              `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                              `created_by` varchar(255) DEFAULT NULL,
                              `updated_by` varchar(255) DEFAULT NULL,
                              `deleted` tinyint(1) NOT NULL DEFAULT '0',
                              PRIMARY KEY (`id`),
                              UNIQUE KEY `uk_cart_variant` (`cart_id`, `product_variant_id`),
                              KEY `fk_cart_items_variant` (`product_variant_id`),
                              CONSTRAINT `fk_cart_items_cart` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`id`),
                              CONSTRAINT `fk_cart_items_variant` FOREIGN KEY (`product_variant_id`) REFERENCES `product_variants` (`id`),
                              CONSTRAINT `chk_cart_items_quantity` CHECK (`quantity` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 8. COUPONS (Dùng Optimistic Lock @Version + Spring Retry)
-- =========================================================================
CREATE TABLE `coupons` (
                           `id` varchar(36) NOT NULL DEFAULT (uuid()),
                           `code` varchar(100) NOT NULL,
                           `discount_type` varchar(50) NOT NULL COMMENT 'PERCENT, FIXED',
                           `coupon_category` varchar(50) NOT NULL DEFAULT 'DISCOUNT' COMMENT 'DISCOUNT, FREESHIP',
                           `discount_value` decimal(15,2) NOT NULL,
                           `max_discount_amount` decimal(15,2) DEFAULT NULL COMMENT 'Giảm tối đa (áp dụng cho mã PERCENT)',
                           `min_order_value` decimal(15,2) NOT NULL DEFAULT '0.00',
                           `max_usage` int NOT NULL DEFAULT '0',
                           `used_count` int NOT NULL DEFAULT '0',
                           `start_at` datetime DEFAULT NULL,
                           `expired_at` datetime DEFAULT NULL,
                           `version` bigint NOT NULL DEFAULT '0' COMMENT 'Optimistic Locking (@Version) kết hợp Spring Retry',
                           `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           `created_by` varchar(255) DEFAULT NULL,
                           `updated_by` varchar(255) DEFAULT NULL,
                           `deleted` tinyint(1) NOT NULL DEFAULT '0',
                           PRIMARY KEY (`id`),
                           UNIQUE KEY `uk_coupons_code` (`code`),
                           CONSTRAINT `chk_coupons_values` CHECK ((`discount_value` >= 0) AND (`min_order_value` >= 0) AND (`max_usage` >= 0) AND (`used_count` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 9. ORDERS
-- =========================================================================
CREATE TABLE `orders` (
                          `id` varchar(36) NOT NULL DEFAULT (uuid()),
                          `order_code` varchar(50) NOT NULL,
                          `user_id` varchar(36) NOT NULL,
                          `discount_coupon_id` varchar(36) DEFAULT NULL,
                          `freeship_coupon_id` varchar(36) DEFAULT NULL,
                          `carrier_code` varchar(50) DEFAULT NULL COMMENT 'Enum: GHN, GHTK, VIETTEL_POST',
                          `tracking_number` varchar(100) DEFAULT NULL,
                          `order_status` varchar(50) NOT NULL DEFAULT 'PENDING'
                              COMMENT 'AWAITING_PAYMENT, PENDING, CONFIRMED, PICKING, SHIPPING, DELIVERED, FAILED, REATTEMPT, RETURNING, RETURNED, CANCELLED',
                          `subtotal` decimal(15,2) NOT NULL,
                          `discount_amount` decimal(15,2) NOT NULL DEFAULT '0.00' COMMENT 'Số tiền giảm giá sản phẩm',
                          `shipping_fee` decimal(15,2) NOT NULL DEFAULT '0.00',
                          `shipping_discount_amount` decimal(15,2) NOT NULL DEFAULT '0.00' COMMENT 'Số tiền giảm phí vận chuyển',
                          `grand_total` decimal(15,2) NOT NULL,
                          `recipient_name` varchar(255) NOT NULL,
                          `recipient_phone` varchar(20) NOT NULL,
                          `shipping_province_city` varchar(100) NOT NULL,
                          `shipping_ward_commune` varchar(100) NOT NULL,
                          `shipping_detail` varchar(255) NOT NULL,
                          `note` text,
                          `estimated_delivery_date` date DEFAULT NULL,
                          `payment_expired_at` datetime DEFAULT NULL COMMENT 'Hạn thanh toán cho đơn ONLINE trước khi job tự hủy & hoàn kho',
                          `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          `created_by` varchar(255) DEFAULT NULL,
                          `updated_by` varchar(255) DEFAULT NULL,
                          `deleted` tinyint(1) NOT NULL DEFAULT '0',
                          PRIMARY KEY (`id`),
                          UNIQUE KEY `uk_orders_code` (`order_code`),
                          UNIQUE KEY `uk_orders_tracking_number` (`tracking_number`),
                          KEY `idx_orders_user_created` (`user_id`, `created_at` DESC),
                          KEY `idx_orders_status_expired` (`order_status`, `payment_expired_at`),
                          KEY `fk_orders_discount_coupon` (`discount_coupon_id`),
                          KEY `fk_orders_freeship_coupon` (`freeship_coupon_id`),
                          CONSTRAINT `fk_orders_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
                          CONSTRAINT `fk_orders_discount_coupon` FOREIGN KEY (`discount_coupon_id`) REFERENCES `coupons` (`id`),
                          CONSTRAINT `fk_orders_freeship_coupon` FOREIGN KEY (`freeship_coupon_id`) REFERENCES `coupons` (`id`),
                          CONSTRAINT `chk_orders_amounts` CHECK (
                              (`subtotal` >= 0)
                                  AND (`discount_amount` >= 0)
                                  AND (`shipping_fee` >= 0)
                                  AND (`shipping_discount_amount` >= 0)
                                  AND (`grand_total` >= 0)
                              )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 10. ORDER_ITEMS
-- =========================================================================
CREATE TABLE `order_items` (
                               `id` varchar(36) NOT NULL DEFAULT (uuid()),
                               `order_id` varchar(36) NOT NULL,
                               `product_variant_id` varchar(36) DEFAULT NULL,
                               `product_name` varchar(255) NOT NULL,
                               `variant_name` varchar(255) NOT NULL,
                               `sku` varchar(100) NOT NULL,
                               `image_url` varchar(500) DEFAULT NULL COMMENT 'Snapshot ảnh sản phẩm/biến thể lúc đặt hàng',
                               `quantity` int NOT NULL,
                               `unit_price` decimal(15,2) NOT NULL,
                               `subtotal` decimal(15,2) NOT NULL,
                               `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                               `created_by` varchar(255) DEFAULT NULL,
                               `updated_by` varchar(255) DEFAULT NULL,
                               `deleted` tinyint(1) NOT NULL DEFAULT '0',
                               PRIMARY KEY (`id`),
                               KEY `idx_order_items_order` (`order_id`),
                               KEY `fk_order_items_variant` (`product_variant_id`),
                               CONSTRAINT `fk_order_items_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
                               CONSTRAINT `fk_order_items_variant` FOREIGN KEY (`product_variant_id`) REFERENCES `product_variants` (`id`),
                               CONSTRAINT `chk_order_items_values` CHECK ((`quantity` > 0) AND (`unit_price` >= 0) AND (`subtotal` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 11. PAYMENTS
-- =========================================================================
CREATE TABLE `payments` (
                            `id` varchar(36) NOT NULL DEFAULT (uuid()),
                            `order_id` varchar(36) NOT NULL,
                            `provider_transaction_id` varchar(255) DEFAULT NULL,
                            `payment_provider` varchar(50) DEFAULT NULL COMMENT 'VNPAY, MOMO, STRIPE (NULL nếu COD)',
                            `amount` decimal(15,2) NOT NULL,
                            `payment_method` varchar(50) NOT NULL COMMENT 'COD, ONLINE',
                            `payment_status` varchar(50) NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID, PENDING, PAID, FAILED, REFUNDED',
                            `paid_at` datetime DEFAULT NULL,
                            `raw_webhook_payload` text DEFAULT NULL,
                            `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            `created_by` varchar(255) DEFAULT NULL,
                            `updated_by` varchar(255) DEFAULT NULL,
                            `deleted` tinyint(1) NOT NULL DEFAULT '0',
                            PRIMARY KEY (`id`),
                            UNIQUE KEY `uk_payments_provider_txn` (`provider_transaction_id`),
                            KEY `idx_payments_order` (`order_id`),
                            CONSTRAINT `fk_payments_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
                            CONSTRAINT `chk_payments_amount` CHECK (`amount` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 12. TRACKING_LOGS
-- =========================================================================
CREATE TABLE `tracking_logs` (
                                 `id` varchar(36) NOT NULL DEFAULT (uuid()),
                                 `order_id` varchar(36) NOT NULL,
                                 `actor_id` varchar(36) DEFAULT NULL COMMENT 'User ID người thực hiện cập nhật (ADMIN, SHIPPER)',
                                 `old_status` varchar(50) DEFAULT NULL,
                                 `new_status` varchar(50) NOT NULL,
                                 `location` varchar(255) DEFAULT NULL,
                                 `description` text,
                                 `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                 `created_by` varchar(255) DEFAULT NULL,
                                 `updated_by` varchar(255) DEFAULT NULL,
                                 `deleted` tinyint(1) NOT NULL DEFAULT '0',
                                 PRIMARY KEY (`id`),
                                 KEY `idx_tracking_logs_order_created` (`order_id`, `created_at`),
                                 KEY `fk_tracking_logs_actor` (`actor_id`),
                                 CONSTRAINT `fk_tracking_logs_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
                                 CONSTRAINT `fk_tracking_logs_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 13. NOTIFICATIONS (Outbox table cho Schedule Job gửi Email bất đồng bộ)
-- =========================================================================
CREATE TABLE `notifications` (
                                 `id` varchar(36) NOT NULL DEFAULT (uuid()),
                                 `order_id` varchar(36) DEFAULT NULL COMMENT 'NULL nếu là email không gắn đơn hàng (VD: quên mật khẩu)',
                                 `user_id` varchar(36) DEFAULT NULL,
                                 `recipient` varchar(255) NOT NULL COMMENT 'Email hoặc số điện thoại nhận thông báo',
                                 `notification_type` varchar(50) NOT NULL COMMENT 'ORDER_STATUS, RESET_PASSWORD, WELCOME',
                                 `title` varchar(255) DEFAULT NULL,
                                 `content` text NOT NULL,
                                 `notification_status` varchar(50) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, PROCESSING, SENT, FAILED',
                                 `retry_count` int NOT NULL DEFAULT '0',
                                 `error_message` text,
                                 `scheduled_at` datetime DEFAULT NULL,
                                 `sent_at` datetime DEFAULT NULL,
                                 `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                 `created_by` varchar(255) DEFAULT NULL,
                                 `updated_by` varchar(255) DEFAULT NULL,
                                 `deleted` tinyint(1) NOT NULL DEFAULT '0',
                                 PRIMARY KEY (`id`),
                                 KEY `fk_notifications_order` (`order_id`),
                                 KEY `fk_notifications_user` (`user_id`),
                                 KEY `idx_notifications_poll` (`notification_status`, `scheduled_at`, `deleted`),
                                 CONSTRAINT `fk_notifications_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
                                 CONSTRAINT `fk_notifications_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
                                 CONSTRAINT `chk_notifications_retry` CHECK (`retry_count` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 14. REVIEWS
-- =========================================================================
CREATE TABLE `reviews` (
                           `id` varchar(36) NOT NULL DEFAULT (uuid()),
                           `product_id` varchar(36) NOT NULL,
                           `order_item_id` varchar(36) NOT NULL COMMENT 'Mỗi sản phẩm trong đơn chỉ được đánh giá 1 lần',
                           `user_id` varchar(36) NOT NULL,
                           `rating` int NOT NULL,
                           `comment` text,
                           `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           `created_by` varchar(255) DEFAULT NULL,
                           `updated_by` varchar(255) DEFAULT NULL,
                           `deleted` tinyint(1) NOT NULL DEFAULT '0',
                           PRIMARY KEY (`id`),
                           UNIQUE KEY `uk_reviews_order_item` (`order_item_id`),
                           KEY `idx_reviews_product` (`product_id`, `deleted`),
                           KEY `fk_reviews_user` (`user_id`),
                           CONSTRAINT `fk_reviews_order_item` FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`id`),
                           CONSTRAINT `fk_reviews_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
                           CONSTRAINT `fk_reviews_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
                           CONSTRAINT `chk_reviews_rating` CHECK ((`rating` >= 1) AND (`rating` <= 5))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 15. RETURNS
-- =========================================================================
CREATE TABLE `returns` (
                           `id` varchar(36) NOT NULL DEFAULT (uuid()),
                           `order_id` varchar(36) NOT NULL,
                           `user_id` varchar(36) NOT NULL,
                           `reason` varchar(50) NOT NULL COMMENT 'DAMAGED, WRONG_ITEM, FAILED_DELIVERY, DEFECTIVE',
                           `origin_type` varchar(50) NOT NULL COMMENT 'CUSTOMER, CARRIER',
                           `status` varchar(50) NOT NULL DEFAULT 'REQUESTED' COMMENT 'REQUESTED, IN_TRANSIT, WAREHOUSE_RECEIVED, RESTOCKED, REFUNDED',
                           `refund_amount` decimal(15,2) NOT NULL DEFAULT '0.00',
                           `notes` text,
                           `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           `created_by` varchar(255) DEFAULT NULL,
                           `updated_by` varchar(255) DEFAULT NULL,
                           `deleted` tinyint(1) NOT NULL DEFAULT '0',
                           PRIMARY KEY (`id`),
                           KEY `idx_returns_order` (`order_id`),
                           KEY `fk_returns_user` (`user_id`),
                           CONSTRAINT `fk_returns_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
                           CONSTRAINT `fk_returns_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
                           CONSTRAINT `chk_returns_refund` CHECK (`refund_amount` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;