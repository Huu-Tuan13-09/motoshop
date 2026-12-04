# Danh sách chức năng & Test Case theo từng Role — MotoShop

Tài liệu tổng hợp toàn bộ chức năng theo **4 vai trò (`GUEST`, `CUSTOMER`, `STAFF`, `ADMIN`)** cùng kịch bản test tự động tương ứng trong [`RoleBasedFunctionalIntegrationTest.java`](../src/test/java/com/motoshop/RoleBasedFunctionalIntegrationTest.java) và các suite tích hợp/đơn vị khác.

> **Lưu ý về luồng Đăng ký (`POST /api/v1/auth/register`):**
> Chỉ tạo tài khoản vai trò **`CUSTOMER`** (`AuthServiceImpl.registerCustomer` gán cứng `Role.CUSTOMER`). Tài khoản **`STAFF` / `ADMIN`** được khởi tạo qua Flyway seed hoặc do **Admin** nâng quyền từ tài khoản đã đăng ký tại `/admin/users`.

---

## 1. GUEST (Khách vãng lai — chưa đăng nhập)

| Mã TC | Chức năng | Endpoint / Màn hình | Kỳ vọng & Logic kiểm tra |
| :--- | :--- | :--- | :--- |
| TC-G01 | Xem trang chủ & thống kê nhanh | `GET /api/v1/home`, `/` | Trả về số xe active, số hãng, danh sách xe nổi bật |
| TC-G02 | Duyệt, lọc, tìm kiếm & phân trang Cursor | `GET /api/v1/vehicles`, `/vehicles` | Lọc theo `keyword`, `vehicleType`, `brandId`, `categoryId`, giá, màu; phân trang cursor không trùng/sót |
| TC-G03 | Xem cây danh mục & bộ lọc | `GET /api/v1/vehicles/filters`, `/vehicles` | Cây danh mục Composite + đếm số xe theo từng nhánh |
| TC-G04 | Xem chi tiết mẫu xe & biến thể màu | `GET /api/v1/vehicles/{id}`, `/vehicles/:id` | Hiển thị đúng `effectivePrice` của màu được chọn, SKU và tồn kho; xe `DISCONTINUED`/soft-deleted trả `404` |
| TC-G05 | So sánh xe (Spring Session) | `GET/POST/DELETE /api/v1/compare/**`, `/compare` | Thêm tối đa 3 xe; xe thứ 4 trả `400`; bỏ chọn 1 xe hoặc xóa tất cả hoạt động bình thường |
| TC-G06 | Tính giá lăn bánh & lịch trả góp | `GET/POST /api/v1/quote`, `/quote` | Decorator tính thuế trước bạ theo tỉnh, phụ kiện, bảo hiểm, mã giảm giá (cảnh báo mã hết hạn); Strategy tính lãi 0% / phẳng / giảm dần |
| TC-G07 | Quản lý giỏ hàng (Spring Session) | `GET/POST/PUT/DELETE /api/v1/cart/**`, `/cart` | Thêm/sửa/xóa sản phẩm; chặn số lượng `<= 0` hoặc vượt tồn kho (`400`) |
| TC-G08 | Đăng nhập, Đăng ký, Quên/Đặt lại mật khẩu | `POST /api/v1/auth/{login,register,forgot-password,reset-password}` | Đăng ký luôn gán `CUSTOMER`, ép mật khẩu mạnh, token đặt lại mật khẩu 1 lần dùng & có hạn |
| TC-G09 | Chặn truy cập trái phép tài nguyên bảo vệ | `/api/v1/auth/me`, `/checkout/**`, `/orders/**`, `/test-drives/**`, `/notifications/**`, `/admin/**` | Trả về `401 UNAUTHORIZED` |

---

## 2. CUSTOMER (Khách hàng — kế thừa toàn bộ quyền GUEST)

| Mã TC | Chức năng | Endpoint / Màn hình | Kỳ vọng & Logic kiểm tra |
| :--- | :--- | :--- | :--- |
| TC-C01 | Xem & cập nhật hồ sơ cá nhân | `GET/PUT /api/v1/auth/me`, `/profile` | Cập nhật `fullName`, `phone` hợp lệ; không cho tự sửa `role` |
| TC-C02 | Đổi mật khẩu khi đã đăng nhập | `POST /api/v1/auth/change-password`, `/profile` | Kiểm tra đúng mật khẩu hiện tại, mật khẩu mới đạt chuẩn mạnh & khớp xác nhận |
| TC-C03 | Đặt xe, thanh toán & Idempotency | `GET /api/v1/checkout/options`, `POST /api/v1/checkout`, `/checkout` | Trừ tồn kho nguyên tử (atomic SQL), dùng lại `Idempotency-Key` không tạo trùng đơn hay trừ kho 2 lần |
| TC-C04 | Xử lý Webhook thanh toán | `GET/POST /api/v1/payments/{vnpay/ipn,momo/ipn,bank-transfer/webhook}` | Xác thực chữ ký HMAC/Secret + chống xử lý lặp giao dịch |
| TC-C05 | Xem lịch sử & chi tiết đơn hàng | `GET /api/v1/orders`, `/api/v1/orders/{id}`, `/orders` | Chỉ xem được đơn của chính mình; xem đơn người khác bị `403 FORBIDDEN` |
| TC-C06 | Hủy đơn hàng đang chờ xác nhận | `POST /api/v1/orders/{id}/cancel` | Chỉ hủy được khi `PENDING` (hoàn trả tồn kho qua Observer); hủy đơn đã `CONFIRMED`/`DELIVERED` bị `409 CONFLICT` |
| TC-C07 | Đặt lịch & hủy lịch lái thử | `GET/POST /api/v1/test-drives`, `POST /api/v1/test-drives/{id}/cancel`, `/test-drive` | Chặn lịch quá khứ (`400`), hiển thị `canCancel`, cho hủy lịch `PENDING`/`CONFIRMED` của chính mình |
| TC-C08 | Xem & đánh dấu đã đọc thông báo | `GET /api/v1/notifications`, `POST /{id}/read`, `/read-all`, `/notifications` | Phân trang cursor, chỉ thao tác trên thông báo của chính mình |
| TC-C09 | Chặn truy cập khu vực quản trị | `/api/v1/admin/**`, `/actuator/metrics` | Trả về `403 FORBIDDEN` |

