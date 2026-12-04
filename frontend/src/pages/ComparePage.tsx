import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, extractErrorMessage, formatCurrency } from '../api/client';
import { VehicleDetail } from '../types';

export const ComparePage: React.FC = () => {
  const [vehicles, setVehicles] = useState<VehicleDetail[]>([]);
  const [maxCount, setMaxCount] = useState(3);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = () => {
    setLoading(true);
    setError(null);
    api.get<{ vehicles: VehicleDetail[]; maxCount: number }>('/compare')
      .then((res) => {
        setVehicles(res.data.vehicles ?? []);
        setMaxCount(res.data.maxCount ?? 3);
      })
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
  }, []);

  const removeOne = async (id: number) => {
    setError(null);
    try {
      const res = await api.delete<{ vehicles: VehicleDetail[] }>(`/compare/${id}`);
      setVehicles(res.data.vehicles ?? []);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const clearAll = async () => {
    setError(null);
    try {
      await api.delete('/compare');
      setVehicles([]);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const renderPriceRange = (v: VehicleDetail) => {
    if (!v.variants || v.variants.length === 0) {
      return formatCurrency(v.basePrice);
    }
    const prices = v.variants.map((vv) => vv.effectivePrice ?? v.basePrice);
    const min = Math.min(...prices);
    const max = Math.max(...prices);
    return min === max ? formatCurrency(min) : `${formatCurrency(min)} – ${formatCurrency(max)}`;
  };

  const getTotalStock = (v: VehicleDetail) =>
    (v.variants ?? []).reduce((sum, vv) => sum + (vv.stockQty ?? 0), 0);

  if (loading) return <div className="container py-5 text-center"><div className="spinner-border" /></div>;

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
        <div>
          <h1 className="h3 fw-bold mb-0">So sánh xe máy (tối đa {maxCount} xe)</h1>
          <small className="text-muted">Lưu qua Spring Session</small>
        </div>
        <div className="d-flex gap-2">
          <Link to="/vehicles" className="btn btn-outline-primary btn-sm">+ Thêm xe để so sánh</Link>
          {vehicles.length > 0 && (
            <button type="button" className="btn btn-outline-danger btn-sm" onClick={clearAll}>Xóa tất cả</button>
          )}
        </div>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      {vehicles.length === 0 ? (
        <div className="alert alert-info d-flex justify-content-between align-items-center">
          <span>Chưa có mẫu xe nào trong danh sách so sánh.</span>
          <Link to="/vehicles" className="btn btn-primary btn-sm">Chọn xe ngay</Link>
        </div>
      ) : (
        <div className="table-responsive card border-0 shadow-sm">
          <table className="table table-bordered align-middle mb-0">
            <thead className="table-light">
              <tr>
                <th style={{ minWidth: 180 }}>Thông số</th>
                {vehicles.map((v) => (
                  <th key={v.id} className="text-center" style={{ minWidth: 220 }}>
                    <img src={v.imageUrl} alt={v.name} style={{ height: 96, objectFit: 'contain' }} className="d-block mx-auto mb-2" />
                    <div><Link to={`/vehicles/${v.id}`} className="fw-bold text-decoration-none">{v.name}</Link></div>
                    <button type="button" className="btn btn-link btn-sm text-danger p-0" onClick={() => removeOne(v.id)}>Bỏ chọn</button>
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              <tr><th>Hãng</th>{vehicles.map((v) => <td key={v.id}>{v.brandName}</td>)}</tr>
              <tr><th>Loại xe</th>{vehicles.map((v) => <td key={v.id}>{v.vehicleTypeLabel}</td>)}</tr>
              <tr><th>Giá niêm yết</th>{vehicles.map((v) => <td key={v.id} className="fw-bold text-danger">{formatCurrency(v.basePrice)}</td>)}</tr>
              <tr><th>Giá các phiên bản</th>{vehicles.map((v) => <td key={v.id} className="fw-semibold">{renderPriceRange(v)}</td>)}</tr>
              <tr><th>Tổng tồn kho</th>{vehicles.map((v) => <td key={v.id}>{getTotalStock(v)} xe</td>)}</tr>
              <tr><th>Dung tích xi-lanh</th>{vehicles.map((v) => <td key={v.id}>{v.engineCc ? `${v.engineCc} cc` : '—'}</td>)}</tr>
              <tr><th>Tiêu thụ nhiên liệu</th>{vehicles.map((v) => <td key={v.id}>{v.fuelConsumption || '—'}</td>)}</tr>
              <tr><th>Trọng lượng</th>{vehicles.map((v) => <td key={v.id}>{v.weight ? `${v.weight} kg` : '—'}</td>)}</tr>
              <tr><th>Chiều cao yên</th>{vehicles.map((v) => <td key={v.id}>{v.seatHeight ? `${v.seatHeight} mm` : '—'}</td>)}</tr>
              <tr>
                <th>Đặc trưng vận hành</th>
                {vehicles.map((v) => (
                  <td key={v.id}>
                    {v.vehicleType === 'MOTORBIKE'
                      ? `${v.gearCount ?? '—'} cấp số${v.clutchType ? ` • ${v.clutchType}` : ''}`
                      : `Cốp ${v.trunkCapacity ?? '—'} lít • Smart Key: ${v.smartKey ? 'Có' : 'Không'}`}
                  </td>
                ))}
              </tr>
              <tr><th>Số màu sắc</th>{vehicles.map((v) => <td key={v.id}>{(v.variants ?? []).length} màu</td>)}</tr>
              <tr>
                <th>Thao tác</th>
                {vehicles.map((v) => (
                  <td key={v.id}>
                    <div className="d-flex gap-2 justify-content-center">
                      <Link to={`/vehicles/${v.id}`} className="btn btn-outline-primary btn-sm">Chi tiết</Link>
                      <Link to={`/quote?vehicleId=${v.id}`} className="btn btn-outline-success btn-sm">Tính giá</Link>
                    </div>
                  </td>
                ))}
              </tr>
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};
