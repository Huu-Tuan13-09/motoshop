# Đặc tả Yêu cầu Phần mềm (SRS) & Use Case — MotoShop

## 1. Phạm vi & Tác nhân (Actors)
Hệ thống **MotoShop** là website bán xe máy mới (xe số & xe ga) của một đại lý theo kiến trúc MVC (Spring Boot + Thymeleaf + Spring Data JPA), hỗ trợ 4 tác nhân:

| Tác nhân | Vai trò (`Role`) | Mô tả quyền hạn chính |
|---|---|---|
| **Khách vãng lai** | `GUEST` | Xem trang chủ, duyệt cây danh mục, lọc/tìm kiếm, xem chi tiết xe, so sánh tối đa 3 xe, tính giá lăn bánh & trả góp, đăng ký/đăng nhập |
| **Khách hàng** | `CUSTOMER` | Kế thừa Guest + thêm giỏ hàng, đặt cọc/thanh toán đơn hàng, xem lịch sử & hủy đơn `PENDING`, đặt lịch lái thử, xem hộp thư thông báo |
| **Nhân viên bán hàng** | `STAFF` | Xem dashboard `/admin`, xử lý chuyển trạng thái đơn hàng (`/admin/orders/**`), xác nhận/hoàn thành/hủy lịch lái thử (`/admin/test-drives/**`) |
| **Quản trị viên** | `ADMIN` | Toàn quyền của Staff + CRUD & nhân bản xe (`/admin/vehicles/**`), quản lý danh mục (`/admin/categories/**`), kho & hoàn tác Command (`/admin/stock`, `/admin/action-log`), khuyến mãi (`/admin/promotions`), báo cáo HTML/CSV (`/admin/reports/**`), quản lý người dùng (`/admin/users`) |

## 2. Sơ đồ Use Case tổng quát

```mermaid
flowchart LR
    G(["Khách vãng lai (Guest)"])
    C(["Khách hàng (Customer)"])
    S(["Nhân viên (Staff)"])
    A(["Quản trị viên (Admin)"])

    G --- UC1["Duyệt danh mục & Tìm kiếm xe"]
    G --- UC2["Xem chi tiết & So sánh tối đa 3 xe"]
    G --- UC3["Tính giá lăn bánh & Trả góp"]
    G --- UC4["Đăng ký / Đăng nhập"]

    C --- UC5["Quản lý giỏ hàng & Checkout đặt cọc/đủ"]
    C --- UC6["Theo dõi & Hủy đơn hàng (PENDING)"]
    C --- UC7["Đặt & Hủy lịch lái thử"]
    C --- UC8["Xem hộp thư thông báo"]

    S --- UC9["Xử lý trạng thái đơn hàng"]
    S --- UC10["Quản lý lịch lái thử"]

    A --- UC11["CRUD & Nhân bản xe / Danh mục"]
    A --- UC12["Điều chỉnh tồn kho, giá & Hoàn tác Command"]
    A --- UC13["Quản lý khuyến mãi & Người dùng"]
    A --- UC14["Xem & Xuất báo cáo (HTML / CSV)"]
```

## 3. Yêu cầu Chức năng (Functional Requirements)
1. **Xác thực & Phân quyền**: Đăng ký với BCrypt, đăng nhập theo email/mật khẩu, chặn `/admin/**` theo role (`STAFF`/`ADMIN` cho đơn hàng & lái thử; chỉ `ADMIN` cho phần còn lại).
2. **Danh mục & Tìm kiếm (`Composite`, `Proxy`)**: Cây danh mục đệ quy theo loại → hãng → dòng xe, lọc kết hợp loại xe, hãng, khoảng giá, dung tích xi-lanh, màu sắc và phân trang.
3. **Chi tiết & So sánh**: Hiển thị thông số riêng từng dòng (`Motorbike` vs `Scooter`), tồn kho từng màu; so sánh tối đa 3 xe trong session.
4. **Tính giá lăn bánh & Trả góp (`Singleton`, `Decorator`, `Strategy`)**: Cộng/trừ linh hoạt lệ phí đăng ký theo tỉnh, phụ kiện, bảo hiểm, mã khuyến mãi và xuất lịch trả góp từng kỳ (Lãi phẳng, Dư nợ giảm dần, 0%).
5. **Giỏ hàng & Checkout (`Facade`, `Chain`, `Builder`, `Adapter`, `State`)**: Kiểm tra chuỗi 5 bước, dựng đơn, thanh toán mô phỏng VNPay/MoMo/Bank/Tại quầy, trừ tồn kho và phát sự kiện.
6. **Sự kiện & Thông báo (`Observer`, `Bridge`)**: Đổi trạng thái đơn tạo thông báo cho khách (`In-App`, `Email`), ghi `order_status_history`, hoàn kho khi hủy; tồn kho `<= 3` cảnh báo `ADMIN`.
7. **Quản trị & Báo cáo (`Command`, `Template Method`)**: Thao tác giá/kho/trạng thái có lưu `admin_action_log` và hoàn tác; xuất báo cáo doanh thu, tồn kho, xe bán chạy dạng HTML/CSV.

## 4. Yêu cầu Phi chức năng (Non-Functional Requirements)
- **Kiến trúc**: Tuân thủ MVC nghiêm ngặt (Controller không gọi trực tiếp Repository).
- **Chính xác tiền tệ**: Toàn bộ số tiền dùng `BigDecimal`, có test đối chiếu tính tay.
- **Toàn vẹn dữ liệu**: Thao tác checkout, chuyển trạng thái, thực thi/hoàn tác Command bọc trong `@Transactional`.
- **Cô lập môi trường**: JDK 22 (mức ngôn ngữ 17), Maven & kho thư viện nằm hoàn toàn trong `D:\2027\KTPM\detai\.tools`, H2 lưu file trong `data/`.
