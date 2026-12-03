package com.motoshop.pattern.structural.facade;

import com.motoshop.dto.CheckoutOptionsDto;
import com.motoshop.dto.CheckoutRequest;
import com.motoshop.dto.OrderConfirmationDto;
import com.motoshop.dto.QuoteOptionsDto;
import com.motoshop.exception.OrderValidationException;
import com.motoshop.exception.PaymentFailedException;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Accessory;
import com.motoshop.model.entity.InsurancePackage;
import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.OrderStatusHistory;
import com.motoshop.model.entity.Payment;
import com.motoshop.model.entity.Promotion;
import com.motoshop.model.entity.User;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PaymentStatus;
import com.motoshop.pattern.behavioral.chain.OrderValidationChainFactory;
import com.motoshop.pattern.behavioral.chain.OrderValidationContext;
import com.motoshop.pattern.behavioral.chain.OrderValidationHandler;
import com.motoshop.pattern.behavioral.observer.OrderCreatedEvent;
import com.motoshop.pattern.behavioral.state.OrderState;
import com.motoshop.pattern.behavioral.state.OrderStateFactory;
import com.motoshop.pattern.creational.builder.OrderBuilder;
import com.motoshop.pattern.creational.singleton.ShopConfig;
import com.motoshop.pattern.structural.adapter.PaymentGateway;
import com.motoshop.pattern.structural.adapter.PaymentGatewayRegistry;
import com.motoshop.pattern.structural.adapter.PaymentRequest;
import com.motoshop.pattern.structural.adapter.PaymentResult;
import com.motoshop.pattern.structural.decorator.AccessoryDecorator;
import com.motoshop.pattern.structural.decorator.BaseVehiclePrice;
import com.motoshop.pattern.structural.decorator.InsuranceDecorator;
import com.motoshop.pattern.structural.decorator.PriceComponent;
import com.motoshop.pattern.structural.decorator.PromotionDecorator;
import com.motoshop.pattern.structural.decorator.RegistrationFeeDecorator;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.AccessoryRepository;
import com.motoshop.repository.InsurancePackageRepository;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.PromotionRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.repository.VehicleVariantRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <h3>Design Pattern: Facade (Structural)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Luồng đặt hàng (checkout) gồm 7 bước phức tạp liên quan đến nhiều
 * thành phần và pattern khác nhau: kiểm tra hợp lệ, dựng đơn hàng, tính tổng tiền lăn bánh,
 * thanh toán qua cổng, khởi tạo trạng thái, lưu đơn + trừ tồn kho và phát sự kiện.
 * Nếu để Controller tự điều phối sẽ vi phạm MVC và gắn kết chặt chẽ.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code CheckoutFacade}: Facade cung cấp giao diện đơn giản {@link #placeOrder(CheckoutRequest)}
 *   che giấu sự phối hợp giữa Chain of Responsibility, Builder, Decorator, Adapter, State,
 *   Repository và EventPublisher.</li>
 *   <li>{@code CheckoutController}: Client chỉ gọi duy nhất {@code CheckoutFacade}.</li>
 * </ul>
 */
@Service
public class CheckoutFacade {

    private final UserRepository userRepository;
    private final VehicleVariantRepository variantRepository;
    private final AccessoryRepository accessoryRepository;
    private final InsurancePackageRepository insuranceRepository;
    private final PromotionRepository promotionRepository;
    private final OrderRepository orderRepository;
    private final PaymentGatewayRegistry paymentGatewayRegistry;
    private final CachedVehicleCatalogProxy catalogProxy;
    private final ApplicationEventPublisher eventPublisher;

    public CheckoutFacade(UserRepository userRepository,
                          VehicleVariantRepository variantRepository,
                          AccessoryRepository accessoryRepository,
                          InsurancePackageRepository insuranceRepository,
                          PromotionRepository promotionRepository,
                          OrderRepository orderRepository,
                          PaymentGatewayRegistry paymentGatewayRegistry,
                          CachedVehicleCatalogProxy catalogProxy,
                          ApplicationEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.variantRepository = variantRepository;
        this.accessoryRepository = accessoryRepository;
        this.insuranceRepository = insuranceRepository;
        this.promotionRepository = promotionRepository;
        this.orderRepository = orderRepository;
        this.paymentGatewayRegistry = paymentGatewayRegistry;
        this.catalogProxy = catalogProxy;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public CheckoutOptionsDto getCheckoutOptions() {
        List<QuoteOptionsDto.AccessoryOptionDto> accessories = accessoryRepository
                .findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(a -> new QuoteOptionsDto.AccessoryOptionDto(a.getId(), a.getName(), a.getPrice()))
                .toList();

        List<QuoteOptionsDto.InsuranceOptionDto> insurances = insuranceRepository
                .findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(i -> new QuoteOptionsDto.InsuranceOptionDto(i.getId(), i.getName(), i.getPrice()))
                .toList();

        Map<String, String> provinces = new LinkedHashMap<>();
        provinces.put("HA_NOI", "Hà Nội (5%)");
        provinces.put("TP_HCM", "TP. Hồ Chí Minh (5%)");
        provinces.put("DA_NANG", "Đà Nẵng (2%)");
        provinces.put("HAI_PHONG", "Hải Phòng (2%)");
        provinces.put("CAN_THO", "Cần Thơ (2%)");
        provinces.put("KHAC", "Tỉnh / thành khác (2%)");

        return new CheckoutOptionsDto(
                accessories,
                insurances,
                Map.copyOf(provinces),
                PaymentMethod.values(),
                ShopConfig.getInstance().getDepositPercent()
        );
    }

    /**
     * Thuc hien dat hang tron goi theo 7 buoc:
     * 1) Chain of Responsibility -> 2) Builder -> 3) Decorator -> 4) Adapter
     * -> 5) State -> 6) Luu DB & giu cho ton kho -> 7) Phat su kien OrderCreatedEvent.
     */
    @Transactional
    public OrderConfirmationDto placeOrder(CheckoutRequest request) {
        if (request == null) {
            throw new OrderValidationException("Yêu cầu đặt hàng không hợp lệ.");
        }

        User customer = userRepository.findByEmail(
                        request.customerEmail() != null ? request.customerEmail().trim().toLowerCase() : "")
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản khách hàng."));

        List<OrderValidationContext.RequestedItem> requestedItems = resolveRequestedItems(request.items());
        List<Accessory> accessories = (request.accessoryIds() == null || request.accessoryIds().isEmpty())
                ? List.of()
                : accessoryRepository.findAllById(request.accessoryIds());
        InsurancePackage insurance = request.insuranceId() != null
                ? insuranceRepository.findById(request.insuranceId()).orElse(null)
                : null;
        Promotion promotion = (request.promotionCode() != null && !request.promotionCode().isBlank())
                ? promotionRepository.findByCodeIgnoreCase(request.promotionCode().trim()).orElse(null)
                : null;

        // Buoc 3 (tinh tong bang Decorator de cung cap so lieu cho Chain & Builder)
        BigDecimal totalPrice = calculateTotalWithDecorator(
                requestedItems, request.province(), accessories, insurance, promotion);
        BigDecimal depositAmount = resolveDepositAmount(totalPrice, request.payFull(), request.customDepositAmount());

        // Buoc 1: Chay chuoi kiem tra Chain of Responsibility
        OrderValidationContext validationContext = new OrderValidationContext();
        validationContext.setCustomer(customer);
        validationContext.setItems(requestedItems);
        validationContext.setPromotionCode(request.promotionCode());
        validationContext.setPromotion(promotion);
        validationContext.setReferenceDate(LocalDate.now());
        validationContext.setTotalPrice(totalPrice);
        validationContext.setDepositAmount(depositAmount);
        validationContext.setPayFull(request.payFull());
        validationContext.setPaymentMethod(request.paymentMethod());

        OrderValidationHandler chain = OrderValidationChainFactory.createDefaultChain();
        chain.handle(validationContext);

        // Buoc 2: Dung don hang bang OrderBuilder
        OrderBuilder builder = new OrderBuilder()
                .forCustomer(customer)
                .withAccessories(accessories)
                .withInsurance(insurance)
                .withPromotion(promotion)
                .withProvince(request.province())
                .withPaymentMethod(request.paymentMethod())
                .withTotalPrice(totalPrice)
                .withDepositAmount(depositAmount);
        for (OrderValidationContext.RequestedItem item : requestedItems) {
            builder.addVehicle(item.variant(), item.quantity());
        }
        Order order = builder.build();

        // Buoc 5: Khoi tao trang thai don bang State
        OrderState initialState = OrderStateFactory.fromStatus(OrderStatus.PENDING);
        order.setStatus(initialState.getStatus());

        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setFromStatus(null);
        history.setToStatus(initialState.getStatus());
        history.setChangedBy(customer.getEmail());
        history.setChangedAt(LocalDateTime.now());
        order.getStatusHistories().add(history);

        // Buoc 6a: Luu don de co orderId truyen qua cong thanh toan
        Order savedOrder = orderRepository.save(order);

        // Buoc 4: Goi cong thanh toan mo phong qua Adapter
        PaymentGateway gateway = paymentGatewayRegistry.getGateway(request.paymentMethod());
        PaymentResult paymentResult = gateway.pay(new PaymentRequest(
                savedOrder.getId(),
                depositAmount,
                customer.getEmail(),
                "Thanh toán đơn hàng MotoShop #" + savedOrder.getId()
        ));
        if (!paymentResult.success()) {
            throw new PaymentFailedException("Thanh toán thất bại: " + paymentResult.message());
        }

        Payment payment = new Payment();
        payment.setOrder(savedOrder);
        payment.setGateway(request.paymentMethod());
        payment.setAmount(depositAmount);
        payment.setStatus(request.paymentMethod() == PaymentMethod.CASH_AT_STORE
                ? PaymentStatus.PENDING : PaymentStatus.SUCCESS);
        payment.setTransactionRef(paymentResult.transactionRef());
        savedOrder.getPayments().add(payment);

        // Buoc 6b: Giu cho ton kho & lam moi cache Proxy
        for (OrderValidationContext.RequestedItem item : requestedItems) {
            VehicleVariant variant = item.variant();
            variant.setStockQty(variant.getStockQty() - item.quantity());
            variantRepository.save(variant);
        }
        savedOrder = orderRepository.save(savedOrder);
        catalogProxy.evictAll();

        // Buoc 7: Phat su kien OrderCreatedEvent (Observer)
        eventPublisher.publishEvent(new OrderCreatedEvent(
                savedOrder.getId(),
                customer.getId(),
                customer.getEmail(),
                savedOrder.getTotalPrice(),
                savedOrder.getDepositAmount()
        ));

        return new OrderConfirmationDto(
                savedOrder.getId(),
                savedOrder.getStatus(),
                savedOrder.getTotalPrice(),
                savedOrder.getDepositAmount(),
                savedOrder.getPaymentMethod(),
                paymentResult.transactionRef(),
                paymentResult.message()
        );
    }

    private List<OrderValidationContext.RequestedItem> resolveRequestedItems(List<CheckoutRequest.CartItemLine> lines) {
        if (lines == null || lines.isEmpty()) {
            return List.of();
        }
        List<OrderValidationContext.RequestedItem> resolved = new ArrayList<>();
        for (CheckoutRequest.CartItemLine line : lines) {
            VehicleVariant variant = variantRepository.findById(line.variantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiên bản xe #" + line.variantId()));
            resolved.add(new OrderValidationContext.RequestedItem(variant, line.quantity()));
        }
        return resolved;
    }

    private BigDecimal calculateTotalWithDecorator(List<OrderValidationContext.RequestedItem> items,
                                                   String province,
                                                   List<Accessory> accessories,
                                                   InsurancePackage insurance,
                                                   Promotion promotion) {
        BigDecimal vehicleSubtotal = BigDecimal.ZERO;
        for (OrderValidationContext.RequestedItem item : items) {
            VehicleVariant vv = item.variant();
            BigDecimal base = (vv.getVehicle() != null && vv.getVehicle().getBasePrice() != null)
                    ? vv.getVehicle().getBasePrice() : BigDecimal.ZERO;
            BigDecimal adj = vv.getPriceAdjustment() != null ? vv.getPriceAdjustment() : BigDecimal.ZERO;
            vehicleSubtotal = vehicleSubtotal.add(base.add(adj).multiply(BigDecimal.valueOf(item.quantity())));
        }

        PriceComponent price = new BaseVehiclePrice("Xe đặt mua", vehicleSubtotal, BigDecimal.ZERO);
        price = new RegistrationFeeDecorator(price, province);
        price = new AccessoryDecorator(price, accessories);
        price = new InsuranceDecorator(price, insurance);
        price = new PromotionDecorator(price, promotion);
        return price.getPrice();
    }

    private BigDecimal resolveDepositAmount(BigDecimal totalPrice, boolean payFull, BigDecimal customDepositAmount) {
        if (customDepositAmount != null) {
            return customDepositAmount.setScale(0, RoundingMode.HALF_UP);
        }
        if (payFull) {
            return totalPrice;
        }
        return totalPrice.multiply(ShopConfig.getInstance().getDepositPercent())
                .setScale(0, RoundingMode.HALF_UP);
    }
}
