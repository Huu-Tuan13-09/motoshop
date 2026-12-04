import React, { useEffect, useRef, useState } from 'react';
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom';
import {
  Bell,
  Bike,
  Calculator,
  ChevronDown,
  ClipboardList,
  GitCompare,
  Headphones,
  Home,
  KeyRound,
  LogIn,
  LogOut,
  Shield,
  ShoppingBag,
  ShoppingCart,
  UserCheck,
  UserCircle,
  UserPlus,
  Wrench,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';

type DropdownKey = 'vehicles' | 'shopping' | 'services' | 'admin' | 'account' | null;

export const Navbar: React.FC = () => {
  const { user, logout, isStaffOrAdmin, isAdmin } = useAuth();
  const { totalQuantity } = useCart();
  const navigate = useNavigate();
  const location = useLocation();
  const [openMenu, setOpenMenu] = useState<DropdownKey>(null);
  const [mobileOpen, setMobileOpen] = useState(false);
  const navRef = useRef<HTMLElement>(null);

  useEffect(() => {
    setOpenMenu(null);
    setMobileOpen(false);
  }, [location.pathname]);

  useEffect(() => {
    const handleOutsideClick = (event: MouseEvent) => {
      if (navRef.current && !navRef.current.contains(event.target as Node)) {
        setOpenMenu(null);
      }
    };
    const handleEsc = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        setOpenMenu(null);
        setMobileOpen(false);
      }
    };
    document.addEventListener('mousedown', handleOutsideClick);
    document.addEventListener('keydown', handleEsc);
    return () => {
      document.removeEventListener('mousedown', handleOutsideClick);
      document.removeEventListener('keydown', handleEsc);
    };
  }, []);

  const toggle = (key: Exclude<DropdownKey, null>) => {
    setOpenMenu((prev) => (prev === key ? null : key));
  };

  const handleLogout = () => {
    setOpenMenu(null);
    logout();
    navigate('/login');
  };

  const isGroupActive = (prefixes: string[]) =>
    prefixes.some((p) => location.pathname === p || location.pathname.startsWith(p + '/'));

  const isPathActive = (path: string) =>
    path === '/' ? location.pathname === '/' : location.pathname === path || location.pathname.startsWith(path + '/');

  const itemClass = (path: string, exact = false) => {
    const active = exact ? location.pathname === path : isPathActive(path);
    return `dropdown-item d-flex align-items-center gap-2 ${active ? 'text-warning fw-semibold' : ''}`;
  };

  const isAccountActive = isGroupActive(['/profile', '/login', '/register', '/forgot-password', '/reset-password']);

  return (
    <nav ref={navRef} className="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm sticky-top motoshop-navbar">
      <div className="container">
        <Link className="navbar-brand fw-bold d-flex align-items-center gap-2 text-nowrap me-lg-4" to="/">
          <Bike size={22} className="text-warning" />
          <span>MotoShop</span>
        </Link>

        <button
          className="navbar-toggler"
          type="button"
          aria-label="Mở menu"
          aria-expanded={mobileOpen}
          onClick={() => setMobileOpen((prev) => !prev)}
        >
          <span className="navbar-toggler-icon" />
        </button>

        <div className={`collapse navbar-collapse ${mobileOpen ? 'show' : ''}`}>
          <ul className="navbar-nav me-auto mb-2 mb-lg-0 gap-lg-1">
            {/* 1. Trang chủ */}
            <li className="nav-item">
              <NavLink
                to="/"
                end
                className={({ isActive }) =>
                  `nav-link d-flex align-items-center gap-1 text-nowrap px-lg-3 ${
                    isActive ? 'active text-warning fw-semibold' : ''
                  }`
                }
              >
                <Home size={15} />
                <span>Trang chủ</span>
              </NavLink>
            </li>

            {/* 2. Xe máy (Dropdown) */}
            <li className={`nav-item dropdown ${openMenu === 'vehicles' ? 'show' : ''}`}>
              <button
                type="button"
                className={`nav-link btn btn-link d-flex align-items-center gap-1 text-nowrap px-lg-3 ${
                  isGroupActive(['/vehicles', '/compare', '/quote']) ? 'active text-warning fw-semibold' : ''
                }`}
                aria-expanded={openMenu === 'vehicles'}
                onClick={() => toggle('vehicles')}
              >
                <Bike size={15} />
                <span>Xe máy</span>
                <ChevronDown size={14} className="opacity-75" />
              </button>
              <ul className={`dropdown-menu dropdown-menu-dark shadow ${openMenu === 'vehicles' ? 'show' : ''}`}>
                <li>
                  <Link className={itemClass('/vehicles')} to="/vehicles">
                    <Bike size={15} className="text-warning" /> Danh mục xe máy
                  </Link>
                </li>
                <li>
                  <Link className={itemClass('/compare')} to="/compare">
                    <GitCompare size={15} className="text-info" /> So sánh xe (tối đa 3 xe)
                  </Link>
                </li>
                <li>
                  <Link className={itemClass('/quote')} to="/quote">
                    <Calculator size={15} className="text-success" /> Tính giá lăn bánh &amp; Trả góp
                  </Link>
                </li>
              </ul>
            </li>

            {/* 3. Mua sắm (Dropdown) */}
            <li className={`nav-item dropdown ${openMenu === 'shopping' ? 'show' : ''}`}>
              <button
                type="button"
                className={`nav-link btn btn-link d-flex align-items-center gap-1 text-nowrap px-lg-3 ${
                  isGroupActive(['/cart', '/checkout', '/orders']) ? 'active text-warning fw-semibold' : ''
                }`}
                aria-expanded={openMenu === 'shopping'}
                onClick={() => toggle('shopping')}
              >
                <ShoppingBag size={15} />
                <span>Mua sắm</span>
                {totalQuantity > 0 && (
                  <span className="badge rounded-pill bg-warning text-dark ms-1">{totalQuantity}</span>
                )}
                <ChevronDown size={14} className="opacity-75" />
              </button>
              <ul className={`dropdown-menu dropdown-menu-dark shadow ${openMenu === 'shopping' ? 'show' : ''}`}>
                <li>
                  <Link className={itemClass('/cart')} to="/cart">
                    <ShoppingCart size={15} className="text-warning" />
                    <span>Giỏ hàng</span>
                    {totalQuantity > 0 && (
                      <span className="badge rounded-pill bg-warning text-dark ms-auto">{totalQuantity}</span>
                    )}
                  </Link>
                </li>
                <li>
                  <Link className={itemClass('/checkout')} to={user ? '/checkout' : '/login'}>
                    <ShoppingBag size={15} className="text-success" /> Thanh toán &amp; Đặt xe
                  </Link>
                </li>
                <li>
                  <Link className={itemClass('/orders')} to={user ? '/orders' : '/login'}>
                    <ClipboardList size={15} className="text-info" /> Đơn hàng của tôi
                  </Link>
                </li>
              </ul>
            </li>

            {/* 4. Dịch vụ (Dropdown) */}
            <li className={`nav-item dropdown ${openMenu === 'services' ? 'show' : ''}`}>
              <button
                type="button"
                className={`nav-link btn btn-link d-flex align-items-center gap-1 text-nowrap px-lg-3 ${
                  isGroupActive(['/test-drive', '/notifications']) ? 'active text-warning fw-semibold' : ''
                }`}
                aria-expanded={openMenu === 'services'}
                onClick={() => toggle('services')}
              >
                <Headphones size={15} />
                <span>Dịch vụ</span>
                <ChevronDown size={14} className="opacity-75" />
              </button>
              <ul className={`dropdown-menu dropdown-menu-dark shadow ${openMenu === 'services' ? 'show' : ''}`}>
                <li>
                  <Link className={itemClass('/test-drive')} to={user ? '/test-drive' : '/login'}>
                    <Wrench size={15} className="text-warning" /> Đặt lịch lái thử
                  </Link>
                </li>
                <li>
                  <Link className={itemClass('/notifications')} to={user ? '/notifications' : '/login'}>
                    <Bell size={15} className="text-info" /> Thông báo hệ thống
                  </Link>
                </li>
              </ul>
            </li>

            {/* 5. Quản trị (Dropdown cho STAFF/ADMIN — chỉ vàng khi đang ở /admin) */}
            {isStaffOrAdmin && (
              <li className={`nav-item dropdown ${openMenu === 'admin' ? 'show' : ''}`}>
                <button
                  type="button"
                  className={`nav-link btn btn-link d-flex align-items-center gap-1 text-nowrap px-lg-3 ${
                    isGroupActive(['/admin']) ? 'active text-warning fw-semibold' : ''
                  }`}
                  aria-expanded={openMenu === 'admin'}
                  onClick={() => toggle('admin')}
                >
                  <Shield size={15} />
                  <span>Quản trị</span>
                  <ChevronDown size={14} className="opacity-75" />
                </button>
                <ul className={`dropdown-menu dropdown-menu-dark shadow ${openMenu === 'admin' ? 'show' : ''}`}>
                  <li><Link className={itemClass('/admin', true)} to="/admin">Bảng điều khiển</Link></li>
                  <li><Link className={itemClass('/admin/orders')} to="/admin/orders">Quản lý đơn hàng</Link></li>
                  <li><Link className={itemClass('/admin/test-drives')} to="/admin/test-drives">Quản lý lịch lái thử</Link></li>
                  {isAdmin && (
                    <>
                      <li><hr className="dropdown-divider" /></li>
                      <li><h6 className="dropdown-header text-secondary">Quản trị hệ thống</h6></li>
                      <li><Link className={itemClass('/admin/vehicles')} to="/admin/vehicles">Quản lý mẫu xe</Link></li>
                      <li><Link className={itemClass('/admin/stock')} to="/admin/stock">Kho &amp; Giá nhanh</Link></li>
                      <li><Link className={itemClass('/admin/action-log')} to="/admin/action-log">Nhật ký &amp; Hoàn tác</Link></li>
                      <li><Link className={itemClass('/admin/categories')} to="/admin/categories">Danh mục xe</Link></li>
                      <li><Link className={itemClass('/admin/promotions')} to="/admin/promotions">Mã khuyến mãi</Link></li>
                      <li><Link className={itemClass('/admin/users')} to="/admin/users">Tài khoản &amp; Phân quyền</Link></li>
                      <li><Link className={itemClass('/admin/reports')} to="/admin/reports">Báo cáo thống kê</Link></li>
                    </>
                  )}
                </ul>
              </li>
            )}
          </ul>

          {/* Tài khoản bên phải */}
          <ul className="navbar-nav ms-auto mb-2 mb-lg-0">
            <li className={`nav-item dropdown ${openMenu === 'account' ? 'show' : ''}`}>
              {!user ? (
                <>
                  <button
                    type="button"
                    className={`btn btn-sm d-flex align-items-center gap-2 text-nowrap ${
                      isAccountActive ? 'btn-warning text-dark fw-semibold' : 'btn-outline-light'
                    }`}
                    aria-expanded={openMenu === 'account'}
                    onClick={() => toggle('account')}
                  >
                    <UserCircle size={16} />
                    <span>Tài khoản</span>
                    <ChevronDown size={14} />
                  </button>
                  <ul className={`dropdown-menu dropdown-menu-end dropdown-menu-dark shadow ${openMenu === 'account' ? 'show' : ''}`}>
                    <li>
                      <Link className={itemClass('/login')} to="/login">
                        <LogIn size={15} className="text-info" /> Đăng nhập
                      </Link>
                    </li>
                    <li>
                      <Link className={itemClass('/register')} to="/register">
                        <UserPlus size={15} className="text-success" /> Đăng ký khách hàng
                      </Link>
                    </li>
                    <li><hr className="dropdown-divider" /></li>
                    <li>
                      <Link className={itemClass('/forgot-password')} to="/forgot-password">
                        <KeyRound size={15} className="text-warning" /> Quên mật khẩu
                      </Link>
                    </li>
                  </ul>
                </>
              ) : (
                <>
                  <button
                    type="button"
                    className={`btn btn-sm d-flex align-items-center gap-2 text-nowrap ${
                      isAccountActive ? 'btn-outline-warning text-warning fw-semibold' : 'btn-outline-light'
                    }`}
                    aria-expanded={openMenu === 'account'}
                    onClick={() => toggle('account')}
                  >
                    <UserCheck size={16} />
                    <span className="text-truncate" style={{ maxWidth: 160 }}>{user.fullName}</span>
                    <span className={`badge ${user.role === 'ADMIN' ? 'bg-info text-dark' : user.role === 'STAFF' ? 'bg-warning text-dark' : 'bg-success'}`}>
                      {user.role}
                    </span>
                    <ChevronDown size={14} />
                  </button>
                  <ul className={`dropdown-menu dropdown-menu-end dropdown-menu-dark shadow ${openMenu === 'account' ? 'show' : ''}`}>
                    <li>
                      <div className="px-3 py-2 small text-secondary border-bottom border-secondary-subtle">
                        <div className="fw-semibold text-light">{user.fullName}</div>
                        <div>{user.email}</div>
                      </div>
                    </li>
                    <li>
                      <Link className={itemClass('/profile')} to="/profile">
                        <UserCircle size={15} className="text-info" /> Hồ sơ &amp; Đổi mật khẩu
                      </Link>
                    </li>
                    <li>
                      <Link className={itemClass('/orders')} to="/orders">
                        <ClipboardList size={15} className="text-warning" /> Đơn hàng của tôi
                      </Link>
                    </li>
                    <li><hr className="dropdown-divider" /></li>
                    <li>
                      <button type="button" className="dropdown-item d-flex align-items-center gap-2 text-danger" onClick={handleLogout}>
                        <LogOut size={15} /> Đăng xuất
                      </button>
                    </li>
                  </ul>
                </>
              )}
            </li>
          </ul>
        </div>
      </div>
    </nav>
  );
};
