import React, { useEffect, useState } from 'react';
import { api, extractErrorMessage } from '../api/client';
import { CursorPageDto, NotificationItem } from '../types';

export const NotificationsPage: React.FC = () => {
  const [items, setItems] = useState<NotificationItem[]>([]);
  const [nextCursor, setNextCursor] = useState<number | null>(null);
  const [hasNext, setHasNext] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const load = (cursor: number | null, append: boolean) => {
    setError(null);
    api.get<CursorPageDto<NotificationItem>>('/notifications', { params: { cursor, limit: 15 } }).then((res) => {
      setItems((prev) => (append ? [...prev, ...res.data.items] : res.data.items));
      setNextCursor(res.data.nextCursor);
      setHasNext(res.data.hasNext);
    }).catch((err) => setError(extractErrorMessage(err)));
  };

  useEffect(() => {
    load(null, false);
  }, []);

  const markRead = async (id: number) => {
    setError(null);
    try {
      await api.post(`/notifications/${id}/read`);
      setItems((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)));
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const markAllRead = async () => {
    setError(null);
    try {
      await api.post('/notifications/read-all');
      setItems((prev) => prev.map((n) => ({ ...n, read: true })));
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h1 className="h3 fw-bold mb-0">Thông báo hệ thống</h1>
        <button type="button" className="btn btn-outline-primary btn-sm" onClick={markAllRead}>Đánh dấu tất cả đã đọc</button>
      </div>
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="list-group shadow-sm">
        {items.map((n) => (
          <div key={n.id} className={`list-group-item ${n.read ? 'bg-light text-muted' : 'bg-white'}`}>
            <div className="d-flex justify-content-between align-items-center mb-1">
              <div>
                <span className="badge bg-dark me-2">{n.channel}</span>
                <strong>{n.title}</strong>
                {n.deliveryStatus && <span className="badge bg-light text-secondary border ms-2">{n.deliveryStatus}</span>}
              </div>
              <small>{new Date(n.sentAt).toLocaleString('vi-VN')}</small>
            </div>
            <p className="mb-1">{n.content}</p>
            {!n.read && (
              <button type="button" className="btn btn-link btn-sm p-0" onClick={() => markRead(n.id)}>Đánh dấu đã đọc</button>
            )}
          </div>
        ))}
        {items.length === 0 && <div className="list-group-item text-center text-muted py-4">Chưa có thông báo nào.</div>}
      </div>

      {hasNext && (
        <div className="text-center mt-3">
          <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => load(nextCursor, true)}>Tải thêm thông báo</button>
        </div>
      )}
    </div>
  );
};
