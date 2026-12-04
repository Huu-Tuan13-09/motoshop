import React, { useEffect, useState } from 'react';
import { api, extractErrorMessage, formatCurrency } from '../../api/client';
import { CursorPageDto, PromotionType, Role, TestDriveItem, TestDriveStatus } from '../../types';

export const AdminCategoriesPage: React.FC = () => {
  const [categories, setCategories] = useState<{ id: number; name: string; parentId: number | null; parentName: string | null; childCount: number }[]>([]);
  const [parents, setParents] = useState<{ id: number; name: string; displayPath: string }[]>([]);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [name, setName] = useState('');
  const [parentId, setParentId] = useState<string>('');
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const load = (excludeId: number | null = editingId) => {
    api.get('/admin/categories').then((r) => setCategories(r.data));
    api.get('/admin/categories/parents', { params: excludeId ? { excludeId } : undefined }).then((r) => setParents(r.data));
  };

  useEffect(() => { load(null); }, []);

  const saveCategory = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr(null); setMsg(null);
    const payload = { id: editingId, name, parentId: parentId ? Number(parentId) : null };
    try {
      if (editingId !== null) {
        const res = await api.put<{ message: string }>(`/admin/categories/${editingId}`, payload);
        setMsg(res.data.message);
      } else {
        await api.post('/admin/categories', payload);
        setMsg('Đã thêm danh mục mới.');
      }
      setEditingId(null); setName(''); setParentId('');
      load(null);
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  const startEdit = (c: { id: number; name: string; parentId: number | null }) => {
    setEditingId(c.id);
    setName(c.name);
    setParentId(c.parentId ? String(c.parentId) : '');
    setErr(null); setMsg(null);
    load(c.id);
  };

  const cancelEdit = () => {
    setEditingId(null);
    setName('');
    setParentId('');
    load(null);
  };

  const remove = async (id: number) => {
    setErr(null); setMsg(null);
    try {
      const res = await api.delete<{ message: string }>(`/admin/categories/${id}`);
      setMsg(res.data.message);
      if (editingId === id) cancelEdit();
      else load();
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Quản lý Danh mục xe</h1>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}
      <form onSubmit={saveCategory} className="card border-0 shadow-sm mb-3"><div className="card-body row g-2">
        <div className="col-md-5"><input className="form-control" required placeholder="Tên danh mục" value={name} onChange={(e) => setName(e.target.value)} /></div>
        <div className="col-md-5">
          <select className="form-select" value={parentId} onChange={(e) => setParentId(e.target.value)}>
            <option value="">(Danh mục gốc)</option>
            {parents.map((p) => <option key={p.id} value={p.id}>{p.displayPath}</option>)}
          </select>
        </div>
        <div className="col-md-2 d-flex gap-1">
          <button type="submit" className="btn btn-primary flex-grow-1">{editingId !== null ? 'Lưu' : 'Thêm'}</button>
          {editingId !== null && (
            <button type="button" className="btn btn-outline-secondary" onClick={cancelEdit}>Hủy</button>
          )}
        </div>
      </div></form>
      <div className="card border-0 shadow-sm"><table className="table align-middle mb-0">
        <thead><tr><th>ID</th><th>Tên</th><th>Cha</th><th>Danh mục con</th><th /></tr></thead>
        <tbody>
          {categories.map((c) => (
            <tr key={c.id}>
              <td>#{c.id}</td><td>{c.name}</td><td>{c.parentName ?? '—'}</td><td>{c.childCount}</td>
              <td className="text-end">
                <button type="button" className="btn btn-outline-primary btn-sm me-1" onClick={() => startEdit(c)}>Sửa</button>
                <button type="button" className="btn btn-outline-danger btn-sm" onClick={() => remove(c.id)}>Xóa</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table></div>
    </div>
  );
};

export const AdminPromotionsPage: React.FC = () => {
  const [promos, setPromos] = useState<{ id: number; code: string; type: PromotionType; promoValue: number; validFrom: string; validTo: string; active: boolean }[]>([]);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState({ code: '', type: 'FIXED' as PromotionType, promoValue: 500000, validFrom: '2026-01-01', validTo: '2027-12-31', active: true });
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const load = () => api.get('/admin/promotions').then((r) => setPromos(r.data.promotions));
  useEffect(() => { load(); }, []);

  const savePromo = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr(null); setMsg(null);
    try {
      if (editingId !== null) {
        const res = await api.put<{ message: string }>(`/admin/promotions/${editingId}`, { ...form, id: editingId });
        setMsg(res.data.message);
      } else {
        await api.post('/admin/promotions', form);
        setMsg('Đã tạo mã khuyến mãi mới.');
      }
      setEditingId(null);
      setForm({ code: '', type: 'FIXED', promoValue: 500000, validFrom: '2026-01-01', validTo: '2027-12-31', active: true });
      load();
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  const startEdit = (p: { id: number; code: string; type: PromotionType; promoValue: number; validFrom: string; validTo: string; active: boolean }) => {
    setEditingId(p.id);
    setForm({ code: p.code, type: p.type, promoValue: p.promoValue, validFrom: p.validFrom, validTo: p.validTo, active: p.active });
    setErr(null); setMsg(null);
  };

  const cancelEdit = () => {
    setEditingId(null);
    setForm({ code: '', type: 'FIXED', promoValue: 500000, validFrom: '2026-01-01', validTo: '2027-12-31', active: true });
  };

  const toggle = async (id: number) => {
    await api.post(`/admin/promotions/${id}/toggle`);
    load();
  };

  const remove = async (id: number) => {
    setErr(null);
    try {
      await api.delete(`/admin/promotions/${id}`);
      if (editingId === id) cancelEdit();
      load();
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Quản lý Mã khuyến mãi</h1>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}
      <form onSubmit={savePromo} className="card border-0 shadow-sm mb-3"><div className="card-body row g-2">
        <div className="col-md-2"><input className="form-control" required placeholder="Mã (VD: SALE10)" value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value })} /></div>
        <div className="col-md-2"><select className="form-select" value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value as PromotionType })}><option value="FIXED">Giảm tiền</option><option value="PERCENT">Phần trăm</option></select></div>
        <div className="col-md-2"><input type="number" className="form-control" required value={form.promoValue} onChange={(e) => setForm({ ...form, promoValue: Number(e.target.value) })} /></div>
        <div className="col-md-2"><input type="date" className="form-control" required value={form.validFrom} onChange={(e) => setForm({ ...form, validFrom: e.target.value })} /></div>
        <div className="col-md-2"><input type="date" className="form-control" required value={form.validTo} onChange={(e) => setForm({ ...form, validTo: e.target.value })} /></div>
        <div className="col-md-2 d-flex gap-1">
          <button type="submit" className="btn btn-primary flex-grow-1">{editingId !== null ? 'Lưu' : 'Tạo mã'}</button>
          {editingId !== null && <button type="button" className="btn btn-outline-secondary" onClick={cancelEdit}>Hủy</button>}
        </div>
      </div></form>
      <div className="card border-0 shadow-sm"><table className="table align-middle mb-0">
        <thead><tr><th>Mã</th><th>Loại</th><th>Giá trị</th><th>Hiệu lực</th><th>Trạng thái</th><th /></tr></thead>
        <tbody>
          {promos.map((p) => (
            <tr key={p.id}>
              <td><code>{p.code}</code></td><td>{p.type}</td>
              <td>{p.type === 'FIXED' ? formatCurrency(p.promoValue) : `${p.promoValue}%`}</td>
              <td>{p.validFrom} → {p.validTo}</td>
              <td><span className={`badge ${p.active ? 'bg-success' : 'bg-secondary'}`}>{p.active ? 'Đang bật' : 'Tắt'}</span></td>
              <td className="text-end">
                <button type="button" className="btn btn-outline-secondary btn-sm me-1" onClick={() => startEdit(p)}>Sửa</button>
                <button type="button" className="btn btn-outline-primary btn-sm me-1" onClick={() => toggle(p.id)}>Bật/Tắt</button>
                <button type="button" className="btn btn-outline-danger btn-sm" onClick={() => remove(p.id)}>Xóa</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table></div>
    </div>
  );
};

export const AdminTestDrivesPage: React.FC = () => {
  const [rows, setRows] = useState<TestDriveItem[]>([]);
  const [nextCursor, setNextCursor] = useState<number | null>(null);
  const [hasNext, setHasNext] = useState(false);
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const load = (cursor: number | null, append: boolean) => {
    api.get<CursorPageDto<TestDriveItem>>('/admin/test-drives', { params: { cursor, limit: 15 } }).then((res) => {
      setRows((prev) => (append ? [...prev, ...res.data.items] : res.data.items));
      setNextCursor(res.data.nextCursor);
      setHasNext(res.data.hasNext);
    });
  };
  useEffect(() => { load(null, false); }, []);

  const updateStatus = async (id: number, status: TestDriveStatus) => {
    setErr(null); setMsg(null);
    try {
      const res = await api.patch<{ message: string }>(`/admin/test-drives/${id}/status`, { status });
      setMsg(res.data.message);
      load(null, false);
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Quản lý Lịch lái thử</h1>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}
      <div className="card border-0 shadow-sm"><table className="table align-middle mb-0">
        <thead><tr><th>Mã</th><th>Khách hàng</th><th>Xe</th><th>Lịch hẹn</th><th>Trạng thái</th><th /></tr></thead>
        <tbody>
          {rows.map((r) => (
            <tr key={r.id}>
              <td>#{r.id}</td>
              <td>{r.customerName}<div className="small text-muted">{r.customerPhone}</div></td>
              <td>{r.vehicleName}</td>
              <td>{new Date(r.scheduledAt).toLocaleString('vi-VN')}</td>
              <td><span className="badge bg-secondary">{r.statusLabel}</span></td>
              <td className="text-end">
                {r.status === 'PENDING' && <button type="button" className="btn btn-sm btn-outline-success me-1" onClick={() => updateStatus(r.id, 'CONFIRMED')}>Xác nhận</button>}
                {r.status === 'CONFIRMED' && <button type="button" className="btn btn-sm btn-success me-1" onClick={() => updateStatus(r.id, 'COMPLETED')}>Hoàn thành</button>}
                {(r.status === 'PENDING' || r.status === 'CONFIRMED') && <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => updateStatus(r.id, 'CANCELLED')}>Hủy</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {hasNext && <div className="card-footer bg-white text-center"><button type="button" className="btn btn-outline-primary btn-sm" onClick={() => load(nextCursor, true)}>Tải thêm</button></div>}
      </div>
    </div>
  );
};

export const AdminUsersPage: React.FC = () => {
  const [users, setUsers] = useState<{ id: number; email: string; fullName: string; phone: string; role: Role; roleLabel: string; enabled: boolean }[]>([]);
  const [nextCursor, setNextCursor] = useState<number | null>(null);
  const [hasNext, setHasNext] = useState(false);
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const load = (cursor: number | null, append: boolean) => {
    api.get('/admin/users', { params: { cursor, limit: 20 } }).then((res) => {
      setUsers((prev) => (append ? [...prev, ...res.data.items] : res.data.items));
      setNextCursor(res.data.nextCursor);
      setHasNext(res.data.hasNext);
    });
  };
  useEffect(() => { load(null, false); }, []);

  const changeRole = async (id: number, role: Role) => {
    setErr(null); setMsg(null);
    try {
      const res = await api.patch<{ message: string }>(`/admin/users/${id}/role`, { role });
      setMsg(res.data.message);
      load(null, false);
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  const toggleEnabled = async (id: number) => {
    setErr(null); setMsg(null);
    try {
      const res = await api.patch<{ message: string }>(`/admin/users/${id}/toggle-enabled`);
      setMsg(res.data.message);
      load(null, false);
    } catch (error) { setErr(extractErrorMessage(error)); }
  };

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Quản lý Tài khoản &amp; Phân quyền</h1>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}
      <div className="card border-0 shadow-sm"><table className="table align-middle mb-0">
        <thead><tr><th>ID</th><th>Email</th><th>Họ tên</th><th>Vai trò</th><th>Trạng thái</th><th /></tr></thead>
        <tbody>
          {users.map((u) => (
            <tr key={u.id}>
              <td>#{u.id}</td><td>{u.email}</td><td>{u.fullName}</td>
              <td>
                <select className="form-select form-select-sm w-auto" value={u.role} onChange={(e) => changeRole(u.id, e.target.value as Role)}>
                  <option value="CUSTOMER">CUSTOMER</option>
                  <option value="STAFF">STAFF</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </td>
              <td><span className={`badge ${u.enabled ? 'bg-success' : 'bg-danger'}`}>{u.enabled ? 'Hoạt động' : 'Đã khóa'}</span></td>
              <td className="text-end"><button type="button" className="btn btn-outline-warning btn-sm" onClick={() => toggleEnabled(u.id)}>{u.enabled ? 'Khóa' : 'Mở khóa'}</button></td>
            </tr>
          ))}
        </tbody>
      </table>
      {hasNext && <div className="card-footer bg-white text-center"><button type="button" className="btn btn-outline-primary btn-sm" onClick={() => load(nextCursor, true)}>Tải thêm</button></div>}
      </div>
    </div>
  );
};

export const AdminReportsPage: React.FC = () => {
  const [type, setType] = useState<'revenue' | 'inventory' | 'top-selling'>('revenue');
  const [report, setReport] = useState<{ title: string; headerNote: string; columns: string[]; rows: string[][]; summaryMetrics: { label: string; value: string }[] } | null>(null);

  useEffect(() => {
    api.get(`/admin/reports/${type}`).then((res) => setReport(res.data));
  }, [type]);

  const downloadCsv = async () => {
    const res = await api.get(`/admin/reports/${type}/csv`, { responseType: 'blob' });
    const url = window.URL.createObjectURL(new Blob([res.data]));
    const a = document.createElement('a');
    a.href = url;
    a.download = `motoshop-${type}.csv`;
    a.click();
    window.URL.revokeObjectURL(url);
  };

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h1 className="h3 fw-bold mb-0">Báo cáo quản trị</h1>
        <div className="d-flex gap-2">
          <button type="button" className={`btn btn-sm ${type === 'revenue' ? 'btn-primary' : 'btn-outline-primary'}`} onClick={() => setType('revenue')}>Doanh thu</button>
          <button type="button" className={`btn btn-sm ${type === 'inventory' ? 'btn-primary' : 'btn-outline-primary'}`} onClick={() => setType('inventory')}>Tồn kho</button>
          <button type="button" className={`btn btn-sm ${type === 'top-selling' ? 'btn-primary' : 'btn-outline-primary'}`} onClick={() => setType('top-selling')}>Xe bán chạy</button>
          <button type="button" className="btn btn-success btn-sm" onClick={downloadCsv}>Xuất CSV</button>
        </div>
      </div>

      {report && (
        <div className="card border-0 shadow-sm">
          <div className="card-header bg-white">
            <h5 className="mb-0 fw-bold">{report.title}</h5>
            <small className="text-muted">{report.headerNote}</small>
          </div>
          <div className="card-body">
            <div className="row g-2 mb-3">
              {report.summaryMetrics.map((m, i) => (
                <div className="col-md-3" key={i}><div className="p-2 bg-light rounded"><div className="small text-muted">{m.label}</div><div className="fw-bold">{m.value}</div></div></div>
              ))}
            </div>
            <div className="table-responsive">
              <table className="table table-sm table-striped mb-0">
                <thead><tr>{report.columns.map((c, i) => <th key={i}>{c}</th>)}</tr></thead>
                <tbody>{report.rows.map((row, ri) => <tr key={ri}>{row.map((cell, ci) => <td key={ci}>{cell}</td>)}</tr>)}</tbody>
              </table>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
