package com.motoshop.service.impl;

import com.motoshop.dto.PageResultDto;
import com.motoshop.dto.QuoteForm;
import com.motoshop.dto.QuoteOptionsDto;
import com.motoshop.dto.QuoteResultDto;
import com.motoshop.dto.VehicleDetailDto;
import com.motoshop.dto.VehicleFilterDto;
import com.motoshop.dto.VehicleSummaryDto;
import com.motoshop.dto.VehicleVariantDto;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Accessory;
import com.motoshop.model.entity.InsurancePackage;
import com.motoshop.model.entity.Promotion;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.pattern.behavioral.strategy.InstallmentPlan;
import com.motoshop.pattern.behavioral.strategy.InstallmentStrategy;
import com.motoshop.pattern.behavioral.strategy.InstallmentStrategyRegistry;
import com.motoshop.pattern.behavioral.strategy.InstallmentStrategyType;
import com.motoshop.pattern.creational.singleton.ShopConfig;
import com.motoshop.pattern.structural.decorator.AccessoryDecorator;
import com.motoshop.pattern.structural.decorator.BaseVehiclePrice;
import com.motoshop.pattern.structural.decorator.InsuranceDecorator;
import com.motoshop.pattern.structural.decorator.PriceComponent;
import com.motoshop.pattern.structural.decorator.PromotionDecorator;
import com.motoshop.pattern.structural.decorator.RegistrationFeeDecorator;
import com.motoshop.repository.AccessoryRepository;
import com.motoshop.repository.InsurancePackageRepository;
import com.motoshop.repository.PromotionRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.service.QuoteService;
import com.motoshop.service.VehicleCatalogService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Cai dat dich vu tinh gia lan banh (Decorator) va ke hoach tra gop (Strategy).
 */
@Service
@Transactional(readOnly = true)
public class QuoteServiceImpl implements QuoteService {

    private static final Map<String, String> PROVINCE_LABELS = buildProvinceMap();

    private final VehicleCatalogService vehicleCatalogService;
    private final VehicleRepository vehicleRepository;
    private final AccessoryRepository accessoryRepository;
    private final InsurancePackageRepository insurancePackageRepository;
    private final PromotionRepository promotionRepository;
    private final InstallmentStrategyRegistry strategyRegistry = new InstallmentStrategyRegistry();

    public QuoteServiceImpl(VehicleCatalogService vehicleCatalogService,
                            VehicleRepository vehicleRepository,
                            AccessoryRepository accessoryRepository,
                            InsurancePackageRepository insurancePackageRepository,
                            PromotionRepository promotionRepository) {
        this.vehicleCatalogService = vehicleCatalogService;
        this.vehicleRepository = vehicleRepository;
        this.accessoryRepository = accessoryRepository;
        this.insurancePackageRepository = insurancePackageRepository;
        this.promotionRepository = promotionRepository;
    }

