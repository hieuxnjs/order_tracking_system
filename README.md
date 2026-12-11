# 📦 Order Tracking System — Backend API

Hệ thống Backend quản lý đơn hàng và theo dõi hành trình vận đơn thương mại điện tử (E-Commerce Order & Tracking
Management System), được xây dựng bằng **Java 21** và **Spring Boot 3.5.9**.

Dự án tập trung giải quyết các bài toán thực tế của hệ thống thương mại điện tử: kiểm soát tranh chấp tồn kho và mã giảm
giá dưới tải đồng thời, máy trạng thái vận đơn phân quyền theo vai trò, xử lý tác vụ nền (Outbox Email & tự hủy đơn quá
hạn), tích hợp cổng thanh toán **VNPAY Sandbox**, lưu trữ ảnh **Cloudinary** và xuất báo cáo lớn dạng **Batch
Streaming** với **Alibaba EasyExcel**.

---

## 🚀 Công nghệ sử dụng (Tech Stack)

| Nhóm                      | Công nghệ / Thư viện                  | Phiên bản / Ghi chú                                           |
|:--------------------------|:--------------------------------------|:--------------------------------------------------------------|
| **Core**                  | Java, Spring Boot                     | Java 21, Spring Boot 3.5.9                                    |
| **Database & ORM**        | MySQL, Spring Data JPA, Hibernate     | MySQL 8.0, Hibernate 6.6 (`open-in-view: false`)              |
| **Security**              | Spring Security                       | HTTP Basic Auth, BCrypt, RBAC (`@EnableMethodSecurity`)       |
| **Concurrency**           | JPA Locking, Spring Retry, Spring AOP | Pessimistic Lock (`FOR UPDATE`), Optimistic Lock (`@Version`) |
| **Mapping & Boilerplate** | MapStruct, Lombok                     | MapStruct 1.6.3, Lombok 1.18.42                               |
| **Background Jobs**       | Spring Scheduling, Spring Mail        | Gmail SMTP Outbox Pattern, Auto-Cancel Timeout Job            |
| **Reporting**             | Alibaba EasyExcel                     | EasyExcel 4.0.3 (Batch Streaming chống OOM)                   |
| **Third-Party Services**  | Cloudinary, VNPAY Sandbox             | Upload/Xóa ảnh tự động, Ký xác thực HMAC-SHA512               |
| **API Documentation**     | SpringDoc OpenAPI (Swagger UI)        | SpringDoc 2.8.17                                              |

---

## ✨ Điểm nhấn kỹ thuật (Technical Highlights)

### 1. Kiểm soát đồng thời (Concurrency Control)

* **Pessimistic Locking chống Overselling & Deadlock:** Khi đặt hàng (`createOrder`), điều chỉnh kho (`adjustStock`)
  hoặc hoàn kho (`InventoryHelper.restoreStockForOrder`), toàn bộ danh sách `productVariantId` được sắp xếp tăng dần
  (`ORDER BY pv.id ASC`) và khóa ghi mức dòng bằng `SELECT ... FOR UPDATE`.
* **Optimistic Locking + Spring Retry trên Mã giảm giá:** Bảng `coupons` sử dụng cột `@Version` kết hợp `@Retryable`
  (tối đa 3 lần, exponential backoff) trong transaction `REQUIRES_NEW` để tránh mất lượt dùng khi nhiều người săn mã
  cùng lúc, kèm cơ chế bù trừ (`releaseCouponUsageWithRetry`) nếu luồng tạo đơn thất bại.

### 2. Tối ưu truy vấn & Triệt tiêu N+1 Query

* Tắt `spring.jpa.open-in-view: false` để kiểm soát chặt vòng đời Hibernate Session.
* Sử dụng `JOIN FETCH` / `LEFT JOIN FETCH`, truy vấn theo lô (`WHERE id IN (...)`) cho danh sách biến thể/thanh toán và
  lọc động bằng **JPA Specification** (`ProductSpecification`, `OrderSpecification`, `PaymentSpecification`).

### 3. Máy trạng thái (State Machine) & Phân quyền (RBAC)

