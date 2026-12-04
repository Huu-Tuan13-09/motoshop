package com.motoshop.controller.api.admin;

import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.TestDriveStatus;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.pattern.behavioral.observer.InventoryListener;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.TestDriveRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.repository.VehicleVariantRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * RESTful API thong ke tong quan cho bang dieu khien quan tri Staff/Admin.
 */
@RestController
@RequestMapping("/api/v1/admin/dashboard")
public class AdminDashboardApiController {

    private final VehicleRepository vehicleRepository;
    private final VehicleVariantRepository variantRepository;
    private final OrderRepository orderRepository;
    private final TestDriveRepository testDriveRepository;
    private final UserRepository userRepository;

    public AdminDashboardApiController(VehicleRepository vehicleRepository,
                                       VehicleVariantRepository variantRepository,
                                       OrderRepository orderRepository,
                                       TestDriveRepository testDriveRepository,
                                       UserRepository userRepository) {
        this.vehicleRepository = vehicleRepository;
        this.variantRepository = variantRepository;
        this.orderRepository = orderRepository;
        this.testDriveRepository = testDriveRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<DashboardMetrics> metrics() {
        long activeVehicles = vehicleRepository.countByStatus(VehicleStatus.ACTIVE);
        long totalOrders = orderRepository.count();
        long pendingOrders = orderRepository.findByStatusOrderByCreatedAtDesc(OrderStatus.PENDING).size();
        long lowStockVariants = variantRepository.findByStockQtyLessThanEqual(InventoryListener.LOW_STOCK_THRESHOLD).size();
        long pendingTestDrives = testDriveRepository.findAllByOrderByScheduledAtDesc().stream()
                .filter(td -> td.getStatus() == TestDriveStatus.PENDING)
                .count();
        long totalUsers = userRepository.count();

        return ResponseEntity.ok(new DashboardMetrics(
                activeVehicles,
                totalOrders,
                pendingOrders,
                lowStockVariants,
                pendingTestDrives,
                totalUsers
        ));
    }

    public record DashboardMetrics(
            long activeVehicles,
            long totalOrders,
            long pendingOrders,
            long lowStockVariants,
            long pendingTestDrives,
            long totalUsers
    ) {
    }
}
