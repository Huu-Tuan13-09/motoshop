package com.motoshop.pattern.structural.proxy;

import com.motoshop.dto.BrandOptionDto;
import com.motoshop.dto.PageResultDto;
import com.motoshop.dto.VehicleDetailDto;
import com.motoshop.dto.VehicleFilterDto;
import com.motoshop.dto.VehicleSummaryDto;
import com.motoshop.pattern.structural.composite.CategoryComponent;
import com.motoshop.service.VehicleCatalogService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <h3>Design Pattern: Proxy (Structural)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Trang danh mục và chi tiết xe là những trang có lượng truy cập đọc cao nhất.
 * Nếu mọi lượt tải trang đều truy vấn lại DB và dựng lại cây danh mục thì sẽ gây tải không cần thiết.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@link VehicleCatalogService}: Subject interface chung cho cả dịch vụ thật và proxy.</li>
 *   <li>{@link com.motoshop.service.impl.VehicleCatalogServiceImpl}: RealSubject thực hiện truy vấn JPA thực tế.</li>
 *   <li>{@code CachedVehicleCatalogProxy}: Protection/Caching Proxy cài đặt cùng interface,
 *   lưu cache trong bộ nhớ cho danh sách lọc, chi tiết xe, cây danh mục; tự động xóa cache khi Admin
 *   thêm, sửa, nhân bản hoặc xóa xe thông qua {@link #evictAll()}.</li>
 * </ul>
 */
@Primary
@Service
public class CachedVehicleCatalogProxy implements VehicleCatalogService {

    private final VehicleCatalogService target;
    private final Map<SearchCacheKey, PageResultDto<VehicleSummaryDto>> searchCache = new ConcurrentHashMap<>();
    private final Map<Long, VehicleDetailDto> detailCache = new ConcurrentHashMap<>();
    private volatile CategoryComponent categoryTreeCache;
    private volatile List<BrandOptionDto> brandsCache;
    private volatile List<String> colorsCache;

    public CachedVehicleCatalogProxy(@Qualifier("vehicleCatalogServiceImpl") VehicleCatalogService target) {
        this.target = target;
    }

    @Override
    public PageResultDto<VehicleSummaryDto> searchVehicles(VehicleFilterDto filter, int page, int size) {
        VehicleFilterDto normalized = (filter == null ? VehicleFilterDto.empty() : filter).normalized();
        SearchCacheKey key = new SearchCacheKey(normalized, Math.max(0, page), Math.max(1, Math.min(size, 48)));
        return searchCache.computeIfAbsent(key, k -> target.searchVehicles(k.filter(), k.page(), k.size()));
    }

    @Override
    public VehicleDetailDto getVehicleDetail(Long id) {
        if (id == null) {
            return target.getVehicleDetail(null);
        }
        return detailCache.computeIfAbsent(id, target::getVehicleDetail);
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
        CategoryComponent cached = categoryTreeCache;
        if (cached == null) {
            synchronized (this) {
                cached = categoryTreeCache;
                if (cached == null) {
                    cached = target.getCategoryTree();
                    categoryTreeCache = cached;
                }
            }
        }
        return cached;
    }

    @Override
    public List<BrandOptionDto> getAllBrands() {
        List<BrandOptionDto> cached = brandsCache;
        if (cached == null) {
            synchronized (this) {
                cached = brandsCache;
                if (cached == null) {
                    cached = target.getAllBrands();
                    brandsCache = cached;
                }
            }
        }
        return cached;
    }

    @Override
    public List<String> getAvailableColors() {
        List<String> cached = colorsCache;
        if (cached == null) {
            synchronized (this) {
                cached = colorsCache;
                if (cached == null) {
                    cached = target.getAvailableColors();
                    colorsCache = cached;
                }
            }
        }
        return cached;
    }

    /**
     * Xoa toan bo cache catalog khi Admin them/sua/nhan ban/xoa xe.
     */
    public void evictAll() {
        searchCache.clear();
        detailCache.clear();
        categoryTreeCache = null;
        brandsCache = null;
        colorsCache = null;
    }

    private record SearchCacheKey(VehicleFilterDto filter, int page, int size) {
    }
}