* **3 vai trò hệ thống:** `ADMIN`, `SHIPPER`, `USER`.
* **Vòng đời đơn hàng (`OrderStatus`):**
  ```text
  [ONLINE] AWAITING_PAYMENT ──(Webhook Paid)──► PENDING
                                                   │
  [COD]    ───────────────────────────────────────►│
                                                   ▼
                                               CONFIRMED ──► PICKING ──► SHIPPING ──► DELIVERED
                                                   │                        │
                                           (Hủy trước giao)             (Giao lỗi)
                                                   ▼                        ▼
                                               CANCELLED                  FAILED ──► REATTEMPT
                                                                            │
                                                                            ▼
                                                                        RETURNING ──► RETURNED
  ```
* **Vòng đời hoàn trả (`ReturnStatus`):** `REQUESTED` → `IN_TRANSIT` → `WAREHOUSE_RECEIVED` → `RESTOCKED` → `REFUNDED`
  (có kiểm tra chống hoàn kho 2 lần).
* Mọi chuyển đổi trạng thái đều nguyên tử trong cùng `@Transactional`: kiểm tra luật chuyển + kiểm tra vai trò → cập
  nhật đơn → tự động ghi `TrackingLog` → đẩy thông báo vào bảng hàng đợi `notifications`.

### 4. Giỏ hàng thông minh & Thanh toán chọn lọc

* Hiển thị trạng thái kho theo thời gian thực (`IN_STOCK`, `LOW_STOCK`, `OUT_OF_STOCK`) và cờ `available` theo số lượng
  khách chọn.
* Xử lý tái sử dụng bản ghi khi xóa mềm kết hợp ràng buộc `UNIQUE (cart_id, product_variant_id)` tránh lỗi
  `Duplicate entry`.
* Hỗ trợ **Stateless Checkout Preview** (`POST /api/v1/cart/checkout-preview`) cho các `cartItemIds` được chọn, tự gợi ý
  hãng vận chuyển rẻ nhất và chỉ xóa mềm đúng các sản phẩm đã mua sau khi đặt hàng thành công.

### 5. Tác vụ nền (Spring Scheduling)

* **Email Outbox Scheduler (`NotificationScheduler` & `NotificationProcessor`):** Chạy mỗi 15 giây theo mô hình 3 pha
  (Chiếm `PROCESSING` trong TX ngắn → Gửi Gmail SMTP ngoài TX để không giữ kết nối HikariCP → Chốt `SENT` hoặc backoff
  retry 2/4/6 phút; tự khôi phục bản ghi treo quá 10 phút).
* **Order Timeout Scheduler (`OrderTimeoutScheduler` & `OrderTimeoutProcessor`):** Chạy mỗi 60 giây, tự động hủy các đơn
  `ONLINE` quá hạn thanh toán 15 phút, hoàn tồn kho, hoàn lượt Coupon, ghi `TrackingLog` hệ thống và gửi email thông
  báo.

### 6. Xuất báo cáo Excel hiệu năng cao (EasyExcel Streaming)

* Phân trang truy vấn theo lô `500` bản ghi (`app.export.batch-size`), ghi trực tiếp qua `ExcelWriter` ra
  `HttpServletResponse` và giải phóng Hibernate First-Level Cache bằng `entityManager.clear()` sau mỗi lô nhằm giữ mức
  tiêu thụ RAM ổn định, tránh `OutOfMemoryError`.

---

## 🗄️ Kiến trúc cơ sở dữ liệu (15 bảng)

Toàn bộ các bảng đều kế thừa `BaseEntity` với khóa chính UUID (`VARCHAR(36)`), xóa mềm (`deleted`) và JPA Auditing
(`created_at`, `updated_at`, `created_by`, `updated_by`).

| Nhóm nghiệp vụ            | Danh sách bảng                                         |
|:--------------------------|:-------------------------------------------------------|
| **Người dùng & Địa chỉ**  | `users`, `addresses`                                   |
| **Danh mục & Sản phẩm**   | `categories`, `products`, `product_variants`           |
| **Giỏ hàng & Khuyến mãi** | `carts`, `cart_items`, `coupons`                       |
| **Đơn hàng & Thanh toán** | `orders`, `order_items`, `payments`                    |
| **Vận đơn & Hậu mãi**     | `tracking_logs`, `notifications`, `reviews`, `returns` |

