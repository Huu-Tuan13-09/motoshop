import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Role } from '../types';

interface Props {
  roles?: Role[];
  children: React.ReactNode;
}

export const ProtectedRoute: React.FC<Props> = ({ roles, children }) => {
  const { user, loading } = useAuth();

  if (loading) {
    return (
      <div className="container py-5 text-center">
        <div className="spinner-border text-primary" role="status" />
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (roles && !roles.includes(user.role)) {
    return (
      <div className="container py-5">
        <div className="alert alert-danger">
          <h4 className="alert-heading">403 — Không có quyền truy cập</h4>
          <p className="mb-0">Tài khoản ({user.role}) của bạn không được phép truy cập khu vực này.</p>
        </div>
      </div>
    );
  }

  return <>{children}</>;
};
