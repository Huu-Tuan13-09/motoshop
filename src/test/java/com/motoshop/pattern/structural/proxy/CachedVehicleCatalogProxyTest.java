package com.motoshop.pattern.structural.proxy;

import com.motoshop.config.CacheConfig;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.VehicleDetailDto;
import com.motoshop.dto.VehicleFilterDto;
import com.motoshop.dto.VehicleSummaryDto;
import com.motoshop.model.entity.Brand;
import com.motoshop.model.entity.Category;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import com.motoshop.pattern.structural.composite.CategoryComponent;
import com.motoshop.repository.BrandRepository;
import com.motoshop.repository.CategoryRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.repository.VehicleVariantRepository;
import com.motoshop.service.impl.VehicleCatalogServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit test cho pattern Proxy ({@link CachedVehicleCatalogProxy}) dung Spring CacheManager (TTL + Eviction).
 */
@ExtendWith(MockitoExtension.class)
class CachedVehicleCatalogProxyTest {

    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private BrandRepository brandRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private VehicleVariantRepository vehicleVariantRepository;

    private CachedVehicleCatalogProxy proxy;

    @BeforeEach
    void setUp() {
        CacheManager cacheManager = new CacheConfig().caffeineCacheManager();
        VehicleCatalogServiceImpl realService = new VehicleCatalogServiceImpl(
                vehicleRepository, brandRepository, categoryRepository, vehicleVariantRepository);
        proxy = new CachedVehicleCatalogProxy(realService, cacheManager);
    }

    @Test
    void getVehicleDetailHitsRepositoryOnceForRepeatedCallsUntilEvicted() {
        Motorbike wave = sampleMotorbike(1L, "Honda Wave Alpha");
        when(vehicleRepository.findWithDetailsById(1L)).thenReturn(Optional.of(wave));

        VehicleDetailDto first = proxy.getVehicleDetail(1L);
        VehicleDetailDto second = proxy.getVehicleDetail(1L);

        assertSame(first, second);
        assertEquals("Honda Wave Alpha", first.name());
        verify(vehicleRepository, times(1)).findWithDetailsById(1L);

        proxy.evictAll();
        wave.setName("Honda Wave Alpha 2026");
        VehicleDetailDto third = proxy.getVehicleDetail(1L);

        assertEquals("Honda Wave Alpha 2026", third.name());
        verify(vehicleRepository, times(2)).findWithDetailsById(1L);
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchVehiclesCursorCachesSameFilterAndEvictsWhenCleared() {
        Motorbike wave = sampleMotorbike(1L, "Honda Wave Alpha");
        when(vehicleRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(wave)));

        VehicleFilterDto filter = new VehicleFilterDto("Wave", VehicleType.MOTORBIKE, null, null, null, null, null, null, null);
        CursorPageDto<VehicleSummaryDto> r1 = proxy.searchVehiclesCursor(filter, null, 6);
        CursorPageDto<VehicleSummaryDto> r2 = proxy.searchVehiclesCursor(filter, null, 6);

        assertSame(r1, r2);
        assertEquals(1, r1.items().size());
        verify(vehicleRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));

        proxy.evictAll();
        proxy.searchVehiclesCursor(filter, null, 6);
        verify(vehicleRepository, times(2)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void categoryTreeIsCachedUntilEvicted() {
        Category root = new Category();
        root.setId(1L);
        root.setName("Xe số");
        when(categoryRepository.findAll()).thenReturn(List.of(root));
        when(vehicleRepository.countGroupedByCategoryAndStatus(VehicleStatus.ACTIVE))
                .thenReturn(List.<Object[]>of(new Object[]{1L, 3L}));

        CategoryComponent tree1 = proxy.getCategoryTree();
        CategoryComponent tree2 = proxy.getCategoryTree();

        assertSame(tree1, tree2);
        assertEquals(3, tree1.getProductCount());
        verify(categoryRepository, times(1)).findAll();

        proxy.evictAll();
        proxy.getCategoryTree();
        verify(categoryRepository, times(2)).findAll();
    }

    private Motorbike sampleMotorbike(Long id, String name) {
        Brand brand = new Brand();
        brand.setId(1L);
        brand.setName("Honda");

        Category category = new Category();
        category.setId(11L);
        category.setName("Xe số phổ thông");

        Motorbike bike = new Motorbike();
        bike.setId(id);
        bike.setName(name);
        bike.setBrand(brand);
        bike.setCategory(category);
        bike.setBasePrice(new BigDecimal("18500000"));
        bike.setEngineCc(110);
        bike.setStatus(VehicleStatus.ACTIVE);
        bike.setGearCount(4);
        bike.setClutchType("Ly hợp tự động");
        return bike;
    }
}
