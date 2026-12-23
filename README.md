# ShopApp Backend

Backend của hệ thống thương mại điện tử **ShopApp**, được xây dựng bằng Spring Boot và cung cấp REST API, xác thực JWT/OAuth2, quản lý sản phẩm, danh mục, giỏ hàng, đơn hàng, thanh toán VietQR, thông báo và WebSocket real-time.

Backend sử dụng MySQL để lưu trữ dữ liệu và được frontend trong repository `web-intern-frontend` gọi tại mặc định:

```text
http://localhost:8080
```

## Tính năng

- Đăng ký và đăng nhập bằng username/password.
- Phát hành và kiểm tra JWT.
- Đăng nhập OAuth2 với Google và Facebook.
- Quản lý người dùng và địa chỉ giao hàng.
- CRUD danh mục.
- CRUD sản phẩm.
- Upload và xóa ảnh sản phẩm qua Cloudinary.
- Tìm kiếm, lọc và phân trang sản phẩm.
- Quản lý giỏ hàng.
- Tạo và tra cứu đơn hàng.
- Cập nhật trạng thái đơn hàng theo role admin.
- Thanh toán bằng chuyển khoản/VietQR.
- Nhận webhook thanh toán từ SePay.
- Gửi email và email reset password.
- Thông báo cho người dùng.
- WebSocket cập nhật trạng thái đơn hàng real-time.
- Chat cho người dùng và khu vực quản trị.
- Đánh giá sản phẩm.
- Thống kê hoạt động và đơn hàng.
- Swagger/OpenAPI.

## Công nghệ sử dụng

- Java 17
- Spring Boot `3.5.0`
- Spring Web
- Spring Data JPA
- MySQL Connector/J
- Spring Security
- OAuth2 Client và Resource Server
- JWT HS512
- Spring WebSocket
- Spring Mail
- Spring Validation
- Springdoc OpenAPI
- Cloudinary
- Lombok
- MapStruct
- Maven Wrapper

## Kiến trúc source code

```text
demo/
├── pom.xml                         # Maven dependencies và build config
├── mvnw                            # Maven Wrapper cho Linux/macOS
├── mvnw.cmd                        # Maven Wrapper cho Windows
└── src/
    ├── main/
    │   ├── java/com/example/demo/
    │   │   ├── DemoApplication.java
    │   │   ├── config/              # CORS, WebSocket và cấu hình kỹ thuật
    │   │   ├── configuration/      # Spring Security, OAuth2, JWT
    │   │   ├── controller/         # REST API controllers
    │   │   ├── dto/
    │   │   │   ├── request/         # Request DTO
    │   │   │   └── response/        # Response DTO
    │   │   ├── entity/              # JPA entities
    │   │   ├── enums/               # Role, status, payment enum
    │   │   ├── exception/            # Xử lý exception
    │   │   ├── mapper/              # MapStruct mapper
    │   │   ├── repository/          # Spring Data repositories
    │   │   ├── scheduler/            # Tác vụ định kỳ
    │   │   └── service/              # Business logic
    │   └── resources/
    │       └── application.yaml     # Cấu hình database, JWT, OAuth2...
    └── test/                        # Unit/integration tests
```

## Kiến trúc xử lý request

```text
HTTP request
    │
    ▼
Spring Security filter
    │
    ├── Public endpoint
    └── JWT/OAuth2 validation
    │
    ▼
Controller
    │
    ▼
Service
    │
    ▼
Repository / External service
    │
    ├── MySQL via JPA
    ├── Cloudinary
    ├── SMTP
    ├── VietQR / SePay
    └── WebSocket
    │
    ▼
ApiResponse / ResponseEntity
```

## Entry point

`DemoApplication.java` là entry point của ứng dụng:

