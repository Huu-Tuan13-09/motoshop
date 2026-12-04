package com.motoshop.pattern.behavioral.command;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.motoshop.exception.IllegalStateTransitionException;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.AdminActionLog;
import com.motoshop.model.entity.User;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.AdminActionLogRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.repository.VehicleVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Invoker trong pattern Command: thuc thi AdminCommand, luu nhat ky payload trước/sau
 * vao bang {@code admin_action_log} va ho tro hoan tac lai thao tac da thuc hien.
 */
@Service
public class AdminCommandInvoker {

    private final AdminActionLogRepository actionLogRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleVariantRepository variantRepository;
    private final CachedVehicleCatalogProxy catalogProxy;
    private final ObjectMapper objectMapper;

    public AdminCommandInvoker(AdminActionLogRepository actionLogRepository,
                               UserRepository userRepository,
                               VehicleRepository vehicleRepository,
                               VehicleVariantRepository variantRepository,
                               CachedVehicleCatalogProxy catalogProxy,
                               ObjectMapper objectMapper) {
        this.actionLogRepository = actionLogRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.variantRepository = variantRepository;
        this.catalogProxy = catalogProxy;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AdminActionLog execute(AdminCommand command, String adminEmail) {
        User admin = userRepository.findByEmail(adminEmail.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản quản trị: " + adminEmail));

        command.execute();

        AdminActionLog log = new AdminActionLog();
        log.setAdmin(admin);
        log.setCommandType(command.getCommandType());
        log.setPayloadBefore(command.getPayloadBefore());
        log.setPayloadAfter(command.getPayloadAfter());
        log.setExecutedAt(LocalDateTime.now());
        log.setUndone(false);
        return actionLogRepository.save(log);
    }

    @Transactional
    public AdminActionLog undoLatest() {
        AdminActionLog latest = actionLogRepository.findFirstByUndoneFalseOrderByExecutedAtDescIdDesc()
                .orElseThrow(() -> new IllegalStateTransitionException("Không có thao tác nào chưa hoàn tác để hoàn tác."));
        return undoInternal(latest);
    }

    @Transactional
    public AdminActionLog undoById(Long logId) {
        AdminActionLog log = actionLogRepository.findById(logId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản ghi nhật ký #" + logId));
        if (log.isUndone()) {
            throw new IllegalStateTransitionException("Thao tác #" + logId + " đã được hoàn tác trước đó.");
        }
        AdminActionLog latestActive = actionLogRepository.findFirstByUndoneFalseOrderByExecutedAtDescIdDesc()
                .orElse(null);
        if (latestActive != null && !latestActive.getId().equals(log.getId())) {
            throw new IllegalStateTransitionException(
                    "Chỉ được phép hoàn tác thao tác chưa hoàn tác gần nhất (#" + latestActive.getId()
                            + ") để đảm bảo nhất quán dữ liệu.");
        }
        return undoInternal(log);
    }

    public String describeLog(AdminActionLog log) {
        return reconstructCommand(log).describe();
    }

    private AdminActionLog undoInternal(AdminActionLog log) {
        AdminCommand command = reconstructCommand(log);
        command.undo();
        log.setUndone(true);
        return actionLogRepository.save(log);
    }

    private AdminCommand reconstructCommand(AdminActionLog log) {
        CommandPayload before = AbstractAdminCommand.deserialize(objectMapper, log.getPayloadBefore());
        CommandPayload after = AbstractAdminCommand.deserialize(objectMapper, log.getPayloadAfter());

        return switch (log.getCommandType()) {
            case UpdatePriceCommand.COMMAND_TYPE -> new UpdatePriceCommand(
                    vehicleRepository,
                    catalogProxy,
                    before.targetId(),
                    before.price(),
                    after.price(),
                    before.targetLabel()
            );
            case AdjustStockCommand.COMMAND_TYPE -> new AdjustStockCommand(
                    variantRepository,
                    catalogProxy,
                    before.targetId(),
                    before.stockQty(),
                    after.stockQty(),
                    before.targetLabel()
            );
            case ChangeVehicleStatusCommand.COMMAND_TYPE -> new ChangeVehicleStatusCommand(
                    vehicleRepository,
                    catalogProxy,
                    before.targetId(),
                    VehicleStatus.valueOf(before.status()),
                    VehicleStatus.valueOf(after.status()),
                    before.targetLabel()
            );
            default -> throw new IllegalArgumentException("Loại lệnh không được hỗ trợ: " + log.getCommandType());
        };
    }
}
