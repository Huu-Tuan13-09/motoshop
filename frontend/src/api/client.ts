import axios from 'axios';

export const TOKEN_KEY = 'motoshop_jwt';
export const USER_KEY = 'motoshop_user';

export const api = axios.create({
  baseURL: '/api/v1',
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401 && localStorage.getItem(TOKEN_KEY)) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
    }
    return Promise.reject(err);
  }
);

export function formatCurrency(value?: number | null): string {
  if (value == null) return '0 ₫';
  return new Intl.NumberFormat('vi-VN').format(value) + ' ₫';
}

export function extractErrorMessage(err: unknown, fallback = 'Đã xảy ra lỗi, vui lòng thử lại.'): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as { message?: string; fieldErrors?: Record<string, string> } | undefined;
    if (data?.fieldErrors) {
      const firstErr = Object.values(data.fieldErrors)[0];
      if (firstErr) return firstErr;
    }
    if (data?.message) return data.message;
  }
  return fallback;
}
