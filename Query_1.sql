-- Chọn đúng tên database của bạn
-- USE order_tracking_system;

START TRANSACTION;

-- =========================================================================
-- (TÙY CHỌN) DỌN DỮ LIỆU CŨ NẾU MUỐN CHẠY LẠI TỪ ĐẦU
-- =========================================================================
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE TABLE returns;
-- TRUNCATE TABLE reviews;
-- TRUNCATE TABLE notifications;
-- TRUNCATE TABLE tracking_logs;
-- TRUNCATE TABLE payments;
-- TRUNCATE TABLE order_items;
-- TRUNCATE TABLE orders;
-- TRUNCATE TABLE coupons;
-- TRUNCATE TABLE cart_items;
-- TRUNCATE TABLE carts;
-- TRUNCATE TABLE product_variants;
-- TRUNCATE TABLE products;
-- TRUNCATE TABLE categories;
-- TRUNCATE TABLE addresses;
-- TRUNCATE TABLE users;
-- SET FOREIGN_KEY_CHECKS = 1;

-- =========================================================================
-- 1. USERS (4 tài khoản: ADMIN, SHIPPER, 2 USER — mật khẩu đều là "password")
-- =========================================================================
INSERT INTO users (
    id, email, password, full_name, phone, avatar_url, avatar_public_id, role,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
      (
          'user-admin-01', 'admin@ordertracking.vn',
          '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
          'Quản Trị Viên Hệ Thống', '0901000001', NULL, NULL, 'ADMIN',
          0, NOW(), NOW(), 'SYSTEM', 'SYSTEM'
      ),
      (
          'user-shipper-01', 'shipper@ordertracking.vn',
          '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
          'Trần Văn Giao Hàng', '0901000002', NULL, NULL, 'SHIPPER',
          0, NOW(), NOW(), 'SYSTEM', 'SYSTEM'
      ),
      (
          'user-cust-01', 'khachhang1@ordertracking.vn',
          '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
          'Nguyễn Minh Anh', '0987654321', NULL, NULL, 'USER',
          0, NOW(), NOW(), 'SYSTEM', 'SYSTEM'
      ),
      (
          'user-cust-02', 'khachhang2@ordertracking.vn',
          '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
          'Lê Hoàng Nam', '0976543210', NULL, NULL, 'USER',
          0, NOW(), NOW(), 'SYSTEM', 'SYSTEM'
      );

-- =========================================================================
-- 2. ADDRESSES (3 địa chỉ — user-cust-01 có 2 địa chỉ để test đổi/xóa mặc định)
-- =========================================================================
INSERT INTO addresses (
    id, user_id, recipient_name, recipient_phone, province_city, ward_commune, detail, is_default,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
      (
          'addr-01', 'user-cust-01', 'Nguyễn Minh Anh', '0987654321',
          'Hà Nội', 'Phường Khương Đình', 'Số 141 Chiến Thắng, Thanh Xuân', 1,
          0, NOW(), NOW(), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'
      ),
      (
          'addr-02', 'user-cust-01', 'Nguyễn Minh Anh (Công ty)', '0987654321',
          'Hà Nội', 'Phường Dịch Vọng Hậu', 'Tòa nhà FPT, Duy Tân, Cầu Giấy', 0,
          0, NOW(), NOW(), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'
      ),
      (
          'addr-03', 'user-cust-02', 'Lê Hoàng Nam', '0976543210',
          'TP. Hồ Chí Minh', 'Phường Bến Nghé', 'Số 68 Nguyễn Huệ, Quận 1', 1,
          0, NOW(), NOW(), 'khachhang2@ordertracking.vn', 'khachhang2@ordertracking.vn'
      );

-- =========================================================================
-- 3. CATEGORIES (Cây danh mục cha - con + 1 danh mục rỗng để test xóa mềm)
-- =========================================================================
INSERT INTO categories (
    id, name, parent_id, image_url, image_public_id,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
      (
          'cat-01', 'Thiết bị điện tử', NULL,
          'https://placehold.co/400x400/png?text=Dien+Tu', NULL,
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      ),
      (
          'cat-02', 'Bàn phím & Chuột', 'cat-01',
          'https://placehold.co/400x400/png?text=Ban+Phim+Chuot', NULL,
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      ),
      (
          'cat-03', 'Âm thanh & Tai nghe', 'cat-01',
          'https://placehold.co/400x400/png?text=Am+Thanh', NULL,
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      ),
      (
          'cat-04', 'Danh mục trống (Test xóa)', NULL,
          NULL, NULL,
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      );

-- =========================================================================
-- 4. PRODUCTS (4 sản phẩm thuộc các danh mục con)
-- =========================================================================
INSERT INTO products (
    id, category_id, name, description, image_url, image_public_id, gallery_urls,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
      (
          'prod-01', 'cat-02', 'Bàn phím cơ Keychron K2 Pro',
          'Bàn phím cơ không dây layout 75%, hỗ trợ QMK/VIA, hotswap 5 pin, khung nhôm chắc chắn.',
          'https://placehold.co/600x600/png?text=Keychron+K2+Pro', NULL,
          '["https://placehold.co/600x600/png?text=K2+View+1","https://placehold.co/600x600/png?text=K2+View+2"]',
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      ),
      (
          'prod-02', 'cat-02', 'Chuột không dây Logitech MX Master 3S',
          'Cảm biến 8000 DPI hoạt động trên mặt kính, click siêu êm, cuộn điện từ MagSpeed.',
          'https://placehold.co/600x600/png?text=MX+Master+3S', NULL,
          '["https://placehold.co/600x600/png?text=MX3S+Side"]',
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      ),
      (
          'prod-03', 'cat-03', 'Tai nghe chống ồn Sony WH-1000XM5',
          'Chống ồn chủ động 8 micro, thời lượng pin 30 giờ, hỗ trợ LDAC chất lượng cao.',
          'https://placehold.co/600x600/png?text=Sony+XM5', NULL,
          NULL,
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      ),
      (
          'prod-04', 'cat-03', 'Loa Bluetooth Marshall Emberton II',
          'Âm thanh đa hướng 360 độ True Stereophonic, chống nước chuẩn IP67, pin 30 giờ.',
          'https://placehold.co/600x600/png?text=Marshall+Emberton', NULL,
          NULL,
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      );

-- =========================================================================
-- 5. PRODUCT_VARIANTS (Đủ 3 trạng thái kho: IN_STOCK > 5, LOW_STOCK 1..5, OUT_OF_STOCK = 0)
-- =========================================================================
INSERT INTO product_variants (
    id, product_id, variant_name, sku, price, weight_gram, quantity_in_stock, image_url, image_public_id,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
-- prod-01: Bàn phím cơ
(
    'pv-01', 'prod-01', 'Red Switch - Đen', 'SKU-K2PRO-RED-BLK',
    1850000.00, 950, 50,
    'https://placehold.co/600x600/png?text=K2+Red+Black', NULL,
    0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
),
(
    'pv-02', 'prod-01', 'Brown Switch - Trắng', 'SKU-K2PRO-BRN-WHT',
    1890000.00, 950, 3, -- LOW_STOCK (<= 5): test badge "Sắp hết" & Pessimistic Lock
    'https://placehold.co/600x600/png?text=K2+Brown+White', NULL,
    0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
),
-- prod-02: Chuột không dây
(
    'pv-03', 'prod-02', 'Màu Đen Graphite', 'SKU-MX3S-GRAPHITE',
    2150000.00, 141, 25,
    NULL, NULL, -- Cố tình để NULL để test fallback sang ảnh của Product
    0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
),
(
    'pv-04', 'prod-02', 'Màu Xám Nhạt Pale Gray', 'SKU-MX3S-PALEGRAY',
    2150000.00, 141, 0, -- OUT_OF_STOCK: test badge "Hết hàng" & available = false
    NULL, NULL,
    0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
),
-- prod-03: Tai nghe
(
    'pv-05', 'prod-03', 'Bản Đen Nhám', 'SKU-XM5-BLACK',
    6490000.00, 250, 15,
    'https://placehold.co/600x600/png?text=XM5+Black', NULL,
    0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
),
-- prod-04: Loa Bluetooth
(
    'pv-06', 'prod-04', 'Màu Đen Đồng Black & Brass', 'SKU-EMB2-BLKBRASS',
    3690000.00, 700, 4, -- LOW_STOCK
    'https://placehold.co/600x600/png?text=Emberton+Black', NULL,
    0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
);

-- =========================================================================
-- 6. CARTS (Giỏ hàng cho 2 khách hàng)
-- =========================================================================
INSERT INTO carts (
    id, user_id, deleted, created_at, updated_at, created_by, updated_by
) VALUES
      ('cart-01', 'user-cust-01', 0, NOW(), NOW(), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'),
      ('cart-02', 'user-cust-02', 0, NOW(), NOW(), 'khachhang2@ordertracking.vn', 'khachhang2@ordertracking.vn');

-- =========================================================================
-- 7. CART_ITEMS (Giỏ của user-cust-01 có đủ 3 trạng thái kho để test Preview & Checkout chọn lọc)
-- =========================================================================
INSERT INTO cart_items (
    id, cart_id, product_variant_id, quantity,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
      ('citem-01', 'cart-01', 'pv-01', 1, 0, NOW(), NOW(), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'), -- IN_STOCK (50)
      ('citem-02', 'cart-01', 'pv-02', 2, 0, NOW(), NOW(), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'), -- LOW_STOCK (3)
      ('citem-03', 'cart-01', 'pv-04', 1, 0, NOW(), NOW(), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'), -- OUT_OF_STOCK (0)
      ('citem-04', 'cart-02', 'pv-03', 1, 0, NOW(), NOW(), 'khachhang2@ordertracking.vn', 'khachhang2@ordertracking.vn'); -- IN_STOCK (25)

-- =========================================================================
-- 8. COUPONS (4 mã: % giảm giá, tiền cố định, freeship, và 1 mã đã hết hạn)
-- =========================================================================
INSERT INTO coupons (
    id, code, discount_type, coupon_category, discount_value, max_discount_amount,
    min_order_value, max_usage, used_count, start_at, expired_at, version,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
      (
          'cp-01', 'SALE10PT', 'PERCENT', 'DISCOUNT', 10.00, 300000.00,
          500000.00, 100, 1, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY), 0,
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      ),
      (
          'cp-02', 'GIAM100K', 'FIXED', 'DISCOUNT', 100000.00, NULL,
          1000000.00, 50, 0, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY), 0,
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      ),
      (
          'cp-03', 'FREESHIP20K', 'FIXED', 'FREESHIP', 20000.00, NULL,
          300000.00, 200, 1, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY), 0,
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      ),
      (
          'cp-04', 'EXPIRED50', 'PERCENT', 'DISCOUNT', 50.00, 500000.00,
          0.00, 10, 0, DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 0,
          0, NOW(), NOW(), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
      );

-- =========================================================================
-- 9. ORDERS (4 đơn hàng đại diện cho 4 kịch bản cốt lõi)
-- =========================================================================
INSERT INTO orders (
    id, order_code, user_id, discount_coupon_id, freeship_coupon_id,
    carrier_code, tracking_number, order_status,
    subtotal, discount_amount, shipping_fee, shipping_discount_amount, grand_total,
    recipient_name, recipient_phone, shipping_province_city, shipping_ward_commune, shipping_detail,
    note, estimated_delivery_date, payment_expired_at,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
-- ord-01: Đã giao thành công (DELIVERED), COD đã trả, dùng 2 coupon -> dùng test Review (oitem-02)
(
    'ord-01', 'ORD-20261210-DEMO01', 'user-cust-01', 'cp-01', 'cp-03',
    'GHTK', 'GHTK-20261210-TRK00001', 'DELIVERED',
    4000000.00, 300000.00, 30000.00, 20000.00, 3710000.00,
    'Nguyễn Minh Anh', '0987654321', 'Hà Nội', 'Phường Khương Đình', 'Số 141 Chiến Thắng, Thanh Xuân',
    'Giao giờ hành chính, gọi trước 15 phút', DATE_ADD(CURDATE(), INTERVAL 2 DAY), NULL,
    0, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY),
    'khachhang1@ordertracking.vn', 'shipper@ordertracking.vn'
),
-- ord-02: Chờ thanh toán ONLINE (AWAITING_PAYMENT, còn hạn 30 phút) -> dùng test VNPAY initiate / Timeout Job
(
    'ord-02', 'ORD-20261212-DEMO02', 'user-cust-01', NULL, NULL,
    'GHTK', 'GHTK-20261212-TRK00002', 'AWAITING_PAYMENT',
    1890000.00, 0.00, 25000.00, 0.00, 1915000.00,
    'Nguyễn Minh Anh', '0987654321', 'Hà Nội', 'Phường Khương Đình', 'Số 141 Chiến Thắng, Thanh Xuân',
    'Thanh toán qua cổng VNPAY Sandbox', DATE_ADD(CURDATE(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 30 MINUTE),
    0, NOW(), NOW(),
    'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'
),
-- ord-03: Chờ xác nhận COD (PENDING) -> dùng test Admin/Shipper State Machine hoặc khách hủy đơn
(
    'ord-03', 'ORD-20261212-DEMO03', 'user-cust-02', NULL, NULL,
    'GHTK', 'GHTK-20261212-TRK00003', 'PENDING',
    6490000.00, 0.00, 30000.00, 0.00, 6520000.00,
    'Lê Hoàng Nam', '0976543210', 'TP. Hồ Chí Minh', 'Phường Bến Nghé', 'Số 68 Nguyễn Huệ, Quận 1',
    'Bọc chống sốc kỹ giúp mình', DATE_ADD(CURDATE(), INTERVAL 3 DAY), NULL,
    0, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR),
    'khachhang2@ordertracking.vn', 'khachhang2@ordertracking.vn'
),
-- ord-04: Đã giao thành công (DELIVERED), Online PAID -> đang có phiếu hoàn trả ret-01
(
    'ord-04', 'ORD-20261209-DEMO04', 'user-cust-02', NULL, NULL,
    'GHTK', 'GHTK-20261209-TRK00004', 'DELIVERED',
    3690000.00, 0.00, 35000.00, 0.00, 3725000.00,
    'Lê Hoàng Nam', '0976543210', 'TP. Hồ Chí Minh', 'Phường Bến Nghé', 'Số 68 Nguyễn Huệ, Quận 1',
    NULL, DATE_SUB(CURDATE(), INTERVAL 1 DAY), NULL,
    0, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY),
    'khachhang2@ordertracking.vn', 'shipper@ordertracking.vn'
);

-- =========================================================================
-- 10. ORDER_ITEMS (5 dòng sản phẩm snapshot khớp chính xác subtotal của 4 đơn)
-- =========================================================================
INSERT INTO order_items (
    id, order_id, product_variant_id, product_name, variant_name, sku, image_url,
    quantity, unit_price, subtotal,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
-- Thuộc ord-01 (1,850,000 + 2,150,000 = 4,000,000)
(
    'oitem-01', 'ord-01', 'pv-01', 'Bàn phím cơ Keychron K2 Pro', 'Red Switch - Đen', 'SKU-K2PRO-RED-BLK',
    'https://placehold.co/600x600/png?text=K2+Red+Black', 1, 1850000.00, 1850000.00,
    0, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'
),
(
    'oitem-02', 'ord-01', 'pv-03', 'Chuột không dây Logitech MX Master 3S', 'Màu Đen Graphite', 'SKU-MX3S-GRAPHITE',
    'https://placehold.co/600x600/png?text=MX+Master+3S', 1, 2150000.00, 2150000.00,
    0, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'
),
-- Thuộc ord-02 (1,890,000)
(
    'oitem-03', 'ord-02', 'pv-02', 'Bàn phím cơ Keychron K2 Pro', 'Brown Switch - Trắng', 'SKU-K2PRO-BRN-WHT',
    'https://placehold.co/600x600/png?text=K2+Brown+White', 1, 1890000.00, 1890000.00,
    0, NOW(), NOW(), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'
),
-- Thuộc ord-03 (6,490,000)
(
    'oitem-04', 'ord-03', 'pv-05', 'Tai nghe chống ồn Sony WH-1000XM5', 'Bản Đen Nhám', 'SKU-XM5-BLACK',
    'https://placehold.co/600x600/png?text=XM5+Black', 1, 6490000.00, 6490000.00,
    0, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), 'khachhang2@ordertracking.vn', 'khachhang2@ordertracking.vn'
),
-- Thuộc ord-04 (3,690,000)
(
    'oitem-05', 'ord-04', 'pv-06', 'Loa Bluetooth Marshall Emberton II', 'Màu Đen Đồng Black & Brass', 'SKU-EMB2-BLKBRASS',
    'https://placehold.co/600x600/png?text=Emberton+Black', 1, 3690000.00, 3690000.00,
    0, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 'khachhang2@ordertracking.vn', 'khachhang2@ordertracking.vn'
);

-- =========================================================================
-- 11. PAYMENTS (4 bản ghi thanh toán tương ứng 4 đơn hàng)
-- =========================================================================
INSERT INTO payments (
    id, order_id, provider_transaction_id, payment_provider, amount,
    payment_method, payment_status, paid_at, raw_webhook_payload,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
      (
          'pay-01', 'ord-01', NULL, NULL, 3710000.00,
          'COD', 'PAID', DATE_SUB(NOW(), INTERVAL 1 DAY), NULL,
          0, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 'khachhang1@ordertracking.vn', 'shipper@ordertracking.vn'
      ),
      (
          'pay-02', 'ord-02', NULL, 'VNPAY', 1915000.00,
          'ONLINE', 'PENDING', NULL, NULL,
          0, NOW(), NOW(), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'
      ),
      (
          'pay-03', 'ord-03', NULL, NULL, 6520000.00,
          'COD', 'UNPAID', NULL, NULL,
          0, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), 'khachhang2@ordertracking.vn', 'khachhang2@ordertracking.vn'
      ),
      (
          'pay-04', 'ord-04', 'VNP-20261209-998877', 'VNPAY', 3725000.00,
          'ONLINE', 'PAID', DATE_SUB(NOW(), INTERVAL 4 DAY), '{"vnp_ResponseCode":"00","vnp_TransactionStatus":"00"}',
          0, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 'khachhang2@ordertracking.vn', 'SYSTEM'
      );

-- =========================================================================
-- 12. TRACKING_LOGS (Timeline đầy đủ 5 bước cho ord-01 + log khởi tạo các đơn khác)
-- =========================================================================
INSERT INTO tracking_logs (
    id, order_id, actor_id, old_status, new_status, location, description,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
-- Timeline đầy đủ của ord-01
(
    'tlog-01', 'ord-01', 'user-cust-01', NULL, 'PENDING', 'Hệ thống',
    'Đơn hàng COD đã được tiếp nhận và đang chờ xác nhận',
    0, DATE_SUB(NOW(), INTERVAL 72 HOUR), DATE_SUB(NOW(), INTERVAL 72 HOUR), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'
),
(
    'tlog-02', 'ord-01', 'user-admin-01', 'PENDING', 'CONFIRMED', 'Kho Hà Nội',
    'Kho đã xác nhận đơn hàng',
    0, DATE_SUB(NOW(), INTERVAL 68 HOUR), DATE_SUB(NOW(), INTERVAL 68 HOUR), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
),
(
    'tlog-03', 'ord-01', 'user-admin-01', 'CONFIRMED', 'PICKING', 'Kho Hà Nội',
    'Nhân viên kho đang lấy hàng và đóng gói',
    0, DATE_SUB(NOW(), INTERVAL 60 HOUR), DATE_SUB(NOW(), INTERVAL 60 HOUR), 'admin@ordertracking.vn', 'admin@ordertracking.vn'
),
(
    'tlog-04', 'ord-01', 'user-shipper-01', 'PICKING', 'SHIPPING', 'Bưu cục Thanh Xuân',
    'Shipper đã lấy hàng và đang trên đường giao đến bạn',
    0, DATE_SUB(NOW(), INTERVAL 36 HOUR), DATE_SUB(NOW(), INTERVAL 36 HOUR), 'shipper@ordertracking.vn', 'shipper@ordertracking.vn'
),
(
    'tlog-05', 'ord-01', 'user-shipper-01', 'SHIPPING', 'DELIVERED', 'Phường Khương Đình, Hà Nội',
    'Đơn hàng đã được giao thành công và thu hộ COD đầy đủ',
    0, DATE_SUB(NOW(), INTERVAL 24 HOUR), DATE_SUB(NOW(), INTERVAL 24 HOUR), 'shipper@ordertracking.vn', 'shipper@ordertracking.vn'
),
-- Log của ord-02, ord-03, ord-04
(
    'tlog-06', 'ord-02', 'user-cust-01', NULL, 'AWAITING_PAYMENT', 'Hệ thống',
    'Đơn hàng đã được tạo, đang chờ thanh toán trực tuyến qua VNPAY',
    0, NOW(), NOW(), 'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'
),
(
    'tlog-07', 'ord-03', 'user-cust-02', NULL, 'PENDING', 'Hệ thống',
    'Đơn hàng COD đã được tiếp nhận và đang chờ xác nhận',
    0, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), 'khachhang2@ordertracking.vn', 'khachhang2@ordertracking.vn'
),
(
    'tlog-08', 'ord-04', 'user-shipper-01', 'SHIPPING', 'DELIVERED', 'Quận 1, TP. Hồ Chí Minh',
    'Đơn hàng đã được giao thành công',
    0, DATE_SUB(NOW(), INTERVAL 24 HOUR), DATE_SUB(NOW(), INTERVAL 24 HOUR), 'shipper@ordertracking.vn', 'shipper@ordertracking.vn'
);

-- =========================================================================
-- 13. NOTIFICATIONS (Đặt trạng thái SENT để Job SMTP không gửi spam tới email ảo)
-- =========================================================================
INSERT INTO notifications (
    id, order_id, user_id, recipient, notification_type, title, content,
    notification_status, retry_count, scheduled_at, sent_at, error_message,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
      (
          'noti-01', 'ord-01', 'user-cust-01', 'khachhang1@ordertracking.vn', 'ORDER_STATUS',
          '[Order Tracking] Cập nhật đơn hàng ORD-20261210-DEMO01 - DELIVERED',
          'Xin chào Nguyễn Minh Anh, đơn hàng ORD-20261210-DEMO01 đã được giao thành công.',
          'SENT', 0, DATE_SUB(NOW(), INTERVAL 24 HOUR), DATE_SUB(NOW(), INTERVAL 24 HOUR), NULL,
          0, DATE_SUB(NOW(), INTERVAL 24 HOUR), DATE_SUB(NOW(), INTERVAL 24 HOUR), 'SYSTEM', 'SYSTEM'
      ),
      (
          'noti-02', 'ord-03', 'user-cust-02', 'khachhang2@ordertracking.vn', 'ORDER_STATUS',
          '[Order Tracking] Cập nhật đơn hàng ORD-20261212-DEMO03 - PENDING',
          'Xin chào Lê Hoàng Nam, đơn hàng COD ORD-20261212-DEMO03 đã được tiếp nhận.',
          'SENT', 0, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), NULL,
          0, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), 'SYSTEM', 'SYSTEM'
      );

-- =========================================================================
-- 14. REVIEWS (Đã đánh giá oitem-01; để trống oitem-02 để test tạo Review mới)
-- =========================================================================
INSERT INTO reviews (
    id, product_id, order_item_id, user_id, rating, comment,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
    (
        'rev-01', 'prod-01', 'oitem-01', 'user-cust-01', 5,
        'Bàn phím gõ cực êm, kết nối Bluetooth ổn định trên Ubuntu, đóng gói rất cẩn thận.',
        0, DATE_SUB(NOW(), INTERVAL 12 HOUR), DATE_SUB(NOW(), INTERVAL 12 HOUR),
        'khachhang1@ordertracking.vn', 'khachhang1@ordertracking.vn'
    );

-- =========================================================================
-- 15. RETURNS (Phiếu hoàn trả ở trạng thái REQUESTED cho ord-04)
-- Lưu ý: đối chiếu giá trị cột reason ('DAMAGED') với Enum ReturnReason của bạn
-- =========================================================================
INSERT INTO returns (
    id, order_id, user_id, reason, origin_type, status, refund_amount, notes,
    deleted, created_at, updated_at, created_by, updated_by
) VALUES
    (
        'ret-01', 'ord-04', 'user-cust-02', 'DAMAGED', 'CUSTOMER', 'REQUESTED',
        3690000.00, 'Loa bị rè khi mở âm lượng trên 70%, đề nghị hoàn trả hàng.',
        0, DATE_SUB(NOW(), INTERVAL 6 HOUR), DATE_SUB(NOW(), INTERVAL 6 HOUR),
        'khachhang2@ordertracking.vn', 'khachhang2@ordertracking.vn'
    );

COMMIT;