```java
@SpringBootApplication
@EnableScheduling
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

`@EnableScheduling` cho phép chạy các tác vụ định kỳ trong package `scheduler`.

## Các controller chính

| Controller | Chức năng |
|---|---|
| `AuthenticationController` | Login, introspect JWT, OAuth2 success |
| `UserController` | Tạo và quản lý user, thông tin cá nhân |
| `UserAddressController` | Địa chỉ giao hàng |
| `ProductController` | CRUD, tìm kiếm, phân trang sản phẩm |
| `DanhmucController` | CRUD danh mục |
| `CartController` | Thêm, sửa, xóa và đọc giỏ hàng |
| `OrderController` | Tạo đơn, lịch sử đơn, QR, trạng thái đơn |
| `ReviewController` | Kiểm tra và tạo đánh giá |
| `NotificationController` | Lấy và cập nhật thông báo |
| `ChatController` | Chat user/admin |
| `SePayWebhookController` | Nhận sự kiện giao dịch từ SePay |
| `StatisticsController` | Thống kê dữ liệu |
| `ForgotPasswordController` | Quên và reset mật khẩu |

## Flow xác thực

### Login bằng username/password

1. Frontend gửi:

   ```http
   POST /auth/token
   ```

2. `AuthenticationController` gọi `AuthenticationService.authenticate()`.
3. Backend tìm user bằng username.
4. Mật khẩu được kiểm tra bằng BCrypt.
5. Backend tạo JWT HS512 với các claim:
   - `sub`: username.
   - `scope`: role của user.
   - `iss`: issuer.
   - `iat`: thời gian phát hành.
   - `exp`: thời gian hết hạn.
6. Frontend lưu token vào `localStorage`.
7. Các request tiếp theo gửi token trong header:

   ```http
   Authorization: Bearer <token>
   ```

### Introspect token

```http
POST /auth/introspect
```

Backend kiểm tra chữ ký token và thời gian hết hạn trước khi trả về trạng thái hợp lệ.

### OAuth2

Backend hỗ trợ OAuth2 client cho Google và Facebook. Sau khi OAuth2 thành công, backend chuyển hướng về `oauth2-callback.html` kèm mã dùng một lần có hạn 1 phút; frontend đổi mã này lấy JWT qua `GET /auth/oauth2/success?code=...`.

## Phân quyền

`SecurityConfig` chia endpoint thành các nhóm:

- Public: login, register, introspect, product, danh mục, Swagger và OAuth2.
- Authenticated: cart, order, user profile, notification, chat.
- Admin-only: tạo/sửa/xóa sản phẩm, tạo/sửa/xóa danh mục và các API quản trị.

Role được lấy từ claim `scope` và ánh xạ thành authority với prefix `ROLE_`.

Mật khẩu được mã hóa bằng:

```java
new BCryptPasswordEncoder(10)
```

## Flow sản phẩm

`ProductController` cung cấp các nhóm API:

```text
GET    /api/products
GET    /api/products/{id}
GET    /api/products/search?keyword=...
GET    /api/products/paginated
GET    /api/products/paginated/search
GET    /api/products/detail/{id}
POST   /api/products/createProduct       # ADMIN
PUT    /api/products/updateProduct/{id}  # ADMIN
DELETE /api/products/deleteProduct/{id}  # ADMIN
```

Khi tạo hoặc cập nhật sản phẩm:

1. Controller nhận multipart form.
2. Kiểm tra loại và kích thước ảnh.
3. Upload ảnh lên Cloudinary nếu có ảnh mới.
4. Tạo `ProductRequest`.
5. `ProductService` lưu product vào MySQL.
6. Khi cập nhật ảnh, ảnh cũ có thể bị xóa khỏi Cloudinary.

Entity `Product` liên kết với `Danhmuc` bằng quan hệ `ManyToOne`.

## Flow giỏ hàng

Các thành phần chính:

- `Cart`
- `CartItem`
- `CartController`
- `CartService`
- `CartRepository`
- `CartItemRepository`

Frontend gọi các endpoint như:

```text
GET    /api/cart
POST   /api/cart/add
PUT    /api/cart/items/{id}
DELETE /api/cart/items/{id}
```

Backend kiểm tra user từ Security Context và bảo đảm cart item thuộc đúng user trước khi thao tác.

## Flow tạo đơn hàng

API chính:

```http
POST /api/orders
```

Request gồm danh sách cart item, địa chỉ giao hàng và ghi chú.

`OrderService.createOrder()` thực hiện:

1. Lấy username từ `SecurityContextHolder`.
2. Tìm user trong database.
3. Tìm địa chỉ giao hàng.
4. Kiểm tra địa chỉ thuộc về user hiện tại.
5. Tải các cart item được chọn.
6. Kiểm tra tất cả cart item thuộc user.
7. Tính tổng tiền và tổng số lượng.
8. Sinh mã đơn hàng dạng `ORDyyyyMMddHHmmss`.
9. Tạo `Order` với trạng thái ban đầu:

   ```text
   paymentStatus: PENDING
   paymentMethod: BANK_TRANSFER
   status: PENDING
   ```

10. Tạo các `OrderItem` tương ứng.
11. Xóa các cart item đã đặt.
12. Lưu notification cho người dùng.
13. Gửi sự kiện tới `/topic/admin/orders`.
14. Trả về `OrderResponse`.

Các API order chính:

```text
POST /api/orders
GET  /api/orders
GET  /api/orders/{orderCode}
GET  /api/orders/{orderCode}/qr
GET  /api/orders/search
GET  /api/orders/admin/all
GET  /api/orders/admin/search
PUT  /api/orders/admin/{orderCode}/status
```

## Flow trạng thái đơn hàng

Các trạng thái chính:

```text
PENDING
   │
   ▼
