import React, { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { extractErrorMessage, formatCurrency } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';

export const CartPage: React.FC = () => {
  const { user } = useAuth();
  const { items, subtotal, loading, refreshCart, updateCartQty, removeFromCart, clearCart } = useCart();
  const navigate = useNavigate();
  const location = useLocation();
  const addedMessage = (location.state as { addedMessage?: string } | null)?.addedMessage ?? null;
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    refreshCart().catch((err) => setError(extractErrorMessage(err)));
  }, [refreshCart]);

  const handleUpdateQty = async (variantId: number, quantity: number) => {
    setError(null);
    try {
      await updateCartQty(variantId, quantity);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleRemoveItem = async (variantId: number) => {
    setError(null);
    try {
      await removeFromCart(variantId);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleClearCart = async () => {
    setError(null);
    try {
      await clearCart();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  if (loading && items.length === 0) {
    return <div className="container py-5 text-center"><div className="spinner-border" /></div>;
  }

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <div>
          <h1 className="h3 fw-bold mb-0">Giỏ hàng của bạn</h1>
        </div>
        {items.length > 0 && (
          <button type="button" className="btn btn-outline-danger btn-sm" onClick={handleClearCart}>Xóa giỏ hàng</button>
        )}
      </div>

      {addedMessage && <div className="alert alert-success">{addedMessage}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      {items.length === 0 ? (
        <div className="card border-0 shadow-sm p-4 text-center">
          <p className="mb-3">Giỏ hàng hiện đang trống.</p>
          <Link to="/vehicles" className="btn btn-primary mx-auto">Chọn xe ngay</Link>
        </div>
      ) : (
        <div className="row g-4">
          <div className="col-lg-8">
            <div className="card border-0 shadow-sm">
              <div className="table-responsive">
                <table className="table align-middle mb-0">
                  <thead className="table-light">
                    <tr>
                      <th>Mẫu xe</th>
                      <th>Đơn giá</th>
                      <th style={{ width: 130 }}>Số lượng</th>
                      <th className="text-end">Thành tiền</th>
                      <th />
                    </tr>
                  </thead>
                  <tbody>
                    {items.map((item) => (
                      <tr key={item.variantId}>
                        <td>
                          <div className="d-flex align-items-center gap-2">
                            <img src={item.imageUrl} alt={item.vehicleName} style={{ width: 64, height: 48, objectFit: 'contain' }} />
                            <div>
                              <Link to={`/vehicles/${item.vehicleId}`} className="fw-bold text-decoration-none text-dark">
                                {item.vehicleName}
                              </Link>
                              <div className="small text-muted">{item.colorName} • SKU: {item.sku}</div>
                            </div>
                          </div>
                        </td>
                        <td>{formatCurrency(item.unitPrice)}</td>
                        <td>
                          <div className="input-group input-group-sm" style={{ width: 112 }}>
                            <button
                              type="button"
                              className="btn btn-outline-secondary"
                              disabled={item.quantity <= 1}
                              onClick={() => handleUpdateQty(item.variantId, item.quantity - 1)}
                            >
                              -
                            </button>
                            <input
                              type="text"
                              inputMode="numeric"
                              value={item.quantity}
                              onChange={(e) => {
                                const val = parseInt(e.target.value, 10);
                                if (!Number.isNaN(val) && val >= 1) {
                                  handleUpdateQty(item.variantId, val);
                                }
                              }}
                              className="form-control text-center px-1"
                            />
                            <button
                              type="button"
                              className="btn btn-outline-secondary"
                              disabled={item.quantity >= item.availableStock}
                              onClick={() => handleUpdateQty(item.variantId, item.quantity + 1)}
                            >
                              +
                            </button>
                          </div>
                        </td>
                        <td className="text-end fw-semibold text-danger">
                          {formatCurrency(item.unitPrice * item.quantity)}
                        </td>
                        <td className="text-end">
                          <button type="button" className="btn btn-link btn-sm text-danger" onClick={() => handleRemoveItem(item.variantId)}>Xóa</button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>

          <div className="col-lg-4">
            <div className="card border-0 shadow-sm">
              <div className="card-body">
                <h5 className="fw-bold">Tạm tính</h5>
                <div className="d-flex justify-content-between fs-5 fw-bold text-danger my-3">
                  <span>Tiền xe:</span>
                  <span>{formatCurrency(subtotal)}</span>
                </div>
                {user ? (
                  <button type="button" className="btn btn-primary w-100" onClick={() => navigate('/checkout')}>
                    Tiến hành thanh toán →
                  </button>
                ) : (
                  <Link to="/login" className="btn btn-warning w-100">Đăng nhập để đặt xe</Link>
                )}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
