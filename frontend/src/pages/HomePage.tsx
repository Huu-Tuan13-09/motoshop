import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, formatCurrency } from '../api/client';
import { HomeSummary } from '../types';

export const HomePage: React.FC = () => {
  const [summary, setSummary] = useState<HomeSummary | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get<HomeSummary>('/home')
      .then((res) => setSummary(res.data))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="container py-5 text-center">
        <div className="spinner-border text-primary" />
      </div>
    );
  }

  return (
    <div className="container py-4">
      <div className="p-4 p-md-5 mb-4 rounded-3 bg-dark text-white shadow-sm">
        <div className="row align-items-center">
          <div className="col-lg-8">
            <span className="badge bg-warning text-dark mb-2">MotoShop Chính Hãng</span>
            <h1 className="display-6 fw-bold">Hệ thống bán xe máy chính hãng</h1>
            <p className="lead text-light opacity-75 mb-4">
              Duyệt danh mục xe số &amp; xe ga, tính giá lăn bánh theo tỉnh, lập lịch trả góp minh bạch và đặt xe trực tuyến an toàn.
            </p>
            <div className="d-flex flex-wrap gap-2">
              <Link to="/vehicles" className="btn btn-primary btn-lg">Khám phá danh mục xe</Link>
              <Link to="/quote" className="btn btn-outline-light btn-lg">Tính giá lăn bánh &amp; Trả góp</Link>
            </div>
          </div>
          {summary && (
            <div className="col-lg-4 mt-4 mt-lg-0">
              <div className="row g-2 text-center">
                <div className="col-6">
                  <div className="p-3 bg-secondary bg-opacity-25 rounded">
                    <div className="fs-3 fw-bold text-warning">{summary.totalActiveVehicles}</div>
                    <div className="small">Mẫu xe đang bán</div>
                  </div>
                </div>
                <div className="col-6">
                  <div className="p-3 bg-secondary bg-opacity-25 rounded">
                    <div className="fs-3 fw-bold text-info">{summary.brandCount}</div>
                    <div className="small">Hãng chính hãng</div>
                  </div>
                </div>
                <div className="col-6">
                  <div className="p-3 bg-secondary bg-opacity-25 rounded">
                    <div className="fs-4 fw-bold">{summary.motorbikeCount}</div>
                    <div className="small">Xe số</div>
                  </div>
                </div>
                <div className="col-6">
                  <div className="p-3 bg-secondary bg-opacity-25 rounded">
                    <div className="fs-4 fw-bold">{summary.scooterCount}</div>
                    <div className="small">Xe ga</div>
                  </div>
                </div>
              </div>
            </div>
          )}
        </div>
      </div>

      <div className="mb-3">
        <h2 className="h4 fw-bold mb-0">Mẫu xe nổi bật</h2>
      </div>

      <div className="row g-3">
        {summary?.featuredVehicles.map((v) => (
          <div className="col-sm-6 col-lg-4" key={v.id}>
            <div className="card h-100 border-0 shadow-sm">
              <Link to={`/vehicles/${v.id}`}>
                <img src={v.imageUrl} alt={v.name} className="card-img-top vehicle-card-img p-2" />
              </Link>
              <div className="card-body d-flex flex-column">
                <div className="d-flex justify-content-between mb-2">
                  <span className="badge bg-secondary">{v.brandName}</span>
                  <span className="badge bg-light text-dark border">{v.vehicleTypeLabel}</span>
                </div>
                <h3 className="h6 fw-bold">
                  <Link to={`/vehicles/${v.id}`} className="text-decoration-none text-dark">{v.name}</Link>
                </h3>
                <div className="text-muted small mb-2">{v.engineCc} cc</div>
                <div className="fw-bold text-danger fs-5 mt-auto mb-3">{formatCurrency(v.basePrice)}</div>
                <Link to={`/vehicles/${v.id}`} className="btn btn-outline-primary btn-sm">Xem chi tiết</Link>
              </div>
            </div>
          </div>
        ))}
      </div>

      <div className="text-center mt-4 mb-2">
        <Link to="/vehicles" className="btn btn-view-all-cta">
          Xem tất cả
        </Link>
      </div>
    </div>
  );
};
