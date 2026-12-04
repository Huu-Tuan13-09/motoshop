import React, { useEffect, useState } from 'react';
import { api, extractErrorMessage } from '../api/client';
import { CursorPageDto, TestDriveItem } from '../types';

export const TestDrivePage: React.FC = () => {
  const [options, setOptions] = useState<{ id: number; name: string; brandName: string }[]>([]);
  const [bookings, setBookings] = useState<TestDriveItem[]>([]);
  const [nextCursor, setNextCursor] = useState<number | null>(null);
  const [hasNext, setHasNext] = useState(false);
  const [vehicleId, setVehicleId] = useState<number>(0);
  const [scheduledAt, setScheduledAt] = useState('');
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const loadBookings = (cursor: number | null, append: boolean) => {
    api.get<CursorPageDto<TestDriveItem>>('/test-drives', { params: { cursor, limit: 10 } }).then((res) => {
      setBookings((prev) => (append ? [...prev, ...res.data.items] : res.data.items));
      setNextCursor(res.data.nextCursor);
      setHasNext(res.data.hasNext);
    });
  };

  useEffect(() => {
    api.get<{ id: number; name: string; brandName: string }[]>('/test-drives/options').then((res) => {
      setOptions(res.data);
      if (res.data.length > 0) setVehicleId(res.data[0].id);
    });
    loadBookings(null, false);
  }, []);

  const handleBook = async (e: React.FormEvent) => {
    e.preventDefault();
    setMsg(null);
    setErr(null);
    try {
      const res = await api.post<{ message: string }>('/test-drives', { vehicleId, scheduledAt });
      setMsg(res.data.message);
      loadBookings(null, false);
    } catch (error) {
      setErr(extractErrorMessage(error));
    }
  };

  const handleCancel = async (id: number) => {
    setErr(null);
    try {
      const res = await api.post<{ message: string }>(`/test-drives/${id}/cancel`);
      setMsg(res.data.message);
      loadBookings(null, false);
    } catch (error) {
      setErr(extractErrorMessage(error));
    }
  };

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Đặt lịch lái thử xe</h1>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}

      <div className="row g-4">
        <div className="col-lg-4">
          <form onSubmit={handleBook} className="card border-0 shadow-sm">
            <div className="card-body">
              <h5 className="fw-bold mb-3">Đăng ký lịch hẹn mới</h5>
              <div className="mb-3">
                <label className="form-label">Mẫu xe</label>
                <select className="form-select" value={vehicleId} onChange={(e) => setVehicleId(Number(e.target.value))}>
                  {options.map((o) => (
                    <option key={o.id} value={o.id}>{o.brandName} — {o.name}</option>
                  ))}
                </select>
              </div>
              <div className="mb-3">
                <label className="form-label">Thời gian hẹn</label>
                <input type="datetime-local" className="form-control" required value={scheduledAt} onChange={(e) => setScheduledAt(e.target.value)} />
              </div>
              <button type="submit" className="btn btn-primary w-100">Đặt lịch lái thử</button>
            </div>
          </form>
        </div>

        <div className="col-lg-8">
          <div className="card border-0 shadow-sm">
            <div className="card-header bg-white fw-bold">Lịch hẹn của bạn</div>
            <div className="table-responsive">
              <table className="table align-middle mb-0">
                <thead><tr><th>Mã</th><th>Xe</th><th>Thời gian</th><th>Trạng thái</th><th /></tr></thead>
                <tbody>
                  {bookings.map((b) => (
                    <tr key={b.id}>
                      <td>#{b.id}</td>
                      <td>{b.vehicleName}</td>
                      <td>{new Date(b.scheduledAt).toLocaleString('vi-VN')}</td>
                      <td><span className="badge bg-secondary">{b.statusLabel}</span></td>
                      <td className="text-end">
                        {b.canCancel && (
                          <button type="button" className="btn btn-outline-danger btn-sm" onClick={() => handleCancel(b.id)}>Hủy</button>
                        )}
                      </td>
                    </tr>
                  ))}
                  {bookings.length === 0 && <tr><td colSpan={5} className="text-center text-muted py-3">Chưa có lịch hẹn nào.</td></tr>}
                </tbody>
              </table>
            </div>
            {hasNext && (
              <div className="card-footer bg-white text-center">
                <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => loadBookings(nextCursor, true)}>Tải thêm</button>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
