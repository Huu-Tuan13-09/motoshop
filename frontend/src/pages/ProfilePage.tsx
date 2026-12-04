import React, { useEffect, useState } from 'react';
import { api, extractErrorMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { UserDto } from '../types';

export const ProfilePage: React.FC = () => {
  const { user, updateUser } = useAuth();
  const [fullName, setFullName] = useState(user?.fullName ?? '');
  const [phone, setPhone] = useState(user?.phone ?? '');
  const [profileMsg, setProfileMsg] = useState<string | null>(null);
  const [profileErr, setProfileErr] = useState<string | null>(null);

  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [pwMsg, setPwMsg] = useState<string | null>(null);
  const [pwErr, setPwErr] = useState<string | null>(null);

  useEffect(() => {
    if (user) {
      setFullName(user.fullName);
      setPhone(user.phone);
    }
  }, [user]);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setProfileMsg(null);
    setProfileErr(null);
    try {
      const res = await api.put<UserDto>('/auth/me', { fullName, phone });
      updateUser(res.data);
      setProfileMsg('Đã cập nhật thông tin cá nhân thành công.');
    } catch (err) {
      setProfileErr(extractErrorMessage(err));
    }
  };

  const handleChangePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setPwMsg(null);
    setPwErr(null);
    try {
      const res = await api.post<{ message: string }>('/auth/change-password', {
        currentPassword,
        newPassword,
        confirmPassword,
      });
      setPwMsg(res.data.message);
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
    } catch (err) {
      setPwErr(extractErrorMessage(err));
    }
  };

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Hồ sơ cá nhân &amp; Bảo mật tài khoản</h1>
      <div className="row g-4">
        <div className="col-lg-6">
          <form onSubmit={handleSaveProfile} className="card border-0 shadow-sm h-100">
            <div className="card-header bg-white fw-bold">Thông tin tài khoản</div>
            <div className="card-body">
              {profileMsg && <div className="alert alert-success">{profileMsg}</div>}
              {profileErr && <div className="alert alert-danger">{profileErr}</div>}

              <div className="mb-3">
                <label className="form-label small fw-semibold">Email</label>
                <input className="form-control" disabled value={user?.email ?? ''} />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Vai trò</label>
                <div>
                  <span className="badge bg-dark">{user?.role}</span>
                </div>
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Họ và tên</label>
                <input
                  className="form-control"
                  required
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Số điện thoại</label>
                <input
                  className="form-control"
                  required
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                />
              </div>
              <button type="submit" className="btn btn-primary">Lưu thông tin</button>
            </div>
          </form>
        </div>

        <div className="col-lg-6">
          <form onSubmit={handleChangePassword} className="card border-0 shadow-sm h-100">
            <div className="card-header bg-white fw-bold">Đổi mật khẩu</div>
            <div className="card-body">
              {pwMsg && <div className="alert alert-success">{pwMsg}</div>}
              {pwErr && <div className="alert alert-danger">{pwErr}</div>}

              <div className="mb-3">
                <label className="form-label small fw-semibold">Mật khẩu hiện tại</label>
                <input
                  type="password"
                  className="form-control"
                  required
                  value={currentPassword}
                  onChange={(e) => setCurrentPassword(e.target.value)}
                />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">
                  Mật khẩu mới (tối thiểu 8 ký tự, gồm chữ hoa, thường, số)
                </label>
                <input
                  type="password"
                  className="form-control"
                  required
                  value={newPassword}
                  onChange={(e) => setNewPassword(e.target.value)}
                />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Xác nhận mật khẩu mới</label>
                <input
                  type="password"
                  className="form-control"
                  required
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                />
              </div>
              <button type="submit" className="btn btn-warning fw-semibold">Đổi mật khẩu</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};