CONFIRMED
   │
   ▼
PREPARING
   │
   ▼
SHIPPING
   │
   ▼
DELIVERED
```

Đơn hàng có thể chuyển sang:

```text
CANCELLED
```

Khi admin cập nhật trạng thái:

1. `OrderService.updateOrderStatus()` tìm đơn hàng.
2. Cập nhật status và timestamp tương ứng.
3. Lưu `cancelReason` nếu hủy đơn.
4. Tạo notification cho user.
5. Gửi payload qua topic:

   ```text
   /topic/user/{username}/orders
   ```

6. Frontend cập nhật giao diện và hiển thị thông báo.

## Flow thanh toán VietQR và SePay

### Tạo QR

```http
GET /api/orders/{orderCode}/qr
```

`VietQRService` tạo thông tin QR dựa trên:

- Ngân hàng.
- Số tài khoản.
- Tên tài khoản.
- Số tiền.
- Nội dung chuyển khoản.

Frontend hiển thị QR tại `payment.html` và theo dõi trạng thái qua WebSocket.

### Webhook SePay

Khi SePay gửi giao dịch tới webhook:

1. `SePayWebhookController` nhận payload.
2. `SePayWebhookService` phân tích nội dung giao dịch.
3. Xác định order theo mã đơn hàng.
4. Gọi `OrderService.markOrderAsPaid()`.
5. Cập nhật:
   - `paymentStatus = PAID`.
   - `bankTransactionId`.
   - `paidAt`.
6. Nếu đơn đang `PENDING`, tự động chuyển sang `CONFIRMED`.
7. Gửi notification cho user.
8. Gửi sự kiện tới user và admin qua WebSocket.

## WebSocket và thông báo

Backend sử dụng Spring WebSocket/STOMP.

Các topic tiêu biểu:

```text
/topic/user/{username}/orders
/topic/admin/orders
```

WebSocket được sử dụng để:

- Thông báo đơn hàng mới cho admin.
- Cập nhật trạng thái đơn hàng cho user.
- Báo thanh toán thành công.
- Cập nhật giao diện mà không cần reload trang.

## Entity chính

```text
User
├── UserAddress
├── Cart
│   └── CartItem
├── Order
│   └── OrderItem
├── Review
├── Notification
└── PasswordResetToken

Product
└── Danhmuc
```

Một số entity quan trọng:

- `User` — tài khoản, mật khẩu, role và thông tin người dùng.
- `Product` — tên, mô tả, ảnh, giá, trạng thái và danh mục.
- `Danhmuc` — danh mục sản phẩm.
- `Cart`/`CartItem` — giỏ hàng của người dùng.
- `Order`/`OrderItem` — đơn hàng và sản phẩm trong đơn.
- `Review` — đánh giá sản phẩm.
- `Notification` — thông báo hệ thống.
- `PasswordResetToken` — token reset password.

## Cấu hình database và môi trường

File cấu hình:

```text
demo/src/main/resources/application.yaml
```

Cấu hình hiện tại dùng MySQL:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3307/demo
    username: root
    password:
```

