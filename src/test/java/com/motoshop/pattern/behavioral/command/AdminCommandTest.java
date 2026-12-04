package com.motoshop.pattern.behavioral.command;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.motoshop.exception.IllegalStateTransitionException;
import com.motoshop.model.entity.AdminActionLog;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.entity.User;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.Role;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.AdminActionLogRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.repository.VehicleVariantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit test cho pattern Command (6.12):
 * kiem tra execute() roi undo() cho 3 lenh va AdminCommandInvoker luu/hoan tac nhat ky.
 */
@ExtendWith(MockitoExtension.class)
class AdminCommandTest {

    @Mock
    private AdminActionLogRepository actionLogRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private VehicleVariantRepository variantRepository;
    @Mock
    private CachedVehicleCatalogProxy catalogProxy;

    private AdminCommandInvoker invoker;

    @BeforeEach
    void setUp() {
        invoker = new AdminCommandInvoker(
                actionLogRepository,
                userRepository,
                vehicleRepository,
                variantRepository,
                catalogProxy,
                new ObjectMapper()
        );
    }

    @Test
    void updatePriceExecuteThenUndoRestoresOriginalPrice() {
        Motorbike bike = new Motorbike();
        bike.setId(1L);
        bike.setName("Honda Wave Alpha 110");
        bike.setBasePrice(new BigDecimal("18500000"));

        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(bike));

        UpdatePriceCommand command = new UpdatePriceCommand(
                vehicleRepository, catalogProxy, 1L, new BigDecimal("21000000"));
        command.execute();

        assertEquals(new BigDecimal("21000000"), bike.getBasePrice());
        assertNotNull(command.getPayloadBefore());
        assertNotNull(command.getPayloadAfter());
        assertTrue(command.describe().contains("Honda Wave Alpha 110"));

        command.undo();

        assertEquals(new BigDecimal("18500000"), bike.getBasePrice());
        verify(catalogProxy, times(2)).evictAll();
    }

    @Test
    void adjustStockExecuteThenUndoRestoresOriginalStock() {
        Motorbike bike = new Motorbike();
        bike.setName("Yamaha Exciter 155");

        VehicleVariant variant = new VehicleVariant();
        variant.setId(10L);
        variant.setVehicle(bike);
        variant.setColorName("Đen nhám");
        variant.setSku("YMH-EXC-BLK");
        variant.setStockQty(5);

        when(variantRepository.findById(10L)).thenReturn(Optional.of(variant));

        AdjustStockCommand command = new AdjustStockCommand(variantRepository, catalogProxy, 10L, 12);
        command.execute();
        assertEquals(12, variant.getStockQty());

        command.undo();
        assertEquals(5, variant.getStockQty());
        verify(catalogProxy, times(2)).evictAll();
    }

    @Test
    void changeVehicleStatusExecuteThenUndoRestoresOriginalStatus() {
        Motorbike bike = new Motorbike();
        bike.setId(2L);
        bike.setName("Honda SH 160i");
        bike.setStatus(VehicleStatus.ACTIVE);

        when(vehicleRepository.findById(2L)).thenReturn(Optional.of(bike));

        ChangeVehicleStatusCommand command = new ChangeVehicleStatusCommand(
                vehicleRepository, catalogProxy, 2L, VehicleStatus.HIDDEN);
        command.execute();
        assertEquals(VehicleStatus.HIDDEN, bike.getStatus());

        command.undo();
        assertEquals(VehicleStatus.ACTIVE, bike.getStatus());
        verify(catalogProxy, times(2)).evictAll();
    }

    @Test
    void invokerPersistsActionLogAndUndoesFromStoredPayloads() {
        User admin = new User();
        admin.setId(1L);
        admin.setEmail("admin@motoshop.vn");
        admin.setRole(Role.ADMIN);

        Vehicle bike = new Motorbike();
        bike.setId(3L);
        bike.setName("Honda Vision");
        bike.setBasePrice(new BigDecimal("32000000"));

        when(userRepository.findByEmail("admin@motoshop.vn")).thenReturn(Optional.of(admin));
        when(vehicleRepository.findById(3L)).thenReturn(Optional.of(bike));
        when(actionLogRepository.save(any(AdminActionLog.class))).thenAnswer(inv -> {
            AdminActionLog saved = inv.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(100L);
            }
            return saved;
        });

        AdminActionLog log = invoker.execute(
                new UpdatePriceCommand(vehicleRepository, catalogProxy, 3L, new BigDecimal("35000000")),
                "admin@motoshop.vn"
        );

        assertEquals(new BigDecimal("35000000"), bike.getBasePrice());
        assertEquals("UPDATE_PRICE", log.getCommandType());
        assertFalse(log.isUndone());
        assertTrue(invoker.describeLog(log).contains("Honda Vision"));

        when(actionLogRepository.findFirstByUndoneFalseOrderByExecutedAtDescIdDesc()).thenReturn(Optional.of(log));
        AdminActionLog undoneLog = invoker.undoLatest();

        assertTrue(undoneLog.isUndone());
        assertEquals(new BigDecimal("32000000"), bike.getBasePrice());

        when(actionLogRepository.findById(100L)).thenReturn(Optional.of(undoneLog));
        assertThrows(IllegalStateTransitionException.class, () -> invoker.undoById(100L));

        // Kiem tra LIFO: khong cho phep hoan tac lenh cu khi co lenh moi hon chua hoan tac
        AdminActionLog older = new AdminActionLog();
        older.setId(90L);
        older.setUndone(false);
        AdminActionLog newer = new AdminActionLog();
        newer.setId(101L);
        newer.setUndone(false);
        when(actionLogRepository.findById(90L)).thenReturn(Optional.of(older));
        when(actionLogRepository.findFirstByUndoneFalseOrderByExecutedAtDescIdDesc()).thenReturn(Optional.of(newer));
        assertThrows(IllegalStateTransitionException.class, () -> invoker.undoById(90L));
    }
}
