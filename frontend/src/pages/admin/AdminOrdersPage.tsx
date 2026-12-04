import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, extractErrorMessage, formatCurrency } from '../../api/client';
import { CursorPageDto, OrderStatus } from '../../types';

interface AdminOrderRow {
  id: number;
  customerName: string;
  customerEmail: string;
  status: OrderStatus;
  statusLabel: string;
  totalPrice: number;
  depositAmount: number;
  paymentMethodLabel: string;
  createdAt: string;
  totalVehicles: number;
  primaryVehicleName: string;
  canConfirm: boolean;
  canDeposit: boolean;
  canMarkReady: boolean;
  canDeliver: boolean;
  canCancel: boolean;
}

export const AdminOrdersPage: React.FC = () => {
  const [rows, setRows] = useState<AdminOrderRow[]>([]);
  const [statusFilter, setStatusFilter] = useState<string>('');
  const [nextCursor, setNextCursor] = useState<number | null>(null);
  const [hasNext, setHasNext] = useState(false);
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const load = (cursor: number | null, append: boolean, status = statusFilter) => {
    const params: Record<string, string | number> = { limit: 15 };
    if (cursor !== null) params.cursor = cursor;
    if (status) params.status = status;
    api.get<CursorPageDto<AdminOrderRow>>('/admin/orders', { params }).then((res) => {
      setRows((prev) => (append ? [...prev, ...res.data.items] : res.data.items));
      setNextCursor(res.data.nextCursor);
      setHasNext(res.data.hasNext);
    });
  };

  useEffect(() => {
    load(null, false);
  }, [statusFilter]);

  const triggerAction = async (id: number, action: string) => {
    setMsg(null);
    setErr(null);
    try {
      const res = await api.post<{ message: string }>(`/admin/orders/${id}/${action}`);
      setMsg(res.data.message);
      load(null, false);
    } catch (error) {
      setErr(extractErrorMessage(error));
    }
  };

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h1 className="h3 fw-bold mb-0">Quản lý Đơn hàng (State + Cursor)</h1>
        <select className="form-select form-select-sm w-auto" value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
          <option value="">Tất cả trạng thái</option>
          <option value="PENDING">Chờ xác nhận</option>
          <option value="CONFIRMED">Đã xác nhận</option>
          <option value="DEPOSITED">Đã đặt cọc</option>
          <option value="READY">Sẵn sàng giao</option>
          <option value="DELIVERED">Đã giao xe</option>
          <option value="CANCELLED">Đã hủy</option>
        </select>
      </div>

      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}

      <div className="card border-0 shadow-sm">
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead className="table-light">
              <tr><th>Mã</th><th>Khách hàng</th><th>Xe</th><th>Trạng thái</th><th className="text-end">Tổng giá</th><th>Chuyển trạng thái</th></tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.id}>
                  <td><Link to={`/orders/${r.id}`}><strong>#{r.id}</strong></Link></td>
                  <td><div>{r.customerName}</div><small className="text-muted">{r.customerEmail}</small></td>
                  <td>{r.primaryVehicleName} ({r.totalVehicles})</td>
                  <td><span className="badge bg-info text-dark">{r.statusLabel}</span></td>
                  <td className="text-end fw-bold">{formatCurrency(r.totalPrice)}</td>
                  <td>
                    <div className="d-flex flex-wrap gap-1">
                      {r.canConfirm && <button type="button" className="btn btn-sm btn-outline-primary" onClick={() => triggerAction(r.id, 'confirm')}>Xác nhận</button>}
                      {r.canDeposit && <button type="button" className="btn btn-sm btn-outline-success" onClick={() => triggerAction(r.id, 'deposit')}>Nhận cọc</button>}
                      {r.canMarkReady && <button type="button" className="btn btn-sm btn-outline-warning" onClick={() => triggerAction(r.id, 'ready')}>Sẵn sàng</button>}
                      {r.canDeliver && <button type="button" className="btn btn-sm btn-success" onClick={() => triggerAction(r.id, 'deliver')}>Giao xe</button>}
                      {r.canCancel && <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => triggerAction(r.id, 'cancel')}>Hủy</button>}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {hasNext && (
          <div className="card-footer bg-white text-center">
            <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => load(nextCursor, true)}>Tải thêm đơn</button>
          </div>
        )}
      </div>
    </div>
  );
};