JPA hiện đặt:

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

Các biến môi trường cần thiết:

```env
GOOGLE_CLIENT_ID=
GOOGLE_CLIENT_SECRET=
FACE_CLIENT_ID=
FACE_CLIENT_SECRET=
Key=
username_email=
Password_App=
Cloud_name=
CLoud_api_key=
Cloud_SECRET=
VIETQR_ACCOUNT_NO=
VIETQR_ACCOUNT_NAME=
SEPAY_WEBHOOK_KEY=
ADMIN_PASSWORD=
```

Tài khoản nhận tiền VietQR, khóa webhook SePay và mật khẩu admin khởi tạo đều đọc từ biến môi trường. Webhook từ chối request không có header `Authorization: Apikey <SEPAY_WEBHOOK_KEY>`.

## Cài đặt

### Yêu cầu

- JDK 17.
- Maven hoặc Maven Wrapper.
- MySQL.
- Database `demo`.
- Tài khoản Cloudinary nếu upload ảnh.
- SMTP Gmail App Password nếu gửi email.
- OAuth2 credentials nếu bật Google/Facebook login.
- Cấu hình VietQR và SePay nếu dùng thanh toán tự động.

### Clone repository

```bash
git clone https://github.com/Cuongtutrinh/web-intern-backend.git
cd web-intern-backend/demo
```

### Tạo database

```sql
CREATE DATABASE demo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Đảm bảo MySQL đang lắng nghe đúng port được khai báo trong `application.yaml`, hiện là `3307`.

## Chạy ứng dụng

### Linux/macOS

```bash
cd demo
./mvnw spring-boot:run
```

### Windows

```cmd
cd demo
mvnw.cmd spring-boot:run
```

### Dùng Maven đã cài sẵn

```bash
cd demo
mvn spring-boot:run
```

### Build file JAR

```bash
cd demo
./mvnw clean package
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

Backend mặc định chạy tại:

```text
http://localhost:8080
```

## Swagger/OpenAPI

Sau khi backend chạy, truy cập:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

## Kiểm thử

Test dùng database H2 trong bộ nhớ nên không cần MySQL. Phạm vi gồm đăng nhập và JWT, phân quyền các endpoint quản trị, tạo và hủy đơn hàng, mã đăng nhập OAuth2 và xác thực webhook SePay.

Chạy test bằng Maven Wrapper (từ thư mục `demo`):

```bash
./mvnw test
```

Windows:

```cmd
mvnw.cmd test
```

## Kết nối với frontend

Frontend trong repository `web-intern-frontend` đang gọi backend tại:

```text
http://localhost:8080
```

Để chạy toàn bộ hệ thống:

1. Khởi động MySQL.
2. Cấu hình `application.yaml`.
3. Chạy backend Spring Boot.
4. Chạy frontend bằng static server.
5. Mở frontend tại địa chỉ static server.

## Lưu ý kỹ thuật

- `application.yaml` đang dùng `ddl-auto: update`, phù hợp development nhưng cần migration rõ ràng trong production.
- Secret JWT, OAuth2, Cloudinary, SMTP và thông tin tài khoản VietQR nên chuyển sang biến môi trường.
- Cần kiểm tra cấu hình Facebook OAuth2 vì client-id/client-secret phải được khai báo đúng biến tương ứng.
- Frontend đang hard-code backend URL `http://localhost:8080`; nên chuyển sang file cấu hình môi trường.
- API response dùng wrapper `ApiResponse` với các trường như `code`, `message`, `result`; frontend và backend cần thống nhất format.
- Cần bổ sung kiểm thử cho authentication, phân quyền admin, tạo đơn, webhook SePay và cập nhật WebSocket.
- Mã đơn hàng dựa trên timestamp; production nên bảo đảm tính duy nhất khi có nhiều request đồng thời.
- Cần kiểm tra và bảo vệ webhook thanh toán bằng chữ ký hoặc secret hợp lệ.

## Giấy phép

Repository hiện chưa khai báo giấy phép. Hãy bổ sung `LICENSE` nếu dự án được phân phối hoặc sử dụng lại.
