package com.motoshop.pattern.creational.prototype;

import com.motoshop.model.entity.Vehicle;

/**
 * <h3>Design Pattern: Prototype (Creational)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Trong trang quản trị, nhiều mẫu xe mới có thông số kỹ thuật và
 * danh sách màu sắc gần giống mẫu đã có, chỉ khác tên phiên bản hoặc giá. Nhập lại từ đầu rất tốn công
 * và dễ sai sót, trong khi gán tham chiếu thông thường sẽ làm bản sao và bản gốc dùng chung danh sách biến thể.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code VehiclePrototype}: Interface Prototype khai báo phương thức {@link #copy()}.</li>
 *   <li>{@link com.motoshop.model.entity.Vehicle}, {@link com.motoshop.model.entity.Motorbike},
 *   {@link com.motoshop.model.entity.Scooter}: ConcretePrototype thực hiện sao chép sâu (deep copy)
 *   cả danh sách {@link com.motoshop.model.entity.VehicleVariant}, đặt {@code id = null},
 *   thêm hậu tố {@code "(bản sao)"} và chuyển trạng thái về {@code DRAFT}.</li>
 * </ul>
 */
public interface VehiclePrototype {

    Vehicle copy();
}