---

## 📁 Cấu trúc thư mục dự án

```text
src/main/java/com/hieu/order_tracking_system/
├── component/          # InventoryHelper (Pessimistic restock), VnPayHelper (HMAC-SHA512)
├── config/             # SecurityConfig, CloudinaryConfig, VnPayConfig, OpenApiConfig, JpaAuditingConfig
├── controller/         # 12 REST Controllers (/api/v1/*)
├── dto/
│   ├── excel/          # OrderExcelDto, ProductExcelDto (Alibaba EasyExcel)
│   ├── request/        # Request DTOs với Jakarta Bean Validation
│   └── response/       # BaseResponse, PageResponse và các Response DTOs
├── entity/             # 15 JPA Entities + BaseEntity
├── enums/              # OrderStatus, ReturnStatus, StockStatus, CarrierCode, PaymentMethod, Role...
├── exception/          # ApplicationException, ErrorCode, GlobalExceptionHandler
├── mapper/             # MapStruct Mappers + BaseMapperConfig
├── repository/         # 15 Spring Data JPA Repositories
├── scheduler/          # NotificationScheduler/Processor, OrderTimeoutScheduler/Processor
├── security/           # CustomUserDetailsService, UserPrincipal, SecurityUtils, Auth Handlers
└── service/
    ├── impl/           # Business Logic Implementations
    └── specification/  # ProductSpecification, OrderSpecification, PaymentSpecification
```

---

## 📡 Danh sách nhóm API chính

Tài liệu chi tiết từng endpoint và schema JSON có sẵn trên Swagger UI sau khi khởi chạy ứng dụng.

| Module               | Base Path                       | Chức năng chính                                                                                            |
|:---------------------|:--------------------------------|:-----------------------------------------------------------------------------------------------------------|
| **Auth**             | `/api/v1/auth`                  | Đăng ký, xem/sửa hồ sơ, đổi mật khẩu, quên mật khẩu (Email), upload ảnh đại diện                           |
| **Address**          | `/api/v1/addresses`             | Quản lý sổ địa chỉ, tự động đồng bộ và đôn địa chỉ mặc định                                                |
| **Category**         | `/api/v1/categories`            | Danh mục phẳng & cây danh mục đa cấp (`/tree`), chống vòng lặp cha-con, ảnh Cloudinary                     |
| **Product**          | `/api/v1/products`              | Tìm kiếm & lọc động (`keyword`, `categoryId`, `minPrice`, `maxPrice`, `inStockOnly`), CRUD, ảnh Cloudinary |
| **Product Variant**  | `/api/v1/products/.../variants` | Quản lý biến thể SKU, nhập/xuất tồn kho (`PATCH .../stock` với Pessimistic Lock), ảnh riêng                |
| **Cart**             | `/api/v1/cart`                  | Xem giỏ (kèm trạng thái kho), thêm/sửa/xóa món, xem trước thanh toán chọn lọc (`/checkout-preview`)        |
| **Coupon**           | `/api/v1/coupons`               | Quản lý mã `DISCOUNT`/`FREESHIP`, xem mã khả dụng (`/available`), kiểm tra điều kiện (`/check`)            |
| **Order & Tracking** | `/api/v1/orders`                | Đặt hàng, lịch sử đơn, lọc động, tra cứu vận đơn (`/tracking/{trackingNumber}`), State Machine, hủy đơn    |
| **Payment**          | `/api/v1/payments`              | Khởi tạo link VNPAY (`/initiate`), xác thực `/webhook/vnpay-return`, Webhook, xác nhận COD, hoàn tiền      |
| **Review**           | `/api/v1/reviews`               | Đánh giá sản phẩm sau khi `DELIVERED` (chống trùng theo `orderItemId`), thống kê điểm sao (`/summary`)     |
| **Return**           | `/api/v1/returns`               | Tạo yêu cầu hoàn trả (`CUSTOMER`/`CARRIER`), cập nhật trạng thái hoàn hàng, hoàn kho & hoàn tiền           |
| **Export**           | `/api/v1/exports`               | `[ADMIN]` Xuất báo cáo đơn hàng (`/orders`) và sản phẩm SKU (`/products`) ra file `.xlsx`                  |

