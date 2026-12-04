import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ShoppingBag, ShoppingCart } from 'lucide-react';
import { api, extractErrorMessage, formatCurrency } from '../api/client';
import { useCart } from '../context/CartContext';
import { VehicleDetail } from '../types';

export const VehicleDetailPage: React.FC = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { items: cartItems, totalQuantity, addToCart } = useCart();
  const [vehicle, setVehicle] = useState<VehicleDetail | null>(null);
  const [selectedVariantId, setSelectedVariantId] = useState<number | null>(null);
  const [quantityInput, setQuantityInput] = useState('1');
  const [addingCart, setAddingCart] = useState(false);
  const [cartSuccess, setCartSuccess] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isCompareError, setIsCompareError] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    setError(null);
    setCartSuccess(null);
    setQuantityInput('1');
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
  const inCartQty = activeVariant
    ? (cartItems.find((ci) => ci.variantId === activeVariant.id)?.quantity ?? 0)
    : 0;
  const maxAddableQty = activeVariant ? Math.max(0, activeVariant.stockQty - inCartQty) : 0;

  const parsedQty = Math.max(1, parseInt(quantityInput, 10) || 1);

  const handleQuantityChange = (raw: string) => {
    if (raw === '' || /^\d+$/.test(raw)) {
      setQuantityInput(raw);
    }
  };

  const handleQuantityBlur = () => {
    const val = parseInt(quantityInput, 10);
    if (!val || val < 1) {
      setQuantityInput('1');
    } else if (maxAddableQty > 0 && val > maxAddableQty) {
      setQuantityInput(String(maxAddableQty));
    }
  };

  const stepQuantity = (delta: number) => {
    const upper = Math.max(1, maxAddableQty);
    const next = Math.max(1, Math.min(upper, parsedQty + delta));
    setQuantityInput(String(next));
  };

  const handleAddToCart = async () => {
    if (!activeVariant || addingCart) return;
    setError(null);
    setCartSuccess(null);
    setIsCompareError(false);

    if (maxAddableQty <= 0) {
      setError(`Phiên bản ${activeVariant.colorName} đã có đủ ${inCartQty}/${activeVariant.stockQty} xe trong giỏ hàng.`);
      return;
    }

    const safeQty = Math.max(1, Math.min(maxAddableQty, parsedQty));
    setAddingCart(true);
    try {
      await addToCart(activeVariant.id, safeQty);
      setQuantityInput('1');
      setCartSuccess(`Đã thêm ${safeQty} xe ${vehicle.name} (${activeVariant.colorName}) vào giỏ hàng.`);
    } catch (err) {
      setError(extractErrorMessage(err));
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } finally {
      setAddingCart(false);
    }
  };

  const handleAddCompare = async () => {
    setError(null);
    setIsCompareError(false);
    try {
      await api.post(`/compare/${vehicle.id}`);
      navigate('/compare');
    } catch (err) {
      setIsCompareError(true);
      setError(extractErrorMessage(err));
      window.scrollTo({ top: 0, behavior: 'smooth' });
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
          {isCompareError && (
            <Link to="/compare" className="btn btn-sm btn-outline-danger ms-2">Xem bảng so sánh</Link>
          )}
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
                  onClick={() => {
                    setSelectedVariantId(vv.id);
                    setQuantityInput('1');
                    setCartSuccess(null);
                    setError(null);
                  }}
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
                {inCartQty > 0 && (
                  <span className="ms-2 text-primary fw-semibold">(Trong giỏ: {inCartQty} xe)</span>
                )}
              </div>
            )}
          </div>

          {cartSuccess && (
            <div className="alert alert-success py-2 px-3 mb-3 d-flex justify-content-between align-items-center">
              <span>{cartSuccess}</span>
              <Link to="/cart" className="btn btn-sm btn-success ms-2">Xem giỏ hàng</Link>
            </div>
          )}

          <div className="d-flex flex-wrap align-items-center gap-2 mb-4">
            <div className="input-group" style={{ width: 130 }}>
              <button
                type="button"
                className="btn btn-outline-secondary"
                disabled={maxAddableQty <= 0 || parsedQty <= 1}
                onClick={() => stepQuantity(-1)}
                aria-label="Giảm số lượng"
              >
                -
              </button>
              <input
                type="text"
                inputMode="numeric"
                value={quantityInput}
                disabled={maxAddableQty <= 0}
                onChange={(e) => handleQuantityChange(e.target.value)}
                onBlur={handleQuantityBlur}
                className="form-control text-center px-1"
                aria-label="Số lượng"
              />
              <button
                type="button"
                className="btn btn-outline-secondary"
                disabled={maxAddableQty <= 0 || parsedQty >= maxAddableQty}
                onClick={() => stepQuantity(1)}
                aria-label="Tăng số lượng"
              >
                +
              </button>
            </div>

            <button
              type="button"
              disabled={!activeVariant || activeVariant.stockQty <= 0 || addingCart}
              onClick={handleAddToCart}
              className="btn btn-shopee-outline d-inline-flex align-items-center gap-2"
            >
              <ShoppingCart size={16} />
              <span>{addingCart ? 'Đang thêm...' : 'Thêm vào giỏ hàng'}</span>
            </button>

            <Link
              to="/cart"
              className="btn btn-shopee-solid d-inline-flex align-items-center gap-2"
            >
              <ShoppingBag size={16} />
              <span>Chuyển đến giỏ hàng{totalQuantity > 0 ? ` (${totalQuantity})` : ''}</span>
            </Link>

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