    @Override
    public QuoteForm createDefaultForm(Long vehicleId, Long variantId) {
        QuoteForm form = new QuoteForm();
        PageResultDto<VehicleSummaryDto> activeVehicles =
                vehicleCatalogService.searchVehicles(VehicleFilterDto.empty(), 0, 48);

        Long resolvedVehicleId = vehicleId;
        if (resolvedVehicleId == null && !activeVehicles.content().isEmpty()) {
            resolvedVehicleId = activeVehicles.content().get(0).id();
        }
        form.setVehicleId(resolvedVehicleId);

        if (resolvedVehicleId != null) {
            VehicleDetailDto detail = vehicleCatalogService.getVehicleDetail(resolvedVehicleId);
            Long resolvedVariantId = resolveVariantId(detail, variantId);
            form.setVariantId(resolvedVariantId);
        }

        BigDecimal defaultRatePercent = ShopConfig.getInstance()
                .getDefaultInterestRate()
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP)
                .stripTrailingZeros();
        form.setAnnualRatePercent(defaultRatePercent);
        form.setProvince("HA_NOI");
        form.setDownPaymentPercent(20);
        form.setInstallmentMonths(12);
        form.setInstallmentType(InstallmentStrategyType.REDUCING_BALANCE);
        return form;
    }

    @Override
    public QuoteOptionsDto getQuoteOptions(Long selectedVehicleId) {
        List<VehicleSummaryDto> vehicles = vehicleRepository.findByStatus(VehicleStatus.ACTIVE)
                .stream()
                .map(v -> new VehicleSummaryDto(
                        v.getId(),
                        v.getName(),
                        v.getBrand().getName(),
                        v.getVehicleType(),
                        v.getVehicleType().getDisplayName(),
                        v.getBasePrice(),
                        v.getEngineCc(),
                        v.getImageUrl(),
                        v.getVariants().stream().mapToInt(vv -> vv.getStockQty() != null ? vv.getStockQty() : 0).sum(),
                        v.getVariants().stream().map(VehicleVariant::getColorName).distinct().toList()
                ))
                .toList();

        Long effectiveId = selectedVehicleId;
        if (effectiveId == null && !vehicles.isEmpty()) {
            effectiveId = vehicles.get(0).id();
        }

        List<VehicleVariantDto> variants = effectiveId != null
                ? vehicleCatalogService.getVehicleDetail(effectiveId).variants()
                : List.of();

        List<QuoteOptionsDto.AccessoryOptionDto> accessories = accessoryRepository
                .findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(a -> new QuoteOptionsDto.AccessoryOptionDto(a.getId(), a.getName(), a.getPrice()))
                .toList();

        List<QuoteOptionsDto.InsuranceOptionDto> insurances = insurancePackageRepository
                .findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(i -> new QuoteOptionsDto.InsuranceOptionDto(i.getId(), i.getName(), i.getPrice()))
                .toList();

        return new QuoteOptionsDto(
                vehicles,
                variants,
                accessories,
                insurances,
                PROVINCE_LABELS,
                InstallmentStrategyType.values()
        );
    }

    @Override
    public QuoteResultDto calculateQuote(QuoteForm form) {
        if (form.getVehicleId() == null) {
            throw new ResourceNotFoundException("Chưa chọn mẫu xe để tính giá.");
        }

        Vehicle vehicle = vehicleRepository.findById(form.getVehicleId())
                .filter(v -> v.getStatus() == VehicleStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mẫu xe #" + form.getVehicleId()));

        VehicleDetailDto vehicleDetail = vehicleCatalogService.getVehicleDetail(vehicle.getId());
        VehicleVariant selectedVariantEntity = resolveVariantEntity(vehicle, form.getVariantId());
        VehicleVariantDto selectedVariantDto = vehicleDetail.variants().stream()
                .filter(v -> v.id().equals(selectedVariantEntity.getId()))
                .findFirst()
                .orElseGet(() -> new VehicleVariantDto(
                        selectedVariantEntity.getId(),
                        selectedVariantEntity.getColorName(),
                        selectedVariantEntity.getColorHex(),
                        selectedVariantEntity.getPriceAdjustment(),
                        vehicle.getBasePrice().add(selectedVariantEntity.getPriceAdjustment()),
                        selectedVariantEntity.getStockQty(),
                        selectedVariantEntity.getSku()
                ));

        List<Accessory> accessories = (form.getAccessoryIds() == null || form.getAccessoryIds().isEmpty())
                ? List.of()
                : accessoryRepository.findAllById(form.getAccessoryIds());

        InsurancePackage insurance = form.getInsuranceId() != null
                ? insurancePackageRepository.findById(form.getInsuranceId()).orElse(null)
                : null;

        PromotionResolution promoResolution = resolvePromotion(form.getPromotionCode());

        String provinceCode = (form.getProvince() == null || form.getProvince().isBlank())
                ? "HA_NOI"
                : form.getProvince().trim().toUpperCase();

        // Dung Decorator tinh gia lan banh va bang ke chi tiet
        PriceComponent price = new BaseVehiclePrice(selectedVariantEntity);
        price = new RegistrationFeeDecorator(price, provinceCode);
        price = new AccessoryDecorator(price, accessories);
        price = new InsuranceDecorator(price, insurance);
        price = new PromotionDecorator(price, promoResolution.promotion());

        BigDecimal rollingPrice = price.getPrice();
        int downPercent = form.getDownPaymentPercent() != null ? form.getDownPaymentPercent() : 20;
        BigDecimal downPaymentAmount = rollingPrice
                .multiply(BigDecimal.valueOf(downPercent))
                .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);
        BigDecimal loanPrincipal = rollingPrice.subtract(downPaymentAmount).max(BigDecimal.ZERO);

        InstallmentPlan plan = null;
        if (loanPrincipal.compareTo(BigDecimal.ZERO) > 0) {
            InstallmentStrategyType strategyType = form.getInstallmentType() != null
                    ? form.getInstallmentType()
                    : InstallmentStrategyType.REDUCING_BALANCE;
            InstallmentStrategy strategy = strategyRegistry.getStrategy(strategyType);
            int months = form.getInstallmentMonths() != null ? form.getInstallmentMonths() : 12;
            double annualRate = form.getAnnualRatePercent() != null
                    ? form.getAnnualRatePercent().doubleValue() / 100.0
                    : ShopConfig.getInstance().getDefaultInterestRate().doubleValue();
            plan = strategy.calculate(loanPrincipal, months, annualRate);
        }

        return new QuoteResultDto(
                vehicleDetail,
                selectedVariantDto,
                PROVINCE_LABELS.getOrDefault(provinceCode, provinceCode),
                price.getBreakdown(),
                rollingPrice,
                downPercent,
                downPaymentAmount,
                loanPrincipal,
                plan,
                promoResolution.warning()
        );
    }

    private Long resolveVariantId(VehicleDetailDto detail, Long requestedVariantId) {
        if (detail.variants().isEmpty()) {
            return null;
        }
        if (requestedVariantId != null) {
            for (VehicleVariantDto v : detail.variants()) {
                if (v.id().equals(requestedVariantId)) {
                    return v.id();
                }
            }
        }
        return detail.variants().get(0).id();
    }

    private VehicleVariant resolveVariantEntity(Vehicle vehicle, Long requestedVariantId) {
        if (vehicle.getVariants().isEmpty()) {
            VehicleVariant synthetic = new VehicleVariant();
            synthetic.setVehicle(vehicle);
            synthetic.setColorName("Tiêu chuẩn");
            synthetic.setPriceAdjustment(BigDecimal.ZERO);
            synthetic.setStockQty(0);
            synthetic.setSku("DEFAULT");
            return synthetic;
        }
        if (requestedVariantId != null) {
            for (VehicleVariant vv : vehicle.getVariants()) {
                if (vv.getId().equals(requestedVariantId)) {
                    return vv;
                }
            }
        }
        return vehicle.getVariants().get(0);
    }

    private PromotionResolution resolvePromotion(String rawCode) {
        if (rawCode == null || rawCode.isBlank()) {
            return new PromotionResolution(null, null);
        }
        String code = rawCode.trim();
        Promotion found = promotionRepository.findByCodeIgnoreCase(code).orElse(null);
        LocalDate today = LocalDate.now();
        if (found == null || !found.isActive()
                || (found.getValidFrom() != null && today.isBefore(found.getValidFrom()))
                || (found.getValidTo() != null && today.isAfter(found.getValidTo()))) {
            return new PromotionResolution(null,
                    "Mã khuyến mãi '" + code + "' không hợp lệ, đã ngưng áp dụng hoặc hết hạn.");
        }
        return new PromotionResolution(found, null);
    }

    private static Map<String, String> buildProvinceMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("HA_NOI", "Hà Nội (5%)");
        map.put("TP_HCM", "TP. Hồ Chí Minh (5%)");
        map.put("DA_NANG", "Đà Nẵng (2%)");
        map.put("HAI_PHONG", "Hải Phòng (2%)");
        map.put("CAN_THO", "Cần Thơ (2%)");
        map.put("KHAC", "Tỉnh / thành khác (2%)");
        return Map.copyOf(map);
    }

    private record PromotionResolution(Promotion promotion, String warning) {
    }
}
