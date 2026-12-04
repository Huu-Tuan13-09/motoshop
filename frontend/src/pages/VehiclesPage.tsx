import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, extractErrorMessage, formatCurrency } from '../api/client';
import { CategoryTree } from '../components/CategoryTree';
import { CategoryNode, CursorPageDto, VehicleDetail, VehicleSummary, VehicleType } from '../types';

interface FiltersData {
  categoryTree: CategoryNode;
  brands: { id: number; name: string }[];
  colors: string[];
  vehicleTypes: VehicleType[];
}

export const VehiclesPage: React.FC = () => {
  const [filtersMeta, setFiltersMeta] = useState<FiltersData | null>(null);
  const [items, setItems] = useState<VehicleSummary[]>([]);
  const [hasNext, setHasNext] = useState(false);
  const [paginatedMode, setPaginatedMode] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [cursorsByPage, setCursorsByPage] = useState<Record<number, number | null>>({ 1: null });
  const [totalKnownPages, setTotalKnownPages] = useState(1);
  const [hasMoreBeyondKnown, setHasMoreBeyondKnown] = useState(false);
  const [loading, setLoading] = useState(true);
  const [loadingMore, setLoadingMore] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [compareVehicles, setCompareVehicles] = useState<VehicleDetail[]>([]);
  const [compareBusyId, setCompareBusyId] = useState<number | null>(null);

  const [keyword, setKeyword] = useState('');
  const [vehicleType, setVehicleType] = useState('');
  const [brandId, setBrandId] = useState('');
  const [categoryId, setCategoryId] = useState<number | null>(null);
  const [minPrice, setMinPrice] = useState('');
  const [maxPrice, setMaxPrice] = useState('');
  const [color, setColor] = useState('');

  useEffect(() => {
    api.get<FiltersData>('/vehicles/filters').then((res) => setFiltersMeta(res.data));
    api.get<{ vehicles: VehicleDetail[] }>('/compare')
      .then((res) => setCompareVehicles(res.data.vehicles ?? []))
      .catch(() => { });
  }, []);

  const buildFilterParams = (cursor: number | null, limit: number, overrideCategory?: number | null) => {
    const cat = overrideCategory !== undefined ? overrideCategory : categoryId;
    const params: Record<string, string | number> = { limit };
    if (cursor !== null) params.cursor = cursor;
    if (keyword.trim()) params.keyword = keyword.trim();
    if (vehicleType) params.vehicleType = vehicleType;
    if (brandId) params.brandId = Number(brandId);
    if (cat !== null) params.categoryId = cat;
    if (minPrice) params.minPrice = Number(minPrice);
    if (maxPrice) params.maxPrice = Number(maxPrice);
    if (color) params.color = color;
    return params;
  };

  const fetchInitialPreview = async (overrideCategory?: number | null) => {
    setLoading(true);
    setPaginatedMode(false);
    setCurrentPage(1);
    setCursorsByPage({ 1: null });
    setTotalKnownPages(1);
    setHasMoreBeyondKnown(false);
    try {
      const res = await api.get<CursorPageDto<VehicleSummary>>('/vehicles', {
        params: buildFilterParams(null, 6, overrideCategory),
      });
      setItems(res.data.items);
      setHasNext(res.data.hasNext);
    } finally {
      setLoading(false);
    }
  };

  const discoverAheadCursors = async (
    startPage: number,
    startNextCursor: number | null,
    baseCursors: Record<number, number | null>,
    overrideCategory?: number | null
  ) => {
    const updatedCursors = { ...baseCursors };
    let pageIdx = startPage;
    let cursorToProbe = startNextCursor;
    let hasMore = startNextCursor !== null;
    const maxLookahead = startPage + 4;

    while (hasMore && cursorToProbe !== null && pageIdx < maxLookahead) {
      updatedCursors[pageIdx + 1] = cursorToProbe;
      const probeRes = await api.get<CursorPageDto<VehicleSummary>>('/vehicles', {
        params: buildFilterParams(cursorToProbe, 15, overrideCategory),
      });
      pageIdx += 1;
      hasMore = probeRes.data.hasNext && probeRes.data.nextCursor !== null;
      cursorToProbe = probeRes.data.nextCursor;
    }
    if (hasMore && cursorToProbe !== null) {
      updatedCursors[pageIdx + 1] = cursorToProbe;
    }

    setCursorsByPage(updatedCursors);
    setTotalKnownPages(pageIdx);
    setHasMoreBeyondKnown(hasMore);
  };

  const loadPagedVehicles = async (page: number, cursorsMap = cursorsByPage, overrideCategory?: number | null) => {
    const cursor = cursorsMap[page] ?? null;
    setLoadingMore(true);
    try {
      const res = await api.get<CursorPageDto<VehicleSummary>>('/vehicles', {
        params: buildFilterParams(cursor, 15, overrideCategory),
      });
      setItems(res.data.items);
      setCurrentPage(page);
      setHasNext(res.data.hasNext);

      const nextMap = { ...cursorsMap, [page]: cursor };
      if (res.data.hasNext && res.data.nextCursor !== null) {
        nextMap[page + 1] = res.data.nextCursor;
        await discoverAheadCursors(page, res.data.nextCursor, nextMap, overrideCategory);
      } else {
        setCursorsByPage(nextMap);
        setTotalKnownPages(Math.max(page, totalKnownPages));
        setHasMoreBeyondKnown(false);
      }
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } finally {
      setLoadingMore(false);
    }
  };

  const handleLoadMoreFirstTime = async () => {
    setPaginatedMode(true);
    const freshCursors: Record<number, number | null> = { 1: null };
    setCursorsByPage(freshCursors);
    await loadPagedVehicles(1, freshCursors);
  };

  useEffect(() => {
    fetchInitialPreview();
  }, [categoryId]);

  const handleFilterSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    fetchInitialPreview();
  };

  const handleReset = () => {
    setKeyword('');
    setVehicleType('');
    setBrandId('');
    setCategoryId(null);
    setMinPrice('');
    setMaxPrice('');
    setColor('');
    setTimeout(() => fetchInitialPreview(null), 0);
  };

  const handleCompare = async (id: number) => {
    setMessage(null);
    setCompareBusyId(id);
    const exists = compareVehicles.some((cv) => cv.id === id);
    try {
      const res = exists
        ? await api.delete<{ vehicles: VehicleDetail[] }>(`/compare/${id}`)
        : await api.post<{ vehicles: VehicleDetail[] }>(`/compare/${id}`);
      setCompareVehicles(res.data.vehicles ?? []);
    } catch (err) {
      setMessage(extractErrorMessage(err));
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } finally {
      setCompareBusyId(null);
    }
  };

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Danh mục xe máy</h1>
      {message && (
        <div className="alert alert-warning d-flex justify-content-between align-items-center">
          <span>{message}</span>
          <Link to="/compare" className="btn btn-sm btn-outline-dark ms-2">Mở trang so sánh</Link>
        </div>
      )}

      {compareVehicles.length > 0 && (
        <div className="card border-primary shadow-sm mb-3">
          <div className="card-body py-2 px-3 d-flex flex-wrap justify-content-between align-items-center gap-2">
            <div className="d-flex flex-wrap align-items-center gap-2">
              <strong className="text-primary small">So sánh ({compareVehicles.length}/3):</strong>
              {compareVehicles.map((cv) => (
                <span key={cv.id} className="badge bg-light text-dark border d-inline-flex align-items-center gap-1 py-1 px-2">
                  <span>{cv.name}</span>
                  <button
                    type="button"
                    className="btn-close"
                    style={{ fontSize: '0.6rem' }}
                    aria-label="Bỏ chọn"
                    onClick={() => handleCompare(cv.id)}
                  />
                </span>
              ))}
            </div>
            <Link to="/compare" className="btn btn-primary btn-sm">
              So sánh ngay ({compareVehicles.length}) →
            </Link>
          </div>
        </div>
      )}

      <div className="row g-4">
        <aside className="col-lg-3">
          <div className="card border-0 shadow-sm">
            <div className="card-header bg-white fw-bold">Danh mục xe</div>
            <div className="card-body p-2">
              {filtersMeta ? (
                <CategoryTree node={filtersMeta.categoryTree} selectedId={categoryId} onSelect={setCategoryId} />
              ) : (
                <div className="text-muted small p-2">Đang tải danh mục...</div>
              )}
            </div>
          </div>
        </aside>

        <section className="col-lg-9">
          <form onSubmit={handleFilterSubmit} className="card border-0 shadow-sm mb-3">
            <div className="card-body">
              <div className="row g-2">
                <div className="col-md-4">
                  <label className="form-label small mb-1">Từ khóa</label>
                  <input className="form-control form-control-sm" value={keyword} onChange={(e) => setKeyword(e.target.value)} placeholder="Tên xe hoặc hãng..." />
                </div>
                <div className="col-md-3">
                  <label className="form-label small mb-1">Loại xe</label>
                  <select className="form-select form-select-sm" value={vehicleType} onChange={(e) => setVehicleType(e.target.value)}>
                    <option value="">Tất cả</option>
                    <option value="MOTORBIKE">Xe số</option>
                    <option value="SCOOTER">Xe ga</option>
                  </select>
                </div>
                <div className="col-md-3">
                  <label className="form-label small mb-1">Hãng xe</label>
                  <select className="form-select form-select-sm" value={brandId} onChange={(e) => setBrandId(e.target.value)}>
                    <option value="">Tất cả hãng</option>
                    {filtersMeta?.brands.map((b) => (
                      <option key={b.id} value={b.id}>{b.name}</option>
                    ))}
                  </select>
                </div>
                <div className="col-md-2">
                  <label className="form-label small mb-1">Màu sắc</label>
                  <select className="form-select form-select-sm" value={color} onChange={(e) => setColor(e.target.value)}>
                    <option value="">Tất cả</option>
                    {filtersMeta?.colors.map((c) => (
                      <option key={c} value={c}>{c}</option>
                    ))}
                  </select>
                </div>
                <div className="col-md-4">
                  <label className="form-label small mb-1">Giá từ (₫)</label>
                  <input type="number" className="form-control form-control-sm" value={minPrice} onChange={(e) => setMinPrice(e.target.value)} placeholder="15000000" />
                </div>
                <div className="col-md-4">
                  <label className="form-label small mb-1">Giá đến (₫)</label>
                  <input type="number" className="form-control form-control-sm" value={maxPrice} onChange={(e) => setMaxPrice(e.target.value)} placeholder="100000000" />
                </div>
                <div className="col-md-4 d-flex align-items-end gap-2">
                  <button type="submit" className="btn btn-primary btn-sm flex-grow-1">Lọc kết quả</button>
                  <button type="button" className="btn btn-outline-secondary btn-sm" onClick={handleReset}>Đặt lại</button>
                </div>
              </div>
            </div>
          </form>

          {loading ? (
            <div className="text-center py-5"><div className="spinner-border text-primary" /></div>
          ) : items.length === 0 ? (
            <div className="alert alert-info">Không tìm thấy mẫu xe nào khớp với điều kiện lọc hiện tại.</div>
          ) : (
            <>
              <div className="row g-3">
                {items.map((v) => (
                  <div className="col-sm-6 col-lg-4" key={v.id}>
                    <div className="card h-100 border-0 shadow-sm">
                      <Link to={`/vehicles/${v.id}`}>
                        <img src={v.imageUrl} alt={v.name} className="card-img-top vehicle-card-img p-2" />
                      </Link>
                      <div className="card-body d-flex flex-column">
                        <div className="d-flex justify-content-between mb-2">
                          <span className="badge bg-secondary">{v.brandName}</span>
                          <span className="badge bg-light text-dark border">{v.vehicleTypeLabel}</span>
                        </div>
                        <h2 className="h6 fw-bold mb-1">
                          <Link to={`/vehicles/${v.id}`} className="text-decoration-none text-dark">{v.name}</Link>
                        </h2>
                        <div className="text-muted small mb-2">
                          {v.engineCc} cc • Tồn kho: <strong>{v.totalStock}</strong>
                        </div>
                        <div className="fw-bold text-danger fs-5 mt-auto mb-3">{formatCurrency(v.basePrice)}</div>
                        <div className="d-flex gap-2">
                          <Link to={`/vehicles/${v.id}`} className="btn btn-outline-primary btn-sm flex-grow-1">Chi tiết</Link>
                          <button
                            type="button"
                            disabled={compareBusyId === v.id}
                            className={`btn btn-sm ${compareVehicles.some((cv) => cv.id === v.id) ? 'btn-success' : 'btn-outline-secondary'}`}
                            onClick={() => handleCompare(v.id)}
                          >
                            {compareVehicles.some((cv) => cv.id === v.id) ? '✓ Đã chọn' : '+ So sánh'}
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>
                ))}
              </div>

              {!paginatedMode && hasNext && (
                <div className="text-center mt-4">
                  <button
                    type="button"
                    disabled={loadingMore}
                    className="btn btn-outline-primary"
                    onClick={handleLoadMoreFirstTime}
                  >
                    {loadingMore ? 'Đang tải...' : 'Tải thêm xe'}
                  </button>
                </div>
              )}

              {paginatedMode && (
                <nav aria-label="Phân trang danh mục xe" className="d-flex justify-content-center mt-4">
                  <ul className="motoshop-pagination mb-0">
                    <li>
                      <button
                        type="button"
                        className="page-circle"
                        aria-label="Trang đầu"
                        disabled={loadingMore || currentPage === 1}
                        onClick={() => loadPagedVehicles(1)}
                      >
                        &laquo;
                      </button>
                    </li>
                    <li>
                      <button
                        type="button"
                        className="page-circle"
                        aria-label="Trang trước"
                        disabled={loadingMore || currentPage === 1}
                        onClick={() => loadPagedVehicles(currentPage - 1)}
                      >
                        &lsaquo;
                      </button>
                    </li>

                    {(() => {
                      const start = Math.max(1, Math.min(currentPage - 2, totalKnownPages - 4));
                      const end = Math.min(totalKnownPages, start + 4);
                      const pages: number[] = [];
                      for (let p = start; p <= end; p++) pages.push(p);
                      return pages.map((p) => (
                        <li key={p}>
                          <button
                            type="button"
                            disabled={loadingMore}
                            className={`page-circle ${p === currentPage ? 'active' : ''}`}
                            onClick={() => loadPagedVehicles(p)}
                          >
                            {p}
                          </button>
                        </li>
                      ));
                    })()}

                    <li>
                      <button
                        type="button"
                        className="page-circle"
                        aria-label="Trang sau"
                        disabled={loadingMore || (currentPage >= totalKnownPages && !hasMoreBeyondKnown)}
                        onClick={() => loadPagedVehicles(currentPage + 1)}
                      >
                        &rsaquo;
                      </button>
                    </li>
                    <li>
                      <button
                        type="button"
                        className="page-circle"
                        aria-label="Trang cuối"
                        disabled={loadingMore || (currentPage === totalKnownPages && !hasMoreBeyondKnown)}
                        onClick={() => loadPagedVehicles(hasMoreBeyondKnown ? totalKnownPages + 1 : totalKnownPages)}
                      >
                        &raquo;
                      </button>
                    </li>
                  </ul>
                </nav>
              )}
            </>
          )}
        </section>
      </div>
    </div>
  );
};
