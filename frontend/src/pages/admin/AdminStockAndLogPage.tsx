import React, { useEffect, useState } from 'react';
import { api, extractErrorMessage, formatCurrency } from '../../api/client';
import { CursorPageDto, VehicleStatus } from '../../types';

interface StockRow {
  variantId: number;
  vehicleId: number;
  vehicleName: string;
  sku: string;
  colorName: string;
  basePrice: number;
  priceAdjustment: number;
  stockQty: number;
  vehicleStatus: VehicleStatus;
  vehicleStatusLabel: string;
  lowStock: boolean;
}

interface ActionLogRow {
  id: number;
  adminEmail: string;
  adminName: string;
  commandType: string;
  description: string;
  executedAt: string;
  undone: boolean;
}

export const AdminStockPage: React.FC = () => {
  const [rows, setRows] = useState<StockRow[]>([]);
  const [nextCursor, setNextCursor] = useState<number | null>(null);
  const [hasNext, setHasNext] = useState(false);
  const [stockDraft, setStockDraft] = useState<Record<number, number>>({});
  const [priceDraft, setPriceDraft] = useState<Record<number, number>>({});
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const load = (cursor: number | null, append: boolean) => {
    api.get<CursorPageDto<StockRow>>('/admin/stock', { params: { cursor, limit: 20 } }).then((res) => {
      setRows((prev) => (append ? [...prev, ...res.data.items] : res.data.items));
      setNextCursor(res.data.nextCursor);
      setHasNext(res.data.hasNext);
    });
  };

  useEffect(() => {
    load(null, false);
  }, []);

  const updateStock = async (variantId: number, stockQty: number) => {
    setMsg(null); setErr(null);
    try {
      const res = await api.patch<{ message: string }>(`/admin/stock/variants/${variantId}`, { stockQty });
      setMsg(res.data.message);
      load(null, false);
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  const updatePrice = async (vehicleId: number, basePrice: number) => {
    setMsg(null); setErr(null);
    try {
      const res = await api.patch<{ message: string }>(`/admin/stock/vehicles/${vehicleId}/price`, { basePrice });
      setMsg(res.data.message);
      load(null, false);
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  const changeStatus = async (vehicleId: number, status: VehicleStatus) => {
    setMsg(null); setErr(null);
    try {
      const res = await api.patch<{ message: string }>(`/admin/stock/vehicles/${vehicleId}/status`, { status });
      setMsg(res.data.message);
      load(null, false);
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Điều chỉnh Kho &amp; Giá nhanh</h1>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}

      <div className="card border-0 shadow-sm">
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead className="table-light">
              <tr><th>SKU</th><th>Mẫu xe / Màu</th><th>Trạng thái xe</th><th>Giá cơ bản</th><th>Tồn kho</th></tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.variantId} className={r.lowStock ? 'table-warning' : ''}>
                  <td><code>{r.sku}</code></td>
                  <td><strong>{r.vehicleName}</strong><div className="small text-muted">{r.colorName}</div></td>
                  <td>
                    <select
                      className="form-select form-select-sm w-auto"
                      value={r.vehicleStatus}
                      onChange={(e) => changeStatus(r.vehicleId, e.target.value as VehicleStatus)}
                    >
                      <option value="ACTIVE">Đang bán</option>
                      <option value="HIDDEN">Tạm ẩn</option>
                      <option value="DRAFT">Nháp</option>
                      <option value="DISCONTINUED">Ngừng bán</option>
                    </select>
                  </td>
                  <td>
                    <div className="input-group input-group-sm" style={{ maxWidth: 230 }}>
                      <input
                        type="number"
                        className="form-control"
                        defaultValue={r.basePrice}
                        onChange={(e) => setPriceDraft({ ...priceDraft, [r.vehicleId]: Number(e.target.value) })}
                      />
                      <button type="button" className="btn btn-outline-primary" onClick={() => updatePrice(r.vehicleId, priceDraft[r.vehicleId] ?? r.basePrice)}>Lưu giá</button>
                    </div>
                    <small className="text-muted">Hiện tại: {formatCurrency(r.basePrice)}</small>
                  </td>
                  <td>
                    <div className="input-group input-group-sm" style={{ maxWidth: 180 }}>
                      <input
                        type="number"
                        className="form-control"
                        defaultValue={r.stockQty}
                        onChange={(e) => setStockDraft({ ...stockDraft, [r.variantId]: Number(e.target.value) })}
                      />
                      <button type="button" className="btn btn-outline-success" onClick={() => updateStock(r.variantId, stockDraft[r.variantId] ?? r.stockQty)}>Lưu kho</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {hasNext && (
          <div className="card-footer bg-white text-center">
            <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => load(nextCursor, true)}>Tải thêm</button>
          </div>
        )}
      </div>
    </div>
  );
};

export const AdminActionLogPage: React.FC = () => {
  const [logs, setLogs] = useState<ActionLogRow[]>([]);
  const [nextCursor, setNextCursor] = useState<number | null>(null);
  const [hasNext, setHasNext] = useState(false);
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const load = (cursor: number | null, append: boolean) => {
    api.get<CursorPageDto<ActionLogRow>>('/admin/action-logs', { params: { cursor, limit: 20 } }).then((res) => {
      setLogs((prev) => (append ? [...prev, ...res.data.items] : res.data.items));
      setNextCursor(res.data.nextCursor);
      setHasNext(res.data.hasNext);
    });
  };

  useEffect(() => {
    load(null, false);
  }, []);

  const undoLatest = async () => {
    setMsg(null); setErr(null);
    try {
      const res = await api.post<{ message: string }>('/admin/action-logs/undo');
      setMsg(res.data.message);
      load(null, false);
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  const undoById = async (id: number) => {
    setMsg(null); setErr(null);
    try {
      const res = await api.post<{ message: string }>(`/admin/action-logs/${id}/undo`);
      setMsg(res.data.message);
      load(null, false);
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h1 className="h3 fw-bold mb-0">Nhật ký thao tác &amp; Hoàn tác</h1>
        <button type="button" className="btn btn-warning btn-sm" onClick={undoLatest}>Hoàn tác lệnh gần nhất</button>
      </div>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}

      <div className="card border-0 shadow-sm">
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead className="table-light"><tr><th>ID</th><th>Admin</th><th>Loại lệnh</th><th>Mô tả</th><th>Thời gian</th><th>Trạng thái</th><th /></tr></thead>
            <tbody>
              {logs.map((l) => (
                <tr key={l.id}>
                  <td>#{l.id}</td>
                  <td>{l.adminEmail}</td>
                  <td><code>{l.commandType}</code></td>
                  <td>{l.description}</td>
                  <td>{new Date(l.executedAt).toLocaleString('vi-VN')}</td>
                  <td>{l.undone ? <span className="badge bg-secondary">Đã hoàn tác</span> : <span className="badge bg-success">Hiệu lực</span>}</td>
                  <td className="text-end">
                    {!l.undone && (
                      <button type="button" className="btn btn-outline-warning btn-sm" onClick={() => undoById(l.id)}>Hoàn tác</button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {hasNext && (
          <div className="card-footer bg-white text-center">
            <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => load(nextCursor, true)}>Tải thêm</button>
          </div>
        )}
      </div>
    </div>
  );
};
