package com.motoshop.pattern.behavioral.command;

/**
 * <h3>Design Pattern: Command (Behavioral)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Các thao tác nhạy cảm của Admin (cập nhật giá bán,
 * điều chỉnh tồn kho, đổi trạng thái hiển thị xe) cần được ghi nhận lại trạng thái
 * trước/sau vào bảng {@code admin_action_log} và hỗ trợ hoàn tác ({@code undo})
 * an toàn khi thao tác nhầm, mà không làm phình to tầng Controller/Service.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code AdminCommand}: Command interface khai báo {@link #execute()}, {@link #undo()},
 *   {@link #describe()} cùng thông tin loại lệnh và payload trước/sau.</li>
 *   <li>{@link UpdatePriceCommand}, {@link AdjustStockCommand},
 *   {@link ChangeVehicleStatusCommand}: ConcreteCommand đóng gói từng thao tác và logic hoàn tác.</li>
 *   <li>{@link AdminCommandInvoker}: Invoker thực thi lệnh, lưu nhật ký và tái tạo lệnh khi hoàn tác.</li>
 *   <li>{@code Vehicle}, {@code VehicleVariant}: Receiver chịu tác động trực tiếp.</li>
 * </ul>
 */
public interface AdminCommand {

    void execute();

    void undo();

    String describe();

    String getCommandType();

    String getPayloadBefore();

    String getPayloadAfter();
}
