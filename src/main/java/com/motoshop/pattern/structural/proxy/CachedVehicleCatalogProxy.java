package com.motoshop.pattern.structural.proxy;

import com.motoshop.config.CacheConfig;
import com.motoshop.dto.BrandOptionDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.PageResultDto;
import com.motoshop.dto.VehicleDetailDto;
import com.motoshop.dto.VehicleFilterDto;
import com.motoshop.dto.VehicleSummaryDto;
import com.motoshop.pattern.structural.composite.CategoryComponent;
import com.motoshop.service.VehicleCatalogService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <h3>Design Pattern: Proxy (Structural)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Trang danh mục và chi tiết xe có tần suất đọc cao.
 * Proxy sử dụng Spring {@link CacheManager} (Redis TTL ở Production/MySQL, Caffeine TTL/maxSize ở Dev/Test)
 * để tránh rò rỉ bộ nhớ, hỗ trợ TTL và chia sẻ cache đa node khi scale ngang.</p>
 */
@Primary
@Service
public class CachedVehicleCatalogProxy implements VehicleCatalogService {

    private final VehicleCatalogService target;
    private final CacheManager cacheManager;

    public CachedVehicleCatalogProxy(@Qualifier("vehicleCatalogServiceImpl") VehicleCatalogService target,
                                     CacheManager cacheManager) {
        this.target = target;
        this.cacheManager = cacheManager;
    }

    @Override
    @SuppressWarnings("unchecked")
    public PageResultDto<VehicleSummaryDto> searchVehicles(VehicleFilterDto filter, int page, int size) {
        VehicleFilterDto normalized = (filter == null ? VehicleFilterDto.empty() : filter).normalized();
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 48));
        String key = buildSearchKey(normalized, safePage, safeSize);

        Cache cache = cacheManager.getCache(CacheConfig.CACHE_CATALOG_SEARCH);
        if (cache != null) {
            PageResultDto<VehicleSummaryDto> cached = cache.get(key, PageResultDto.class);
            if (cached != null) {
                return cached;
            }
        }
        PageResultDto<VehicleSummaryDto> fresh = target.searchVehicles(normalized, safePage, safeSize);
        if (cache != null) {
            cache.put(key, fresh);
        }
        return fresh;
    }

    @Override
    @SuppressWarnings("unchecked")
    public CursorPageDto<VehicleSummaryDto> searchVehiclesCursor(VehicleFilterDto filter, Long cursor, int limit) {
        VehicleFilterDto normalized = (filter == null ? VehicleFilterDto.empty() : filter).normalized();
        int safeLimit = Math.max(1, Math.min(limit, 48));
        String key = "cursor|" + buildSearchKey(normalized, cursor != null ? cursor.intValue() : 0, safeLimit)
                + "|" + Objects.toString(cursor, "");

        Cache cache = cacheManager.getCache(CacheConfig.CACHE_CATALOG_SEARCH);
        if (cache != null) {
            CursorPageDto<VehicleSummaryDto> cached = cache.get(key, CursorPageDto.class);
            if (cached != null) {
                return cached;
            }
        }
        CursorPageDto<VehicleSummaryDto> fresh = target.searchVehiclesCursor(normalized, cursor, safeLimit);
        if (cache != null) {
            cache.put(key, fresh);
        }
        return fresh;
    }

    @Override
    public VehicleDetailDto getVehicleDetail(Long id) {
        if (id == null) {
            return target.getVehicleDetail(null);
        }
        Cache cache = cacheManager.getCache(CacheConfig.CACHE_CATALOG_DETAIL);
        if (cache != null) {
            VehicleDetailDto cached = cache.get(id, VehicleDetailDto.class);
            if (cached != null) {
                return cached;
            }
        }
        VehicleDetailDto fresh = target.getVehicleDetail(id);
        if (cache != null) {
            cache.put(id, fresh);
        }
        return fresh;
    }

    @Override
    public List<VehicleDetailDto> getVehiclesForComparison(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream()
                .map(this::getVehicleDetail)
                .toList();
    }

    @Override
    public CategoryComponent getCategoryTree() {
        Cache cache = cacheManager.getCache(CacheConfig.CACHE_CATALOG_TREE);
        if (cache != null) {
            CategoryComponent cached = cache.get("tree", CategoryComponent.class);
            if (cached != null) {
                return cached;
            }
        }
        CategoryComponent fresh = target.getCategoryTree();
        if (cache != null) {
            cache.put("tree", fresh);
        }
        return fresh;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<BrandOptionDto> getAllBrands() {
        Cache cache = cacheManager.getCache(CacheConfig.CACHE_CATALOG_BRANDS);
        if (cache != null) {
            List<BrandOptionDto> cached = cache.get("all", List.class);
            if (cached != null) {
                return cached;
            }
        }
        List<BrandOptionDto> fresh = target.getAllBrands();
        if (cache != null) {
            cache.put("all", fresh);
        }
        return fresh;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> getAvailableColors() {
        Cache cache = cacheManager.getCache(CacheConfig.CACHE_CATALOG_COLORS);
        if (cache != null) {
            List<String> cached = cache.get("all", List.class);
            if (cached != null) {
                return cached;
            }
        }
        List<String> fresh = target.getAvailableColors();
        if (cache != null) {
            cache.put("all", fresh);
        }
        return fresh;
    }

    /**
     * Xoa toan bo cache catalog trong Redis/Caffeine khi du lieu xe/kho/danh muc thay doi.
     */
    public void evictAll() {
        clearCache(CacheConfig.CACHE_CATALOG_SEARCH);
        clearCache(CacheConfig.CACHE_CATALOG_DETAIL);
        clearCache(CacheConfig.CACHE_CATALOG_TREE);
        clearCache(CacheConfig.CACHE_CATALOG_BRANDS);
        clearCache(CacheConfig.CACHE_CATALOG_COLORS);
        clearCache(CacheConfig.CACHE_HOME_SUMMARY);
    }

    private void clearCache(String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.clear();
        }
    }

    private String buildSearchKey(VehicleFilterDto f, int page, int size) {
        return Objects.toString(f.keyword(), "") + "|"
                + Objects.toString(f.vehicleType(), "") + "|"
                + Objects.toString(f.brandId(), "") + "|"
                + Objects.toString(f.categoryId(), "") + "|"
                + Objects.toString(f.minPrice(), "") + "|"
                + Objects.toString(f.maxPrice(), "") + "|"
                + Objects.toString(f.minCc(), "") + "|"
                + Objects.toString(f.maxCc(), "") + "|"
                + Objects.toString(f.color(), "") + "|"
                + page + "|" + size;
    }
}
