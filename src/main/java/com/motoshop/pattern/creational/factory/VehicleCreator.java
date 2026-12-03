package com.motoshop.pattern.creational.factory;

import com.motoshop.dto.VehicleForm;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.enums.VehicleStatus;

/**
 * <h3>Design Pattern: Factory Method (Creational)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> MotoShop bán hai nhóm xe (xe số và xe ga) có các thuộc tính đặc thù
 * khác nhau (xe số có số cấp số và kiểu ly hợp; xe ga có dung tích cốp và Smart Key).
 * Việc khởi tạo trực tiếp bằng {@code new Motorbike()} / {@code new Scooter()} trong service sẽ gây
 * phụ thuộc cứng và khó mở rộng khi thêm loại xe mới.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code VehicleCreator}: Creator trừu tượng khai báo phương thức factory {@link #createVehicle(VehicleForm)}.</li>
 *   <li>{@link MotorbikeCreator}, {@link ScooterCreator}: ConcreteCreator khởi tạo sản phẩm cụ thể
 *   và thiết lập các thuộc tính đặc thù tương ứng.</li>
 *   <li>{@link Vehicle}, {@link com.motoshop.model.entity.Motorbike}, {@link com.motoshop.model.entity.Scooter}:
 *   Product và ConcreteProduct.</li>
 *   <li>{@link VehicleCreatorRegistry}: Chọn Creator tương ứng với {@code vehicle_type}.</li>
 * </ul>
 */
public abstract class VehicleCreator {

    public abstract Vehicle createVehicle(VehicleForm form);

    protected void populateCommonFields(Vehicle target, VehicleForm form, String defaultImageUrl) {
        target.setName(form.getName() != null ? form.getName().trim() : null);
        target.setBasePrice(form.getBasePrice());
        target.setEngineCc(form.getEngineCc());
        target.setFuelConsumption(form.getFuelConsumption());
        target.setWeight(form.getWeight());
        target.setSeatHeight(form.getSeatHeight());
        String img = form.getImageUrl();
        target.setImageUrl(img == null || img.isBlank() ? defaultImageUrl : img.trim());
        target.setDescription(form.getDescription());
        target.setStatus(form.getStatus() != null ? form.getStatus() : VehicleStatus.ACTIVE);
    }
}
