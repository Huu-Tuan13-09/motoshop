import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, extractErrorMessage, formatCurrency } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { CartItem } from '../types';

export const CartPage: React.FC = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [items, setItems] = useState<CartItem[]>([]);
  const [subtotal, setSubtotal] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadCart = () => {
    setLoading(true);
    api.get<{ items: CartItem[]; subtotal: number }>('/cart')
      .then((res) => {
        setItems(res.data.items);
        setSubtotal(res.data.subtotal);
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadCart();
  }, []);

  const updateQty = async (variantId: number, quantity: number) => {
    setError(null);
    try {
      const res = await api.put<{ items: CartItem[]; subtotal: number }>(`/cart/items/${variantId}`, { quantity });
      setItems(res.data.items);
      setSubtotal(res.data.subtotal);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const removeItem = async (variantId: number) => {
    const res = await api.delete<{ items: CartItem[]; subtotal: number }>(`/cart/items/${variantId}`);
    setItems(res.data.items);
    setSubtotal(res.data.subtotal);
  };

  const clearCart = async () => {
    await api.delete('/cart');
    setItems([]);
    setSubtotal(0);
  };

  if (loading) return <div className="container py-5 text-center"><div className="spinner-border" /></div>;

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <div>
          <h1 className="h3 fw-bold mb-0">Giỏ hàng của bạn</h1>
          <small className="text-muted">Lưu trữ phân tán qua Spring Session</small>
        </div>
        {items.length > 0 && (
          <button type="button" className="btn btn-outline-danger btn-sm" onClick={clearCart}>Xóa giỏ hàng</button>
        )}
      </div>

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
                              <div className="fw-bold">{item.vehicleName}</div>
                              <div className="small text-muted">{item.colorName} • SKU: {item.sku}</div>
                            </div>
                          </div>
                        </td>
                        <td>{formatCurrency(item.unitPrice)}</td>
                        <td>
                          <input
                            type="number"
                            min={1}
                            max={item.availableStock}
                            value={item.quantity}
                            onChange={(e) => updateQty(item.variantId, Number(e.target.value))}
                            className="form-control form-control-sm"
                          />
                        </td>
                        <td className="text-end fw-semibold text-danger">
                          {formatCurrency(item.unitPrice * item.quantity)}
                        </td>
                        <td className="text-end">
                          <button type="button" className="btn btn-link btn-sm text-danger" onClick={() => removeItem(item.variantId)}>Xóa</button>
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
