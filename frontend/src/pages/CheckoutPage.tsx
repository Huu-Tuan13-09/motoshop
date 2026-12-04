import React, { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { api, extractErrorMessage, formatCurrency } from '../api/client';
import { useCart } from '../context/CartContext';
import { CartItem, OrderConfirmation, PaymentMethod } from '../types';

interface CheckoutOptions {
  accessories: { id: number; name: string; price: number }[];
  insurancePackages: { id: number; name: string; price: number }[];
  provinces: Record<string, string>;
  paymentMethods: PaymentMethod[];
  depositPercentRate: number;
}

const PAYMENT_LABELS: Record<PaymentMethod, string> = {
  BANK_TRANSFER: 'Chuyển khoản ngân hàng (VietQR)',
  CASH_AT_STORE: 'Thanh toán trực tiếp tại cửa hàng MotoShop',
  VNPAY: 'Cổng thanh toán VNPay',
  MOMO: 'Ví điện tử MoMo',
};

export const CheckoutPage: React.FC = () => {
  const navigate = useNavigate();
  const { items: ctxItems, subtotal: ctxSubtotal, refreshCart, clearCart, clearLocalCart } = useCart();
  const [items, setItems] = useState<CartItem[]>(ctxItems);
  const [subtotal, setSubtotal] = useState(ctxSubtotal);
  const [options, setOptions] = useState<CheckoutOptions | null>(null);
  const [province, setProvince] = useState('HA_NOI');
  const [accessoryIds, setAccessoryIds] = useState<number[]>([]);
  const [insuranceId, setInsuranceId] = useState<number | null>(null);
  const [promotionCode, setPromotionCode] = useState('');
  const [payFull, setPayFull] = useState(false);
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>('BANK_TRANSFER');
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [confirmation, setConfirmation] = useState<OrderConfirmation | null>(null);

  const idempotencyKey = useMemo(() => crypto.randomUUID(), []);

  useEffect(() => {
    Promise.all([
      refreshCart(),
      api.get<CheckoutOptions>('/checkout/options'),
    ]).then(([cartData, optRes]) => {
      setItems(cartData.items);
      setSubtotal(cartData.subtotal);
      setOptions(optRes.data);
    }).catch((err) => setError(extractErrorMessage(err)));
  }, [refreshCart]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      const res = await api.post<OrderConfirmation>(
        '/checkout',
        {
          items: items.map((i) => ({ variantId: i.variantId, quantity: i.quantity })),
          province,
          accessoryIds,
          insuranceId,
          promotionCode: promotionCode.trim() || null,
          payFull,
          paymentMethod,
        },
        {
          headers: { 'Idempotency-Key': idempotencyKey },
        }
      );
      await clearCart().catch(() => clearLocalCart());
      setConfirmation(res.data);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  if (confirmation) {
    return (
      <div className="container py-5" style={{ maxWidth: 680 }}>
        <div className="card border-0 shadow-sm">
          <div className="card-body p-4">
            <span className="badge bg-success mb-2">Đơn hàng #{confirmation.orderId}</span>
            <h1 className="h4 fw-bold mb-2">Đặt xe thành công!</h1>
            <p className="text-muted">{confirmation.message}</p>

            <div className="p-3 bg-light rounded mb-3">
              <div><strong>Tổng giá lăn bánh:</strong> {formatCurrency(confirmation.totalPrice)}</div>
              <div><strong>Số tiền cần thanh toán / đặt cọc:</strong> <span className="text-danger fw-bold">{formatCurrency(confirmation.depositAmount)}</span></div>
              <div><strong>Mã giao dịch:</strong> <code>{confirmation.transactionRef}</code></div>
            </div>

            {confirmation.paymentMethod === 'BANK_TRANSFER' && confirmation.paymentUrl && (
              <div className="text-center border rounded p-3 mb-3 bg-white">
                <p className="fw-semibold mb-2">Quét mã VietQR để chuyển khoản</p>
                <img src={confirmation.paymentUrl} alt="VietQR" style={{ maxWidth: 260 }} className="img-fluid mb-2" />
                <div className="small text-muted">Nội dung chuyển khoản: <code>{confirmation.transactionRef}</code></div>
              </div>
            )}

            {(confirmation.paymentMethod === 'VNPAY' || confirmation.paymentMethod === 'MOMO') && confirmation.paymentUrl && (
              <div className="mb-3">
                <a href={confirmation.paymentUrl} className="btn btn-success w-100">
                  Chuyển sang cổng thanh toán {confirmation.paymentMethod} →
                </a>
              </div>
            )}

            <div className="d-flex gap-2">
              <button type="button" className="btn btn-primary" onClick={() => navigate(`/orders/${confirmation.orderId}`)}>
                Xem chi tiết đơn hàng
              </button>
              <Link to="/vehicles" className="btn btn-outline-secondary">Tiếp tục xem xe</Link>
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (!options) return <div className="container py-5 text-center"><div className="spinner-border" /></div>;

  if (items.length === 0) {
    return (
      <div className="container py-5">
        <div className="alert alert-warning">
          Giỏ hàng đang trống. <Link to="/vehicles">Quay lại danh mục xe</Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Thanh toán &amp; Đặt xe</h1>
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="row g-4">
        <div className="col-lg-7">
          <form onSubmit={handleSubmit} className="card border-0 shadow-sm">
            <div className="card-body">
              <div className="mb-3">
                <label className="form-label fw-semibold">Tỉnh / Thành phố đăng ký</label>
                <select className="form-select" value={province} onChange={(e) => setProvince(e.target.value)}>
                  {Object.entries(options.provinces).map(([code, label]) => (
                    <option key={code} value={code}>{label}</option>
                  ))}
                </select>
              </div>

              <div className="mb-3">
                <label className="form-label fw-semibold">Phụ kiện mua kèm</label>
                {options.accessories.map((acc) => (
                  <div className="form-check" key={acc.id}>
                    <input
                      type="checkbox"
                      className="form-check-input"
                      id={`ck-acc-${acc.id}`}
                      checked={accessoryIds.includes(acc.id)}
                      onChange={() =>
                        setAccessoryIds((prev) =>
                          prev.includes(acc.id) ? prev.filter((x) => x !== acc.id) : [...prev, acc.id]
                        )
                      }
                    />
                    <label className="form-check-label" htmlFor={`ck-acc-${acc.id}`}>
                      {acc.name} (+{formatCurrency(acc.price)})
                    </label>
                  </div>
                ))}
              </div>

              <div className="mb-3">
                <label className="form-label fw-semibold">Gói bảo hiểm</label>
                <select className="form-select" value={insuranceId ?? ''} onChange={(e) => setInsuranceId(e.target.value ? Number(e.target.value) : null)}>
                  <option value="">Không chọn</option>
                  {(options.insurancePackages ?? []).map((ins) => (
                    <option key={ins.id} value={ins.id}>{ins.name} (+{formatCurrency(ins.price)})</option>
                  ))}
                </select>
              </div>

              <div className="mb-3">
                <label className="form-label fw-semibold">Mã khuyến mãi</label>
                <input className="form-control" value={promotionCode} onChange={(e) => setPromotionCode(e.target.value)} placeholder="TET2026 / GIAM5PT" />
              </div>

              <div className="mb-3">
                <label className="form-label fw-semibold">Hình thức thanh toán</label>
                <div className="form-check">
                  <input className="form-check-input" type="radio" id="payDeposit" checked={!payFull} onChange={() => setPayFull(false)} />
                  <label className="form-check-label" htmlFor="payDeposit">
                    Đặt cọc trước ({Math.round((options.depositPercentRate ?? 0.1) * 100)}% giá trị đơn hàng)
                  </label>
                </div>
                <div className="form-check">
                  <input className="form-check-input" type="radio" id="payFull" checked={payFull} onChange={() => setPayFull(true)} />
                  <label className="form-check-label" htmlFor="payFull">Thanh toán 100%</label>
                </div>
              </div>

              <div className="mb-4">
                <label className="form-label fw-semibold">Phương thức thanh toán</label>
                {options.paymentMethods.map((pm) => (
                  <div className="form-check" key={pm}>
                    <input
                      className="form-check-input"
                      type="radio"
                      name="paymentMethod"
                      id={`pm-${pm}`}
                      checked={paymentMethod === pm}
                      onChange={() => setPaymentMethod(pm)}
                    />
                    <label className="form-check-label" htmlFor={`pm-${pm}`}>{PAYMENT_LABELS[pm]}</label>
                  </div>
                ))}
              </div>

              <button type="submit" disabled={submitting} className="btn btn-primary btn-lg w-100">
                {submitting ? 'Đang xử lý đơn hàng...' : 'Xác nhận đặt xe'}
              </button>
            </div>
          </form>
        </div>

        <div className="col-lg-5">
          <div className="card border-0 shadow-sm">
            <div className="card-header bg-white fw-bold">Xe trong đơn hàng</div>
            <div className="card-body">
              {items.map((item) => (
                <div key={item.variantId} className="d-flex justify-content-between mb-2 pb-2 border-bottom">
                  <div>
                    <div className="fw-semibold">{item.vehicleName}</div>
                    <small className="text-muted">{item.colorName} × {item.quantity}</small>
                  </div>
                  <div className="fw-semibold">{formatCurrency(item.unitPrice * item.quantity)}</div>
                </div>
              ))}
              <div className="d-flex justify-content-between fw-bold mt-2">
                <span>Tạm tính tiền xe:</span>
                <span className="text-danger">{formatCurrency(subtotal)}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export const PaymentReturnPage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const vnpCode = searchParams.get('vnp_ResponseCode');
  const momoCode = searchParams.get('resultCode');
  const isSuccess = vnpCode === '00' || momoCode === '0';

  return (
    <div className="container py-5" style={{ maxWidth: 560 }}>
      <div className="card border-0 shadow-sm text-center p-4">
        <h1 className={`h3 fw-bold ${isSuccess ? 'text-success' : 'text-warning'}`}>
          {isSuccess ? 'Thanh toán thành công!' : 'Đã nhận phản hồi từ cổng thanh toán'}
        </h1>
        <p className="text-muted">
          Hệ thống đang cập nhật trạng thái giao dịch. Bạn có thể kiểm tra trạng thái mới nhất trong mục Đơn hàng.
        </p>
        <div className="d-flex justify-content-center gap-2">
          <Link to="/orders" className="btn btn-primary">Xem đơn hàng của tôi</Link>
          <Link to="/" className="btn btn-outline-secondary">Về trang chủ</Link>
        </div>
      </div>
    </div>
  );
};
