# Tài liệu Giai đoạn 3 — Danh mục xe & Quản trị CRUD

## 1. Chức năng đã triển khai
- **Danh mục & lọc/tìm kiếm (`/vehicles`)**: lọc theo từ khóa, loại xe (`MOTORBIKE` / `SCOOTER`), hãng xe, danh mục cây (bao gồm toàn bộ danh mục con), khoảng giá, khoảng dung tích xi-lanh, màu sắc và phân trang; menu cây danh mục bên trái dùng **Composite**.
- **Chi tiết xe (`/vehicles/{id}`)**: hiển thị thông số chung, thông số riêng theo loại xe (số cấp số/kiểu ly hợp cho xe số; dung tích cốp/Smart Key cho xe ga), danh sách phiên bản màu sắc & tồn kho.
- **So sánh xe (`/compare`, `/compare/add/{id}`, `/compare/remove/{id}`, `/compare/clear`)**: lưu danh sách xe trong session và giới hạn tối đa 3 xe (`CompareService`).
- **Admin CRUD & nhân bản xe (`/admin/vehicles/**`, chỉ `ROLE_ADMIN`)**: thêm mới, chỉnh sửa, thêm/xóa phiên bản màu, nhân bản thành bản nháp (`DRAFT`), xóa xe và tự động xóa cache catalog.

## 2. Tuân thủ MVC
- `CatalogController`, `CompareController`, `AdminVehicleController` chỉ nhận request, gọi `VehicleCatalogService`, `CompareService`, `AdminVehicleService` và trả về View Thymeleaf; không truy cập trực tiếp Repository từ Controller.

## 3. Các Design Pattern đã áp dụng (kèm test)
| Pattern | Nhóm | Package / Lớp chính | Vai trò & Kiểm thử |
|---|---|---|---|
| **Composite** | Structural | `pattern.structural.composite` (`CategoryComponent`, `CategoryGroup`, `CategoryLeaf`) | Dựng cây danh mục 3 cấp và đếm số xe đệ quy (`CategoryCompositeTest`). |
| **Factory Method** | Creational | `pattern.creational.factory` (`VehicleCreator`, `MotorbikeCreator`, `ScooterCreator`, `VehicleCreatorRegistry`), `model.entity` (`Vehicle`, `Motorbike`, `Scooter`) | Tách khởi tạo `Motorbike` và `Scooter` từ form admin (`VehicleFactoryMethodTest`). |
| **Prototype** | Creational | `pattern.creational.prototype` (`VehiclePrototype`), `Vehicle.copy()`, `VehicleVariant.copyFor()` | Sao chép sâu xe cùng danh sách phiên bản màu thành bản `DRAFT` có hậu tố `(bản sao)` (`VehiclePrototypeTest`). |
| **Proxy** | Structural | `pattern.structural.proxy` (`CachedVehicleCatalogProxy`), `VehicleCatalogService`, `VehicleCatalogServiceImpl` | Cache kết quả tìm kiếm, chi tiết xe, cây danh mục và làm mới cache khi admin cập nhật (`CachedVehicleCatalogProxyTest`). |
