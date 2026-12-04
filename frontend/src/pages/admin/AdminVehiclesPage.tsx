import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api, extractErrorMessage, formatCurrency } from '../../api/client';
import { CursorPageDto, VehicleStatus, VehicleType, VehicleVariant } from '../../types';

interface AdminVehicleRow {
  id: number;
  name: string;
  vehicleType: VehicleType;
  vehicleTypeLabel: string;
  brandName: string;
  categoryName: string;
  basePrice: number;
  status: VehicleStatus;
  statusLabel: string;
  variantCount: number;
  totalStock: number;
}

export const AdminVehiclesPage: React.FC = () => {
  const navigate = useNavigate();
  const [rows, setRows] = useState<AdminVehicleRow[]>([]);
  const [nextCursor, setNextCursor] = useState<number | null>(null);
  const [hasNext, setHasNext] = useState(false);
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const load = (cursor: number | null, append: boolean) => {
    api.get<CursorPageDto<AdminVehicleRow>>('/admin/vehicles', { params: { cursor, limit: 15 } }).then((res) => {
      setRows((prev) => (append ? [...prev, ...res.data.items] : res.data.items));
      setNextCursor(res.data.nextCursor);
      setHasNext(res.data.hasNext);
    });
  };

  useEffect(() => {
    load(null, false);
  }, []);

  const handleClone = async (id: number) => {
    setErr(null);
    try {
      const res = await api.post<{ id: number; message: string }>(`/admin/vehicles/${id}/clone`);
      setMsg(res.data.message);
      navigate(`/admin/vehicles/${res.data.id}/edit`);
    } catch (error) {
      setErr(extractErrorMessage(error));
    }
  };

  const handleSoftDelete = async (id: number) => {
    if (!window.confirm(`Xóa mềm mẫu xe #${id}? Lịch sử đơn hàng vẫn được bảo toàn.`)) return;
    setErr(null);
    try {
      const res = await api.delete<{ message: string }>(`/admin/vehicles/${id}`);
      setMsg(res.data.message);
      load(null, false);
    } catch (error) {
      setErr(extractErrorMessage(error));
    }
  };

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h1 className="h3 fw-bold mb-0">Quản lý Xe</h1>
        <Link to="/admin/vehicles/new" className="btn btn-primary btn-sm">+ Thêm xe mới</Link>
      </div>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}

      <div className="card border-0 shadow-sm">
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead className="table-light">
              <tr><th>ID</th><th>Tên xe</th><th>Hãng / Loại</th><th>Giá niêm yết</th><th>Tồn kho</th><th>Trạng thái</th><th /></tr>
            </thead>
            <tbody>
              {rows.map((v) => (
                <tr key={v.id}>
                  <td>#{v.id}</td>
                  <td><strong>{v.name}</strong><div className="small text-muted">{v.categoryName}</div></td>
                  <td>{v.brandName} ({v.vehicleTypeLabel})</td>
                  <td className="fw-semibold text-danger">{formatCurrency(v.basePrice)}</td>
                  <td>{v.totalStock} ({v.variantCount} màu)</td>
                  <td><span className="badge bg-secondary">{v.statusLabel}</span></td>
                  <td className="text-end">
                    <div className="d-flex justify-content-end gap-1">
                      <Link to={`/admin/vehicles/${v.id}/edit`} className="btn btn-outline-primary btn-sm">Sửa</Link>
                      <button type="button" className="btn btn-outline-info btn-sm" onClick={() => handleClone(v.id)}>Nhân bản</button>
                      <button type="button" className="btn btn-outline-danger btn-sm" onClick={() => handleSoftDelete(v.id)}>Xóa mềm</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {hasNext && (
          <div className="card-footer bg-white text-center">
            <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => load(nextCursor, true)}>Tải thêm xe</button>
          </div>
        )}
      </div>
    </div>
  );
};

interface FormOptions {
  brands: { id: number; name: string }[];
  categories: { id: number; name: string; displayPath: string }[];
  vehicleTypes: VehicleType[];
  statuses: VehicleStatus[];
}

