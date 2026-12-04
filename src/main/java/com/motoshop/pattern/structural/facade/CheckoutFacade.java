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
import com.motoshop.service.impl.IdempotencyService;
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
import java.util.Optional;

/**
 * <h3>Design Pattern: Facade (Structural)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Luồng đặt hàng production gồm kiểm tra idempotency,
 * kiểm tra hợp lệ (Chain), tính giá (Decorator), dựng đơn (Builder), khóa/trừ tồn kho nguyên tử,
 * khởi tạo thanh toán (Adapter), khởi tạo trạng thái (State) và phát sự kiện (Observer).</p>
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
    private final IdempotencyService idempotencyService;

    public CheckoutFacade(UserRepository userRepository,
                          VehicleVariantRepository variantRepository,
                          AccessoryRepository accessoryRepository,
                          InsurancePackageRepository insuranceRepository,
                          PromotionRepository promotionRepository,
                          OrderRepository orderRepository,
                          PaymentGatewayRegistry paymentGatewayRegistry,
                          CachedVehicleCatalogProxy catalogProxy,
                          ApplicationEventPublisher eventPublisher,
                          IdempotencyService idempotencyService) {
        this.userRepository = userRepository;
        this.variantRepository = variantRepository;
        this.accessoryRepository = accessoryRepository;
        this.insuranceRepository = insuranceRepository;
        this.promotionRepository = promotionRepository;
        this.orderRepository = orderRepository;
        this.paymentGatewayRegistry = paymentGatewayRegistry;
        this.catalogProxy = catalogProxy;
        this.eventPublisher = eventPublisher;
        this.idempotencyService = idempotencyService;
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

    @Transactional
    public OrderConfirmationDto placeOrder(CheckoutRequest request) {
        if (request == null) {
            throw new OrderValidationException("Yêu cầu đặt hàng không hợp lệ.");
        }

        // Buoc 0: Kiem tra Idempotency-Key chong dat trung lap
        Optional<OrderConfirmationDto> existing = idempotencyService.findExisting(request.idempotencyKey(), request);
        if (existing.isPresent()) {
            return existing.get();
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

        // Buoc 3 (Decorator tinh gia)
        BigDecimal totalPrice = calculateTotalWithDecorator(
                requestedItems, request.province(), accessories, insurance, promotion);
        BigDecimal depositAmount = resolveDepositAmount(totalPrice, request.payFull(), request.customDepositAmount());

        // Buoc 1: Chain of Responsibility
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

        // Buoc 2: OrderBuilder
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

        // Buoc 5: State
        OrderState initialState = OrderStateFactory.fromStatus(OrderStatus.PENDING);
        order.setStatus(initialState.getStatus());

        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setFromStatus(null);
        history.setToStatus(initialState.getStatus());
        history.setChangedBy(customer.getEmail());
        history.setChangedAt(LocalDateTime.now());
        order.getStatusHistories().add(history);

        // Buoc 6a: Tru ton kho nguyen tu (Atomic SQL Update) & luot dung khuyen mai
        for (OrderValidationContext.RequestedItem item : requestedItems) {
            VehicleVariant variant = item.variant();
            int updatedRows = variantRepository.decrementStockAtomically(variant.getId(), item.quantity());
            if (updatedRows == 0) {
                throw new OrderValidationException(
                        "Xe " + variant.getVehicle().getName() + " (" + variant.getColorName()
                                + ") vừa hết hàng hoặc không đủ số lượng tồn kho.");
            }
        }
        if (promotion != null) {
            int promoUpdated = promotionRepository.incrementUsageIfAvailable(promotion.getId());
            if (promoUpdated == 0) {
                throw new OrderValidationException("Mã khuyến mãi '" + promotion.getCode() + "' đã hết lượt sử dụng.");
            }
        }

        Order savedOrder = orderRepository.save(order);

        // Buoc 4: Khoi tao giao dich qua cong thanh toan thuc te (Adapter)
        PaymentGateway gateway = paymentGatewayRegistry.getGateway(request.paymentMethod());
        PaymentResult paymentResult = gateway.pay(new PaymentRequest(
                savedOrder.getId(),
                depositAmount,
                customer.getEmail(),
                "Thanh toán đơn hàng MotoShop #" + savedOrder.getId(),
                request.clientIp(),
                request.idempotencyKey()
        ));
        if (!paymentResult.success()) {
            throw new PaymentFailedException("Thanh toán thất bại: " + paymentResult.message());
        }

        Payment payment = new Payment();
        payment.setOrder(savedOrder);
        payment.setGateway(request.paymentMethod());
        payment.setAmount(depositAmount);
        payment.setStatus(paymentResult.status());
        payment.setTransactionRef(paymentResult.transactionRef());
        payment.setProviderOrderId(paymentResult.providerOrderId());
        payment.setPaymentUrl(paymentResult.paymentUrl());
        payment.setIdempotencyKey(request.idempotencyKey() != null && !request.idempotencyKey().isBlank()
                ? request.idempotencyKey().trim()
                : null);
        payment.setUpdatedAt(LocalDateTime.now());
        savedOrder.getPayments().add(payment);

        savedOrder = orderRepository.save(savedOrder);
        catalogProxy.evictAll();

        OrderConfirmationDto confirmation = new OrderConfirmationDto(
                savedOrder.getId(),
                savedOrder.getStatus(),
                savedOrder.getTotalPrice(),
                savedOrder.getDepositAmount(),
                savedOrder.getPaymentMethod(),
                payment.getStatus(),
                paymentResult.transactionRef(),
                paymentResult.paymentUrl(),
                paymentResult.message()
        );

        idempotencyService.save(request.idempotencyKey(), request, confirmation);

        // Buoc 7: Observer phat su kien OrderCreatedEvent
        eventPublisher.publishEvent(new OrderCreatedEvent(
                savedOrder.getId(),
                customer.getId(),
                customer.getEmail(),
                savedOrder.getTotalPrice(),
                savedOrder.getDepositAmount()
        ));

        return confirmation;
    }

    private List<OrderValidationContext.RequestedItem> resolveRequestedItems(List<CheckoutRequest.CartItemLine> lines) {
        if (lines == null || lines.isEmpty()) {
            return List.of();
        }
        List<OrderValidationContext.RequestedItem> resolved = new ArrayList<>();
        for (CheckoutRequest.CartItemLine line : lines) {
            VehicleVariant variant = variantRepository.findByIdForUpdate(line.variantId())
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
