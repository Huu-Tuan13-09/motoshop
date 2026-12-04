import React from 'react';
import { Link, Route, Routes } from 'react-router-dom';
import { Navbar } from './components/Navbar';
import { Footer } from './components/Footer';
import { ProtectedRoute } from './components/ProtectedRoute';
import { HomePage } from './pages/HomePage';
import { VehiclesPage } from './pages/VehiclesPage';
import { VehicleDetailPage } from './pages/VehicleDetailPage';
import { ComparePage } from './pages/ComparePage';
import { QuotePage } from './pages/QuotePage';
import { LoginPage, RegisterPage, ForgotPasswordPage, ResetPasswordPage } from './pages/AuthPages';
import { ProfilePage } from './pages/ProfilePage';
import { CartPage } from './pages/CartPage';
import { CheckoutPage, PaymentReturnPage } from './pages/CheckoutPage';
import { OrdersPage, OrderDetailPage } from './pages/OrdersPage';
import { TestDrivePage } from './pages/TestDrivePage';
import { NotificationsPage } from './pages/NotificationsPage';
import { AdminDashboardPage } from './pages/admin/AdminDashboardPage';
import { AdminOrdersPage } from './pages/admin/AdminOrdersPage';
import { AdminVehiclesPage, AdminVehicleFormPage } from './pages/admin/AdminVehiclesPage';
import { AdminStockPage, AdminActionLogPage } from './pages/admin/AdminStockAndLogPage';
import {
  AdminCategoriesPage,
  AdminPromotionsPage,
  AdminTestDrivesPage,
  AdminUsersPage,
  AdminReportsPage,
} from './pages/admin/AdminCatalogOpsPage';

export default function App() {
  return (
    <>
      <Navbar />
      <main className="flex-grow-1">
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/vehicles" element={<VehiclesPage />} />
          <Route path="/vehicles/:id" element={<VehicleDetailPage />} />
          <Route path="/compare" element={<ComparePage />} />
          <Route path="/quote" element={<QuotePage />} />
          <Route path="/cart" element={<CartPage />} />

          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/forgot-password" element={<ForgotPasswordPage />} />
          <Route path="/reset-password" element={<ResetPasswordPage />} />
          <Route path="/payment/return" element={<PaymentReturnPage />} />

          <Route path="/checkout" element={<ProtectedRoute><CheckoutPage /></ProtectedRoute>} />
          <Route path="/orders" element={<ProtectedRoute><OrdersPage /></ProtectedRoute>} />
          <Route path="/orders/:id" element={<ProtectedRoute><OrderDetailPage /></ProtectedRoute>} />
          <Route path="/test-drive" element={<ProtectedRoute><TestDrivePage /></ProtectedRoute>} />
          <Route path="/notifications" element={<ProtectedRoute><NotificationsPage /></ProtectedRoute>} />
          <Route path="/profile" element={<ProtectedRoute><ProfilePage /></ProtectedRoute>} />

          <Route path="/admin" element={<ProtectedRoute roles={['STAFF', 'ADMIN']}><AdminDashboardPage /></ProtectedRoute>} />
          <Route path="/admin/orders" element={<ProtectedRoute roles={['STAFF', 'ADMIN']}><AdminOrdersPage /></ProtectedRoute>} />
          <Route path="/admin/test-drives" element={<ProtectedRoute roles={['STAFF', 'ADMIN']}><AdminTestDrivesPage /></ProtectedRoute>} />

          <Route path="/admin/vehicles" element={<ProtectedRoute roles={['ADMIN']}><AdminVehiclesPage /></ProtectedRoute>} />
          <Route path="/admin/vehicles/new" element={<ProtectedRoute roles={['ADMIN']}><AdminVehicleFormPage /></ProtectedRoute>} />
          <Route path="/admin/vehicles/:id/edit" element={<ProtectedRoute roles={['ADMIN']}><AdminVehicleFormPage /></ProtectedRoute>} />
          <Route path="/admin/categories" element={<ProtectedRoute roles={['ADMIN']}><AdminCategoriesPage /></ProtectedRoute>} />
          <Route path="/admin/promotions" element={<ProtectedRoute roles={['ADMIN']}><AdminPromotionsPage /></ProtectedRoute>} />
          <Route path="/admin/stock" element={<ProtectedRoute roles={['ADMIN']}><AdminStockPage /></ProtectedRoute>} />
          <Route path="/admin/action-log" element={<ProtectedRoute roles={['ADMIN']}><AdminActionLogPage /></ProtectedRoute>} />
          <Route path="/admin/users" element={<ProtectedRoute roles={['ADMIN']}><AdminUsersPage /></ProtectedRoute>} />
          <Route path="/admin/reports" element={<ProtectedRoute roles={['ADMIN']}><AdminReportsPage /></ProtectedRoute>} />
          <Route
            path="*"
            element={
              <div className="container py-5 text-center">
                <h1 className="h3 fw-bold mb-2">404 — Không tìm thấy trang</h1>
                <p className="text-muted mb-3">Đường dẫn bạn truy cập không tồn tại hoặc đã thay đổi.</p>
                <Link to="/" className="btn btn-primary">Quay về trang chủ</Link>
              </div>
            }
          />
        </Routes>
      </main>
      <Footer />
    </>
  );
}