---

## ⚙️ Hướng dẫn cài đặt & Chạy dự án (Local Setup)

### 1. Yêu cầu môi trường

* **JDK 21** trở lên
* **Maven 3.9+** (hoặc sử dụng Maven Wrapper `./mvnw`)
* **MySQL Server 8.0+**
* Tài khoản **Cloudinary** (miễn phí), **VNPAY Sandbox** và **Gmail App Password** (để test gửi mail thật)

### 2. Khởi tạo cơ sở dữ liệu

Tạo database trên MySQL:

```sql
CREATE DATABASE order_tracking_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Chạy script khởi tạo bảng (DDL) và script dữ liệu mẫu (nếu cần test nhanh).

### 3. Cấu hình biến bí mật (`application-local.yml`)

Tạo file `src/main/resources/application-local.yml` *(đã được đưa vào `.gitignore` để không lộ khóa lên Git)*:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/order_tracking_system?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true
    username: root
    password: "your_mysql_password"

  mail:
    username: "your_email@gmail.com"
    password: "your_16_char_gmail_app_password"

cloudinary:
  cloud-name: "your_cloudinary_cloud_name"
  api-key: "your_cloudinary_api_key"
  api-secret: "your_cloudinary_api_secret"

vnpay:
  pay-url: [ https://sandbox.vnpayment.vn/paymentv2/vpcpay.html ](https://sandbox.vnpayment.vn/paymentv2/vpcpay.html)
  tmn-code: "your_vnpay_tmn_code"
  hash-secret: "your_vnpay_hash_secret"
  return-url: "http://localhost:8080/api/v1/payments/webhook/vnpay-return"
```

### 4. Lưu ý quan trọng khi chạy trên IntelliJ IDEA

Bật **Annotation Processing** để Lombok và MapStruct tự sinh mã nguồn:

* `Settings` → `Build, Execution, Deployment` → `Compiler` → `Annotation Processors` → tích chọn **Enable annotation
  processing**.
* Trong `Run/Debug Configurations` của `OrderTrackingSystemApplication`, đặt **Active profiles** là `local`.

### 5. Build và Khởi chạy bằng Terminal

```bash
# Biên dịch sạch và sinh mã MapStruct
./mvnw clean compile

# Khởi chạy ứng dụng với profile local
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

---

## 🧪 Truy cập Swagger UI & Thông tin kiểm thử

Sau khi khởi động thành công trên cổng `8080`:

* **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
* **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

### Tài khoản mẫu (nếu đã nạp SQL Seed Data)

Mật khẩu chung cho tất cả tài khoản là **`password`** (xác thực qua nút **Authorize** - Basic Auth trên Swagger UI):

| Vai trò   | Email                         | Mật khẩu   |
|:----------|:------------------------------|:-----------|
| `ADMIN`   | `admin@ordertracking.vn`      | `password` |
| `SHIPPER` | `shipper@ordertracking.vn`    | `password` |
| `USER`    | `khachhang1@ordertracking.vn` | `password` |
| `USER`    | `khachhang2@ordertracking.vn` | `password` |

### Thẻ ngân hàng test trên VNPAY Sandbox

* **Ngân hàng:** `NCB`
* **Số thẻ:** `9704198526191432198`
* **Tên chủ thẻ:** `NGUYEN VAN A`
* **Ngày phát hành:** `07/15`
* **Mã OTP:** `123456`

---

## 📝 Quy ước phản hồi chuẩn (Standard API Response)

Tất cả các endpoint REST (ngoại trừ endpoint stream file Excel) đều trả về cấu trúc đồng nhất `BaseResponse<T>`:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "Đặt hàng thành công",
  "data": {
    "success": true,
    "code": "SUCCESS",
    "message": "Đặt hàng thành công",
    "data": {
      "id": "ord-01",
      "orderCode": "ORD-20261212-DEMO01"
    },
    "timestamp": "2026-12-12T02:30:00"
  },
  "timestamp": "2026-12-12T02:30:00"
}
```