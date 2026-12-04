package com.motoshop.service.impl;

import com.motoshop.config.CacheConfig;
import com.motoshop.dto.HomeSummaryDto;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import com.motoshop.repository.BrandRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.service.HomeService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Cai dat dich vu tong hop du lieu trang chu, cache TTL qua Redis/Caffeine.
 */
@Service
public class HomeServiceImpl implements HomeService {

    private final VehicleRepository vehicleRepository;
    private final BrandRepository brandRepository;

    public HomeServiceImpl(VehicleRepository vehicleRepository, BrandRepository brandRepository) {
        this.vehicleRepository = vehicleRepository;
        this.brandRepository = brandRepository;
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.CACHE_HOME_SUMMARY, key = "'summary'")
    @Transactional(readOnly = true)
    public HomeSummaryDto getHomeSummary() {
        long total = vehicleRepository.countByStatus(VehicleStatus.ACTIVE);
        long motorbikes = vehicleRepository.countByVehicleTypeAndStatus(VehicleType.MOTORBIKE, VehicleStatus.ACTIVE);
        long scooters = vehicleRepository.countByVehicleTypeAndStatus(VehicleType.SCOOTER, VehicleStatus.ACTIVE);
        long brands = brandRepository.count();

        List<HomeSummaryDto.VehicleCardDto> featured = vehicleRepository.findByStatus(VehicleStatus.ACTIVE)
                .stream()
                .limit(6)
                .map(v -> new HomeSummaryDto.VehicleCardDto(
                        v.getId(),
                        v.getName(),
                        v.getBrand().getName(),
                        v.getVehicleType().getDisplayName(),
                        v.getBasePrice(),
                        v.getEngineCc(),
                        v.getImageUrl()
                ))
                .toList();

        return new HomeSummaryDto(total, motorbikes, scooters, brands, featured);
    }
}
