import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../api/client';
import { useAuth } from '../../context/AuthContext';

interface Metrics {
  activeVehicles: number;
  totalOrders: number;
  pendingOrders: number;
  lowStockVariants: number;
  pendingTestDrives: number;
  totalUsers: number;
}

export const AdminDashboardPage: React.FC = () => {
  const { isAdmin } = useAuth();
  const [metrics, setMetrics] = useState<Metrics | null>(null);

  useEffect(() => {
    api.get<Metrics>('/admin/dashboard').then((res) => setMetrics(res.data));
  }, []);

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Bảng điều khiển quản trị MotoShop</h1>

      {metrics && (
        <div className="row g-3 mb-4">
          <div className="col-md-2 col-6"><div className="card border-0 shadow-sm p-3 text-center"><div className="fs-3 fw-bold text-primary">{metrics.activeVehicles}</div><small className="text-muted">Xe đang bán</small></div></div>
          <div className="col-md-2 col-6"><div className="card border-0 shadow-sm p-3 text-center"><div className="fs-3 fw-bold text-dark">{metrics.totalOrders}</div><small className="text-muted">Tổng đơn hàng</small></div></div>
          <div className="col-md-2 col-6"><div className="card border-0 shadow-sm p-3 text-center"><div className="fs-3 fw-bold text-warning">{metrics.pendingOrders}</div><small className="text-muted">Đơn chờ xác nhận</small></div></div>
          <div className="col-md-2 col-6"><div className="card border-0 shadow-sm p-3 text-center"><div className="fs-3 fw-bold text-danger">{metrics.lowStockVariants}</div><small className="text-muted">Biến thể tồn thấp</small></div></div>
          <div className="col-md-2 col-6"><div className="card border-0 shadow-sm p-3 text-center"><div className="fs-3 fw-bold text-info">{metrics.pendingTestDrives}</div><small className="text-muted">Lịch lái thử chờ</small></div></div>
          <div className="col-md-2 col-6"><div className="card border-0 shadow-sm p-3 text-center"><div className="fs-3 fw-bold text-success">{metrics.totalUsers}</div><small className="text-muted">Tài khoản</small></div></div>
        </div>
      )}

      <div className="row g-3">
        <div className="col-md-4">
          <div className="card h-100 border-0 shadow-sm"><div className="card-body">
            <h5>Quản lý Đơn hàng (State)</h5>
            <p className="text-muted small">Xác nhận, nhận cọc, sẵn sàng giao, giao xe hoặc hủy đơn.</p>
            <Link to="/admin/orders" className="btn btn-primary btn-sm">Mở quản lý đơn</Link>
          </div></div>
        </div>
        <div className="col-md-4">
          <div className="card h-100 border-0 shadow-sm"><div className="card-body">
            <h5>Quản lý Lịch lái thử (Bridge)</h5>
            <p className="text-muted small">Xác nhận / hoàn thành lịch lái thử và tự động gửi thông báo.</p>
            <Link to="/admin/test-drives" className="btn btn-primary btn-sm">Mở lịch lái thử</Link>
          </div></div>
        </div>
        {isAdmin && (
          <>
            <div className="col-md-4">
              <div className="card h-100 border-0 shadow-sm"><div className="card-body">
                <h5>Quản lý Xe (Factory / Prototype)</h5>
                <p className="text-muted small">Thêm xe số/xe ga, nhân bản bản sao, thêm biến thể và xóa mềm.</p>
                <Link to="/admin/vehicles" className="btn btn-primary btn-sm">Mở quản lý xe</Link>
              </div></div>
            </div>
            <div className="col-md-4">
              <div className="card h-100 border-0 shadow-sm"><div className="card-body">
                <h5>Kho &amp; Giá nhanh (Command)</h5>
                <p className="text-muted small">Điều chỉnh giá bán, tồn kho, trạng thái và hoàn tác LIFO.</p>
                <Link to="/admin/stock" className="btn btn-outline-primary btn-sm me-2">Kho &amp; Giá</Link>
                <Link to="/admin/action-log" className="btn btn-outline-secondary btn-sm">Nhật ký Undo</Link>
              </div></div>
            </div>
            <div className="col-md-4">
              <div className="card h-100 border-0 shadow-sm"><div className="card-body">
                <h5>Danh mục &amp; Khuyến mãi</h5>
                <p className="text-muted small">Quản lý cây danh mục và mã giảm giá có giới hạn lượt dùng.</p>
                <Link to="/admin/categories" className="btn btn-outline-primary btn-sm me-2">Danh mục</Link>
                <Link to="/admin/promotions" className="btn btn-outline-secondary btn-sm">Khuyến mãi</Link>
              </div></div>
            </div>
            <div className="col-md-4">
              <div className="card h-100 border-0 shadow-sm"><div className="card-body">
                <h5>Báo cáo (Template) &amp; RBAC</h5>
                <p className="text-muted small">Xem báo cáo Doanh thu, Tồn kho, Xe bán chạy (CSV) và phân quyền.</p>
                <Link to="/admin/reports" className="btn btn-outline-primary btn-sm me-2">Báo cáo</Link>
                <Link to="/admin/users" className="btn btn-outline-secondary btn-sm">Tài khoản</Link>
              </div></div>
            </div>
          </>
        )}
      </div>
    </div>
  );
};