---

## 3. STAFF (Nhân viên bán hàng — kế thừa toàn bộ quyền CUSTOMER)

| Mã TC | Chức năng | Endpoint / Màn hình | Kỳ vọng & Logic kiểm tra |
| :--- | :--- | :--- | :--- |
| TC-S01 | Xem bảng điều khiển quản trị | `GET /api/v1/admin/dashboard`, `/admin` | Xem số xe đang bán, tổng đơn, đơn chờ, biến thể tồn thấp, lịch lái thử chờ |
| TC-S02 | Quản lý & chuyển trạng thái đơn hàng (State) | `GET /api/v1/admin/orders/**`, `POST /{id}/{confirm,deposit,ready,deliver,cancel}`, `/admin/orders` | Chuyển đúng luồng `PENDING → CONFIRMED → DEPOSITED → READY → DELIVERED`; nhảy cóc sai quy tắc trả `409 CONFLICT`; hủy đơn hoàn kho |
| TC-S03 | Xem chi tiết mọi đơn hàng | `GET /api/v1/admin/orders/{id}` | Xem chi tiết đơn của bất kỳ khách hàng nào |
| TC-S04 | Quản lý & xác nhận/hoàn thành lịch lái thử | `GET /api/v1/admin/test-drives`, `PATCH /{id}/status`, `/admin/test-drives` | Chuyển `PENDING → CONFIRMED` gửi thông báo nhắc lịch qua Bridge (InApp + Email); hoàn thành hoặc hủy |
| TC-S05 | Giới hạn phân quyền Staff vs Admin | `/api/v1/admin/{vehicles,stock,action-logs,categories,promotions,users,reports}/**`, `/actuator/metrics` | Trả về `403 FORBIDDEN` |

---

## 4. ADMIN (Quản trị viên — toàn quyền hệ thống)

| Mã TC | Chức năng | Endpoint / Màn hình | Kỳ vọng & Logic kiểm tra |
| :--- | :--- | :--- | :--- |
| TC-A01 | CRUD mẫu xe (Factory Method, Prototype, Soft-Delete) | `GET/POST/PUT/DELETE /api/v1/admin/vehicles/**`, `POST /{id}/clone`, `/admin/vehicles` | Tạo xe số/xe ga, nhân bản ở trạng thái `DRAFT`, thêm/xóa biến thể màu, xóa mềm (`deleted=true`, `DISCONTINUED`) giữ lịch sử đơn hàng & xóa cache Proxy |
| TC-A02 | Điều chỉnh nhanh Kho / Giá / Trạng thái (Command) | `GET /api/v1/admin/stock`, `PATCH /variants/{id}`, `/vehicles/{id}/price`, `/vehicles/{id}/status`, `/admin/stock` | Ghi nhật ký `AdminActionLog` trước khi thay đổi & xóa cache |
| TC-A03 | Xem nhật ký & Hoàn tác thao tác (Undo) | `GET /api/v1/admin/action-logs`, `POST /undo`, `POST /{id}/undo`, `/admin/action-log` | Hoàn tác LIFO hoặc theo từng dòng ID, khôi phục đúng tồn kho/giá/trạng thái trước đó |
| TC-A04 | Quản lý cây danh mục xe | `GET/POST/PUT/DELETE /api/v1/admin/categories/**`, `/admin/categories` | Thêm/sửa/xóa danh mục; chặn vòng lặp cha-con và chặn xóa danh mục đang có con hoặc xe |
| TC-A05 | Quản lý mã khuyến mãi | `GET/POST/PUT/DELETE /api/v1/admin/promotions/**`, `POST /{id}/toggle`, `/admin/promotions` | Tạo, sửa, bật/tắt, xóa mã giảm giá; chặn xóa mã đã gắn đơn hàng |
| TC-A06 | Quản lý tài khoản & phân quyền RBAC | `GET /api/v1/admin/users`, `PATCH /{id}/role`, `PATCH /{id}/toggle-enabled`, `/admin/users` | Đổi role `CUSTOMER`/`STAFF`/`ADMIN`, khóa/mở khóa tài khoản; chặn tự hạ quyền hoặc tự khóa chính Admin đang đăng nhập |
| TC-A07 | Xem báo cáo & xuất CSV (Template Method) | `GET /api/v1/admin/reports/{revenue,inventory,top-selling}{,/csv}`, `/admin/reports` | Xuất JSON bảng + chỉ số tổng hợp và tải file `.csv` UTF-8 |
| TC-A08 | Giám sát Actuator Metrics | `GET /actuator/metrics` | Chỉ `ADMIN` truy cập được (`health` & `info` mở public) |
