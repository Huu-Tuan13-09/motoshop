import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api, extractErrorMessage, formatCurrency } from '../api/client';
import { CursorPageDto, OrderDetail, OrderSummary } from '../types';

export const OrdersPage: React.FC = () => {
  const [items, setItems] = useState<OrderSummary[]>([]);
  const [nextCursor, setNextCursor] = useState<number | null>(null);
  const [hasNext, setHasNext] = useState(false);
  const [loading, setLoading] = useState(true);

  const load = (cursor: number | null, append: boolean) => {
    api.get<CursorPageDto<OrderSummary>>('/orders', { params: { cursor, limit: 10 } })
      .then((res) => {
        setItems((prev) => (append ? [...prev, ...res.data.items] : res.data.items));
        setNextCursor(res.data.nextCursor);
        setHasNext(res.data.hasNext);
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load(null, false);
  }, []);

  if (loading) return <div className="container py-5 text-center"><div className="spinner-border" /></div>;

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Lịch sử đơn hàng của tôi</h1>
      {items.length === 0 ? (
        <div className="alert alert-info">Bạn chưa có đơn hàng nào.</div>
      ) : (
        <div className="card border-0 shadow-sm">
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead className="table-light">
                <tr>
                  <th>Mã đơn</th>
                  <th>Xe đặt mua</th>
                  <th>Trạng thái</th>
                  <th>Thanh toán</th>
                  <th className="text-end">Tiền cọc</th>
                  <th className="text-end">Tổng giá</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {items.map((o) => (
                  <tr key={o.id}>
                    <td><strong>#{o.id}</strong></td>
                    <td>{o.primaryVehicleName} ({o.totalVehicles} xe)</td>
                    <td><span className="badge bg-info text-dark">{o.statusLabel}</span></td>
                    <td>{o.paymentMethodLabel}</td>
                    <td className="text-end">{formatCurrency(o.depositAmount)}</td>
                    <td className="text-end fw-bold text-danger">{formatCurrency(o.totalPrice)}</td>
                    <td className="text-end">
                      <Link to={`/orders/${o.id}`} className="btn btn-outline-primary btn-sm">Chi tiết</Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {hasNext && (
            <div className="card-footer bg-white text-center">
              <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => load(nextCursor, true)}>
                Tải thêm đơn hàng
              </button>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export const OrderDetailPage: React.FC = () => {
  const { id } = useParams();
  const [order, setOrder] = useState<OrderDetail | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  const load = () => {
    api.get<OrderDetail>(`/orders/${id}`)
      .then((res) => setOrder(res.data))
      .catch((err) => setError(extractErrorMessage(err)));
  };

  useEffect(() => {
    load();
  }, [id]);

  const handleCancel = async () => {
    setError(null);
    try {
      const res = await api.post<{ message: string }>(`/orders/${id}/cancel`);
      setMsg(res.data.message);
      load();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  if (!order && error) return <div className="container py-5"><div className="alert alert-danger">{error}</div></div>;
  if (!order) return <div className="container py-5 text-center"><div className="spinner-border" /></div>;

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h1 className="h3 fw-bold mb-0">Chi tiết đơn hàng #{order.id}</h1>
        <span className="badge bg-primary fs-6">{order.statusLabel}</span>
      </div>

      {msg && <div className="alert alert-success">{msg}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="row g-4">
        <div className="col-lg-8">
          <div className="card border-0 shadow-sm mb-3">
            <div className="card-header bg-white fw-bold">Danh sách xe</div>
            <div className="table-responsive">
              <table className="table mb-0">
                <thead>
                  <tr><th>Mẫu xe</th><th>Màu / SKU</th><th>SL</th><th className="text-end">Thành tiền</th></tr>
                </thead>
                <tbody>
                  {order.items.map((item, i) => (
                    <tr key={i}>
                      <td>{item.vehicleName}</td>
                      <td>{item.colorName} (<code>{item.sku}</code>)</td>
                      <td>{item.quantity}</td>
                      <td className="text-end">{formatCurrency(item.lineTotal)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          <div className="card border-0 shadow-sm">
            <div className="card-header bg-white fw-bold">Lịch sử trạng thái đơn hàng</div>
            <ul className="list-group list-group-flush">
              {order.histories.map((h, i) => (
                <li key={i} className="list-group-item d-flex justify-content-between">
                  <span>{h.fromStatusLabel} → <strong>{h.toStatusLabel}</strong></span>
                  <small className="text-muted">{h.changedBy} • {new Date(h.changedAt).toLocaleString('vi-VN')}</small>
                </li>
              ))}
            </ul>
          </div>
        </div>

        <div className="col-lg-4">
          <div className="card border-0 shadow-sm mb-3">
            <div className="card-body">
              <h5 className="fw-bold">Thông tin đơn hàng &amp; thanh toán</h5>
              <div className="mb-1"><strong>Khách hàng:</strong> {order.customerName} ({order.customerPhone})</div>
              <div className="mb-1"><strong>Tỉnh/Thành ĐK:</strong> {order.province}</div>
              {order.insuranceName && <div className="mb-1"><strong>Bảo hiểm:</strong> {order.insuranceName}</div>}
              {order.promotionCode && <div className="mb-1"><strong>Mã giảm giá:</strong> <code>{order.promotionCode}</code></div>}
              {order.accessories.length > 0 && (
                <div className="mb-2">
                  <strong>Phụ kiện kèm:</strong>
                  <ul className="mb-0 ps-3 small text-muted">
                    {order.accessories.map((acc, idx) => (
                      <li key={idx}>{acc.name} ({formatCurrency(acc.price)})</li>
                    ))}
                  </ul>
                </div>
              )}
              <hr className="my-2" />
              <div className="mb-1"><strong>Phương thức:</strong> {order.paymentMethodLabel}</div>
              <div className="mb-1"><strong>Tiền cọc:</strong> {formatCurrency(order.depositAmount)}</div>
              <div className="mb-3"><strong>Tổng giá:</strong> <span className="text-danger fw-bold">{formatCurrency(order.totalPrice)}</span></div>

              {order.payments.map((p, i) => (
                <div key={i} className="p-2 bg-light rounded small mb-2">
                  <div>{p.gatewayLabel} — <strong>{p.status}</strong></div>
                  <div>Mã GD: <code>{p.transactionRef}</code></div>
                </div>
              ))}

              {order.cancellableByCustomer && (
                <button type="button" className="btn btn-outline-danger w-100 mt-2" onClick={handleCancel}>
                  Hủy đơn hàng
                </button>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
