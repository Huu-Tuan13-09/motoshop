# Dàn ý Slide Thuyết Trình Đồ Án — MotoShop

1. **Slide 1 — Giới thiệu đề tài**: Tên đề tài (*Website Bán Xe Máy Mới — MotoShop*), mục tiêu kết hợp kiến trúc MVC (Spring Boot) + 16 GoF Design Patterns, phạm vi (xe số & xe ga, mô phỏng thanh toán/thông báo).
2. **Slide 2 — Yêu cầu & Vai trò người dùng**: 4 vai trò (`Guest`, `Customer`, `Staff`, `Admin`) và 12 nhóm chức năng chính (`docs/srs-use-case.md`).
3. **Slide 3 — Kiến trúc MVC & Cơ sở dữ liệu**: Luồng Browser → Controller → Service/Facade → Repository → H2/MySQL, quy tắc không đặt nghiệp vụ ở Controller/Template, ERD 16 bảng (`docs/erd-final.md`).
4. **Slide 4 — Nhóm Creational Patterns (4 pattern)**: `Singleton` (`ShopConfig`), `Factory Method` (`VehicleCreator`), `Builder` (`OrderBuilder`), `Prototype` (`VehiclePrototype`) kèm `docs/uml-pattern-creational.md`.
5. **Slide 5 — Nhóm Structural Patterns (6 pattern)**: `Composite` (cây danh mục), `Proxy` (cache catalog), `Decorator` (giá lăn bánh), `Adapter` (4 cổng thanh toán), `Bridge` (3 loại thông báo × 3 kênh), `Facade` (`CheckoutFacade`) kèm `docs/uml-pattern-structural.md`.
6. **Slide 6 — Nhóm Behavioral Patterns (6 pattern)**: `Chain of Responsibility` (validate đơn), `State` (vòng đời đơn), `Strategy` (trả góp), `Observer` (sự kiện đơn & tồn kho thấp), `Command` (hoàn tác thao tác admin), `Template Method` (báo cáo HTML/CSV) kèm `docs/uml-pattern-behavioral.md`.
7. **Slide 7 — Luồng phối hợp Checkout (Sequence Diagram)**: Trình chiếu `docs/sequence-checkout.md` minh họa 7 bước trong `CheckoutFacade`.
8. **Slide 8 — Kết quả kiểm thử & Lý do bỏ qua 7 pattern GoF**: Tổng hợp kết quả `mvn test`, bảng ánh xạ `docs/bao-cao-tong-hop-patterns.md`, lý do không dùng `Abstract Factory`, `Flyweight`, `Iterator`, `Mediator`, `Memento`, `Interpreter`, `Visitor`.
9. **Slide 9 — Demo trực tiếp**: Chạy kịch bản 5 bước từ duyệt catalog → tính giá & trả góp → checkout → xử lý đơn + thông báo → nhân bản xe, đổi giá/hoàn tác Command & xuất CSV.
