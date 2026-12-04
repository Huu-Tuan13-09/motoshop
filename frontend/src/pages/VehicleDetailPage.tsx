import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api, extractErrorMessage, formatCurrency } from '../api/client';
import { VehicleDetail } from '../types';

export const VehicleDetailPage: React.FC = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [vehicle, setVehicle] = useState<VehicleDetail | null>(null);
  const [selectedVariantId, setSelectedVariantId] = useState<number | null>(null);
  const [quantity, setQuantity] = useState(1);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    api.get<VehicleDetail>(`/vehicles/${id}`)
      .then((res) => {
        setVehicle(res.data);
        if (res.data.variants.length > 0) {
          setSelectedVariantId(res.data.variants[0].id);
        }
      })
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) return <div className="container py-5 text-center"><div className="spinner-border" /></div>;
  if (!vehicle) return <div className="container py-5"><div className="alert alert-danger">{error || 'Không tìm thấy xe'}</div></div>;

  const activeVariant = vehicle.variants.find((v) => v.id === selectedVariantId) ?? vehicle.variants[0];

  const handleAddToCart = async () => {
    if (!activeVariant) return;
    setError(null);
    try {
      await api.post('/cart/items', { variantId: activeVariant.id, quantity });
      navigate('/cart');
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleAddCompare = async () => {
    setError(null);
    try {
      await api.post(`/compare/${vehicle.id}`);
      navigate('/compare');
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <div className="container py-4">
      <nav aria-label="breadcrumb" className="mb-3">
        <ol className="breadcrumb">
          <li className="breadcrumb-item"><Link to="/">Trang chủ</Link></li>
          <li className="breadcrumb-item"><Link to="/vehicles">Danh mục xe</Link></li>
          <li className="breadcrumb-item active">{vehicle.name}</li>
        </ol>
      </nav>

      {error && (
        <div className="alert alert-danger d-flex justify-content-between align-items-center">
          <span>{error}</span>
          <Link to="/compare" className="btn btn-sm btn-outline-danger ms-2">Xem bảng so sánh</Link>
        </div>
      )}

      <div className="row g-4">
        <div className="col-lg-5">
          <div className="card border-0 shadow-sm p-3 bg-white">
            <img src={vehicle.imageUrl} alt={vehicle.name} className="img-fluid" style={{ maxHeight: 340, objectFit: 'contain' }} />
          </div>
        </div>
        <div className="col-lg-7">
          <div className="d-flex gap-2 mb-2">
            <span className="badge bg-secondary">{vehicle.brandName}</span>
            <span className="badge bg-info text-dark">{vehicle.vehicleTypeLabel}</span>
            <span className="badge bg-light text-dark border">{vehicle.categoryName}</span>
          </div>
          <h1 className="h2 fw-bold">{vehicle.name}</h1>
          <p className="text-muted">{vehicle.description}</p>

          <div className="fs-3 fw-bold text-danger mb-3">
            {formatCurrency(activeVariant ? activeVariant.effectivePrice : vehicle.basePrice)}
          </div>

          <div className="mb-3">
            <label className="form-label fw-semibold">Chọn phiên bản màu sắc:</label>
            <div className="d-flex flex-wrap gap-2">
              {vehicle.variants.map((vv) => (
                <button
                  key={vv.id}
                  type="button"
                  onClick={() => setSelectedVariantId(vv.id)}
                  className={`btn btn-sm d-flex align-items-center gap-2 ${
                    vv.id === activeVariant?.id ? 'btn-primary' : 'btn-outline-secondary'
                  }`}
                >
                  <span style={{ width: 14, height: 14, borderRadius: '50%', background: vv.colorHex || '#1e293b', border: '1px solid #cbd5e1' }} />
                  <span>{vv.colorName} ({vv.stockQty} xe)</span>
                </button>
              ))}
            </div>
            {activeVariant && (
              <div className="small text-muted mt-2">
                SKU: <code>{activeVariant.sku}</code> • Tồn kho hiện tại: <strong>{activeVariant.stockQty}</strong> xe
              </div>
            )}
          </div>

          <div className="d-flex flex-wrap align-items-center gap-2 mb-4">
            <input
              type="number"
              min={1}
              max={activeVariant?.stockQty || 1}
              value={quantity}
              onChange={(e) => setQuantity(Math.max(1, Number(e.target.value)))}
              className="form-control"
              style={{ width: 90 }}
            />
            <button
              type="button"
              disabled={!activeVariant || activeVariant.stockQty <= 0}
              onClick={handleAddToCart}
              className="btn btn-primary"
            >
              Thêm vào giỏ hàng
            </button>
            <Link
              to={`/quote?vehicleId=${vehicle.id}&variantId=${activeVariant?.id ?? ''}`}
              className="btn btn-outline-success"
            >
              Tính giá lăn bánh &amp; Trả góp
            </Link>
            <button type="button" onClick={handleAddCompare} className="btn btn-outline-secondary">
              + So sánh
            </button>
          </div>

          <div className="card border-0 shadow-sm">
            <div className="card-header bg-white fw-bold">Thông số kỹ thuật</div>
            <div className="card-body p-0">
              <table className="table table-sm mb-0">
                <tbody>
                  <tr><th className="ps-3">Dung tích xi-lanh</th><td>{vehicle.engineCc} cc</td></tr>
                  <tr><th className="ps-3">Mức tiêu thụ nhiên liệu</th><td>{vehicle.fuelConsumption || '—'}</td></tr>
                  <tr><th className="ps-3">Trọng lượng</th><td>{vehicle.weight ? `${vehicle.weight} kg` : '—'}</td></tr>
                  <tr><th className="ps-3">Chiều cao yên</th><td>{vehicle.seatHeight ? `${vehicle.seatHeight} mm` : '—'}</td></tr>
                  {vehicle.vehicleType === 'MOTORBIKE' && (
                    <>
                      <tr><th className="ps-3">Hộp số</th><td>{vehicle.gearCount} cấp</td></tr>
                      <tr><th className="ps-3">Ly hợp</th><td>{vehicle.clutchType || '—'}</td></tr>
                    </>
                  )}
                  {vehicle.vehicleType === 'SCOOTER' && (
                    <>
                      <tr><th className="ps-3">Dung tích cốp</th><td>{vehicle.trunkCapacity} lít</td></tr>
                      <tr><th className="ps-3">Khóa thông minh Smart Key</th><td>{vehicle.smartKey ? 'Có' : 'Không'}</td></tr>
                    </>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
