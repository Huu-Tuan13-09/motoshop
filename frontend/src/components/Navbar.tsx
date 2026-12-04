import React from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { Bell, Bike, ShoppingCart, Shield, LogOut } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export const Navbar: React.FC = () => {
  const { user, logout, isStaffOrAdmin } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm sticky-top">
      <div className="container">
        <Link className="navbar-brand fw-bold d-flex align-items-center gap-2" to="/">
          <Bike size={22} className="text-warning" />
          <span>MotoShop</span>
        </Link>
        <button
          className="navbar-toggler"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#mainNavbar"
        >
          <span className="navbar-toggler-icon" />
        </button>

        <div className="collapse navbar-collapse" id="mainNavbar">
          <ul className="navbar-nav me-auto mb-2 mb-lg-0">
            <li className="nav-item">
              <NavLink className="nav-link" to="/" end>Trang chủ</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link" to="/vehicles">Danh mục xe</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link" to="/compare">So sánh xe</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link" to="/quote">Tính giá & Trả góp</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link d-flex align-items-center gap-1" to="/cart">
                <ShoppingCart size={16} /> Giỏ hàng
              </NavLink>
            </li>
            {user && (
              <>
                <li className="nav-item">
                  <NavLink className="nav-link" to="/orders">Đơn hàng</NavLink>
                </li>
                <li className="nav-item">
                  <NavLink className="nav-link" to="/test-drive">Lịch lái thử</NavLink>
                </li>
                <li className="nav-item">
                  <NavLink className="nav-link d-flex align-items-center gap-1" to="/notifications">
                    <Bell size={16} /> Thông báo
                  </NavLink>
                </li>
              </>
            )}
            {isStaffOrAdmin && (
              <li className="nav-item">
                <NavLink className="nav-link text-warning fw-semibold d-flex align-items-center gap-1" to="/admin">
                  <Shield size={16} /> Quản trị
                </NavLink>
              </li>
            )}
          </ul>

          <div className="d-flex align-items-center gap-2">
            {!user ? (
              <>
                <Link className="btn btn-outline-light btn-sm" to="/login">Đăng nhập</Link>
                <Link className="btn btn-primary btn-sm" to="/register">Đăng ký</Link>
              </>
            ) : (
              <div className="d-flex align-items-center gap-2 text-light">
                <span className="small">
                  Xin chào, <strong>{user.fullName}</strong>
                </span>
                <span className={`badge ${user.role === 'ADMIN' ? 'bg-info text-dark' : user.role === 'STAFF' ? 'bg-warning text-dark' : 'bg-success'}`}>
                  {user.role}
                </span>
                <button type="button" className="btn btn-outline-light btn-sm d-flex align-items-center gap-1" onClick={handleLogout}>
                  <LogOut size={14} /> Đăng xuất
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
};