export const AdminVehicleFormPage: React.FC = () => {
  const { id } = useParams();
  const isEdit = !!id;
  const navigate = useNavigate();

  const [options, setOptions] = useState<FormOptions | null>(null);
  const [variants, setVariants] = useState<VehicleVariant[]>([]);
  const [form, setForm] = useState({
    name: '',
    vehicleType: 'MOTORBIKE' as VehicleType,
    brandId: 0,
    categoryId: 0,
    basePrice: 20000000,
    engineCc: 110,
    fuelConsumption: '1.8 L/100km',
    weight: 100,
    seatHeight: 770,
    imageUrl: '/img/placeholder-moto.svg',
    description: '',
    status: 'ACTIVE' as VehicleStatus,
    gearCount: 4,
    clutchType: 'Ly hợp tự động',
    trunkCapacity: 18,
    smartKey: true,
    initialColorName: 'Đỏ Đen',
    initialColorHex: '#dc2626',
    initialPriceAdjustment: 0,
    initialStockQty: 5,
    initialSku: '',
  });
  const [newVariant, setNewVariant] = useState({ colorName: '', colorHex: '#1e293b', priceAdjustment: 0, stockQty: 5, sku: '' });
  const [err, setErr] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  const loadEdit = () => {
    if (!id) return;
    api.get<{ vehicle: typeof form; variants: VehicleVariant[] }>(`/admin/vehicles/${id}`).then((res) => {
      setForm((prev) => ({ ...prev, ...res.data.vehicle }));
      setVariants(res.data.variants);
    });
  };

  useEffect(() => {
    api.get<FormOptions>('/admin/vehicles/options').then((res) => {
      setOptions(res.data);
      if (!isEdit && res.data.brands.length > 0 && res.data.categories.length > 0) {
        setForm((prev) => ({ ...prev, brandId: res.data.brands[0].id, categoryId: res.data.categories[0].id }));
      }
    });
    if (isEdit) loadEdit();
  }, [id]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr(null);
    try {
      if (isEdit) {
        await api.put(`/admin/vehicles/${id}`, form);
      } else {
        await api.post('/admin/vehicles', form);
      }
      navigate('/admin/vehicles');
    } catch (error) {
      setErr(extractErrorMessage(error));
    }
  };

  const handleAddVariant = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr(null);
    try {
      await api.post(`/admin/vehicles/${id}/variants`, newVariant);
      setNewVariant({ colorName: '', colorHex: '#1e293b', priceAdjustment: 0, stockQty: 5, sku: '' });
      setMsg('Đã thêm biến thể màu mới.');
      loadEdit();
    } catch (error) {
      setErr(extractErrorMessage(error));
    }
  };

  const handleDeleteVariant = async (variantId: number) => {
    setErr(null);
    try {
      await api.delete(`/admin/vehicles/${id}/variants/${variantId}`);
      loadEdit();
    } catch (error) {
      setErr(extractErrorMessage(error));
    }
  };

  if (!options) return <div className="container py-5 text-center"><div className="spinner-border" /></div>;

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h1 className="h3 fw-bold mb-0">{isEdit ? `Chỉnh sửa xe #${id}` : 'Thêm mẫu xe mới'}</h1>
        <Link to="/admin/vehicles" className="btn btn-outline-secondary btn-sm">← Quay lại</Link>
      </div>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}

      <form onSubmit={handleSubmit} className="card border-0 shadow-sm mb-4">
        <div className="card-body row g-3">
          <div className="col-md-6"><label className="form-label">Tên mẫu xe</label><input className="form-control" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></div>
          <div className="col-md-3">
            <label className="form-label">Loại xe</label>
            <select className="form-select" disabled={isEdit} value={form.vehicleType} onChange={(e) => setForm({ ...form, vehicleType: e.target.value as VehicleType })}>
              <option value="MOTORBIKE">Xe số (Motorbike)</option>
              <option value="SCOOTER">Xe ga (Scooter)</option>
            </select>
          </div>
          <div className="col-md-3">
            <label className="form-label">Trạng thái</label>
            <select className="form-select" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value as VehicleStatus })}>
              {options.statuses.map((st) => <option key={st} value={st}>{st}</option>)}
            </select>
          </div>
          <div className="col-md-4">
            <label className="form-label">Hãng</label>
            <select className="form-select" value={form.brandId} onChange={(e) => setForm({ ...form, brandId: Number(e.target.value) })}>
              {options.brands.map((b) => <option key={b.id} value={b.id}>{b.name}</option>)}
            </select>
          </div>
          <div className="col-md-4">
            <label className="form-label">Danh mục</label>
            <select className="form-select" value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: Number(e.target.value) })}>
              {options.categories.map((c) => <option key={c.id} value={c.id}>{c.displayPath}</option>)}
            </select>
          </div>
          <div className="col-md-4"><label className="form-label">Giá cơ bản (₫)</label><input type="number" className="form-control" required value={form.basePrice} onChange={(e) => setForm({ ...form, basePrice: Number(e.target.value) })} /></div>
          <div className="col-md-3"><label className="form-label">Dung tích (cc)</label><input type="number" className="form-control" value={form.engineCc} onChange={(e) => setForm({ ...form, engineCc: Number(e.target.value) })} /></div>
          <div className="col-md-3"><label className="form-label">Tiêu thụ</label><input className="form-control" value={form.fuelConsumption || ''} onChange={(e) => setForm({ ...form, fuelConsumption: e.target.value })} /></div>
          <div className="col-md-6"><label className="form-label">URL hình ảnh</label><input className="form-control" value={form.imageUrl || ''} onChange={(e) => setForm({ ...form, imageUrl: e.target.value })} /></div>

          {form.vehicleType === 'MOTORBIKE' ? (
            <>
              <div className="col-md-3"><label className="form-label">Số cấp số</label><input type="number" className="form-control" value={form.gearCount ?? 4} onChange={(e) => setForm({ ...form, gearCount: Number(e.target.value) })} /></div>
              <div className="col-md-3"><label className="form-label">Kiểu ly hợp</label><input className="form-control" value={form.clutchType ?? ''} onChange={(e) => setForm({ ...form, clutchType: e.target.value })} /></div>
            </>
          ) : (
            <>
              <div className="col-md-3"><label className="form-label">Dung tích cốp (L)</label><input type="number" step="0.1" className="form-control" value={form.trunkCapacity ?? 18} onChange={(e) => setForm({ ...form, trunkCapacity: Number(e.target.value) })} /></div>
              <div className="col-md-3 d-flex align-items-end">
                <div className="form-check">
                  <input type="checkbox" className="form-check-input" id="smartKey" checked={!!form.smartKey} onChange={(e) => setForm({ ...form, smartKey: e.target.checked })} />
                  <label className="form-check-label" htmlFor="smartKey">Smart Key</label>
                </div>
              </div>
            </>
          )}

          {!isEdit && (
            <>
              <hr />
              <div className="col-md-4"><label className="form-label">Màu ban đầu</label><input className="form-control" value={form.initialColorName} onChange={(e) => setForm({ ...form, initialColorName: e.target.value })} /></div>
              <div className="col-md-4"><label className="form-label">Tồn kho ban đầu</label><input type="number" className="form-control" value={form.initialStockQty} onChange={(e) => setForm({ ...form, initialStockQty: Number(e.target.value) })} /></div>
              <div className="col-md-4"><label className="form-label">SKU (tùy chọn)</label><input className="form-control" value={form.initialSku} onChange={(e) => setForm({ ...form, initialSku: e.target.value })} /></div>
            </>
          )}

          <div className="col-12"><label className="form-label">Mô tả</label><textarea className="form-control" rows={2} value={form.description || ''} onChange={(e) => setForm({ ...form, description: e.target.value })} /></div>
          <div className="col-12"><button type="submit" className="btn btn-primary">{isEdit ? 'Lưu thay đổi' : 'Tạo mẫu xe'}</button></div>
        </div>
      </form>

      {isEdit && (
        <div className="card border-0 shadow-sm">
          <div className="card-header bg-white fw-bold">Phiên bản màu sắc</div>
          <div className="card-body">
            <table className="table table-sm mb-3">
              <thead><tr><th>Màu</th><th>SKU</th><th>Chênh lệch giá</th><th>Tồn kho</th><th /></tr></thead>
              <tbody>
                {variants.map((vv) => (
                  <tr key={vv.id}>
                    <td>{vv.colorName}</td>
                    <td><code>{vv.sku}</code></td>
                    <td>{formatCurrency(vv.priceAdjustment)}</td>
                    <td>{vv.stockQty}</td>
                    <td className="text-end"><button type="button" className="btn btn-outline-danger btn-sm" onClick={() => handleDeleteVariant(vv.id)}>Xóa</button></td>
                  </tr>
                ))}
              </tbody>
            </table>
            <form onSubmit={handleAddVariant} className="row g-2">
              <div className="col-md-3"><input className="form-control form-control-sm" required placeholder="Tên màu" value={newVariant.colorName} onChange={(e) => setNewVariant({ ...newVariant, colorName: e.target.value })} /></div>
              <div className="col-md-3"><input className="form-control form-control-sm" required placeholder="SKU" value={newVariant.sku} onChange={(e) => setNewVariant({ ...newVariant, sku: e.target.value })} /></div>
              <div className="col-md-2"><input type="number" className="form-control form-control-sm" placeholder="Chênh giá" value={newVariant.priceAdjustment} onChange={(e) => setNewVariant({ ...newVariant, priceAdjustment: Number(e.target.value) })} /></div>
              <div className="col-md-2"><input type="number" className="form-control form-control-sm" placeholder="Tồn" value={newVariant.stockQty} onChange={(e) => setNewVariant({ ...newVariant, stockQty: Number(e.target.value) })} /></div>
              <div className="col-md-2"><button type="submit" className="btn btn-success btn-sm w-100">+ Thêm màu</button></div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
