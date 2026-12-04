import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api, extractErrorMessage, formatCurrency } from '../api/client';
import { InstallmentStrategyType, VehicleSummary, VehicleVariant } from '../types';

interface QuoteFormState {
  vehicleId: number | null;
  variantId: number | null;
  province: string;
  accessoryIds: number[];
  insuranceId: number | null;
  promotionCode: string;
  downPaymentPercent: number;
  installmentMonths: number;
  installmentType: InstallmentStrategyType;
  annualRatePercent: number;
}

interface QuoteOptions {
  vehicles: VehicleSummary[];
  variantsOfSelectedVehicle: VehicleVariant[];
  accessories: { id: number; name: string; price: number }[];
  insurancePackages: { id: number; name: string; price: number }[];
  provinces: Record<string, string>;
  installmentTypes: InstallmentStrategyType[];
}

interface QuoteResult {
  provinceLabel: string;
  priceBreakdown: { label: string; amount: number }[];
  rollingPrice: number;
  downPaymentPercent: number;
  downPaymentAmount: number;
  loanPrincipal: number;
  promotionWarning: string | null;
  installmentPlan: {
    strategyName: string;
    totalInterest: number;
    totalPayment: number;
    schedule: { period: number; principalAmount: number; interestAmount: number; totalAmount: number; closingBalance: number }[];
  } | null;
}

export const QuotePage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const [form, setForm] = useState<QuoteFormState | null>(null);
  const [options, setOptions] = useState<QuoteOptions | null>(null);
  const [result, setResult] = useState<QuoteResult | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const vehicleId = searchParams.get('vehicleId');
    const variantId = searchParams.get('variantId');
    setError(null);
    api.get<{ form: QuoteFormState; options: QuoteOptions; result: QuoteResult | null }>('/quote', {
      params: { vehicleId: vehicleId || undefined, variantId: variantId || undefined },
    }).then((res) => {
      setForm({
        ...res.data.form,
        accessoryIds: res.data.form.accessoryIds ?? [],
        promotionCode: res.data.form.promotionCode ?? '',
      });
      setOptions(res.data.options);
      setResult(res.data.result);
    }).catch((err) => {
      setError(extractErrorMessage(err));
    });
  }, [searchParams]);

  const handleVehicleChange = async (newVehicleId: number) => {
    if (!form) return;
    setError(null);
    try {
      const res = await api.get<{ form: QuoteFormState; options: QuoteOptions; result: QuoteResult | null }>('/quote', {
        params: { vehicleId: newVehicleId },
      });
      setOptions(res.data.options);
      const nextForm: QuoteFormState = {
        ...form,
        vehicleId: newVehicleId,
        variantId: res.data.form.variantId,
      };
      setForm(nextForm);
      const calcRes = await api.post<QuoteResult>('/quote', {
        ...nextForm,
        promotionCode: nextForm.promotionCode.trim() || null,
      });
      setResult(calcRes.data);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleCalculate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form) return;
    setError(null);
    try {
      const res = await api.post<QuoteResult>('/quote', form);
      setResult(res.data);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const toggleAccessory = (id: number) => {
    if (!form) return;
    setForm({
      ...form,
      accessoryIds: form.accessoryIds.includes(id)
        ? form.accessoryIds.filter((x) => x !== id)
        : [...form.accessoryIds, id],
    });
  };

  if (error && (!form || !options)) {
    return (
      <div className="container py-5">
        <div className="alert alert-danger">{error}</div>
      </div>
    );
  }
  if (!form || !options) return <div className="container py-5 text-center"><div className="spinner-border" /></div>;

  return (
    <div className="container py-4">
      <h1 className="h3 fw-bold mb-3">Tính giá lăn bánh (Decorator) &amp; Trả góp (Strategy)</h1>
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="row g-4">
        <div className="col-lg-5">
          <form onSubmit={handleCalculate} className="card border-0 shadow-sm">
            <div className="card-body">
              <div className="mb-3">
                <label className="form-label fw-semibold">Mẫu xe</label>
                <select
                  className="form-select"
                  value={form.vehicleId ?? ''}
                  onChange={(e) => handleVehicleChange(Number(e.target.value))}
                >
                  {options.vehicles.map((v) => (
                    <option key={v.id} value={v.id}>{v.name} — {formatCurrency(v.basePrice)}</option>
                  ))}
                </select>
              </div>

              <div className="mb-3">
                <label className="form-label fw-semibold">Phiên bản màu</label>
                <select
                  className="form-select"
                  value={form.variantId ?? ''}
                  onChange={(e) => setForm({ ...form, variantId: Number(e.target.value) })}
                >
                  {(options.variantsOfSelectedVehicle ?? []).map((vv) => (
                    <option key={vv.id} value={vv.id}>{vv.colorName} ({formatCurrency(vv.effectivePrice)})</option>
                  ))}
                </select>
              </div>

              <div className="mb-3">
                <label className="form-label fw-semibold">Tỉnh / Thành đăng ký</label>
                <select
                  className="form-select"
                  value={form.province}
                  onChange={(e) => setForm({ ...form, province: e.target.value })}
                >
                  {Object.entries(options.provinces).map(([code, label]) => (
                    <option key={code} value={code}>{label}</option>
                  ))}
                </select>
              </div>

              <div className="mb-3">
                <label className="form-label fw-semibold">Phụ kiện tùy chọn</label>
                {options.accessories.map((acc) => (
                  <div className="form-check" key={acc.id}>
                    <input
                      type="checkbox"
                      className="form-check-input"
                      id={`acc-${acc.id}`}
                      checked={form.accessoryIds.includes(acc.id)}
                      onChange={() => toggleAccessory(acc.id)}
                    />
                    <label className="form-check-label" htmlFor={`acc-${acc.id}`}>
                      {acc.name} (+{formatCurrency(acc.price)})
                    </label>
                  </div>
                ))}
              </div>

              <div className="mb-3">
                <label className="form-label fw-semibold">Gói bảo hiểm</label>
                <select
                  className="form-select"
                  value={form.insuranceId ?? ''}
                  onChange={(e) => setForm({ ...form, insuranceId: e.target.value ? Number(e.target.value) : null })}
                >
                  <option value="">Không mua bảo hiểm</option>
                  {(options.insurancePackages ?? []).map((ins) => (
                    <option key={ins.id} value={ins.id}>{ins.name} ({formatCurrency(ins.price)})</option>
                  ))}
                </select>
              </div>

              <div className="mb-3">
                <label className="form-label fw-semibold">Mã khuyến mãi</label>
                <input
                  className="form-control"
                  value={form.promotionCode}
                  onChange={(e) => setForm({ ...form, promotionCode: e.target.value })}
                  placeholder="Ví dụ: TET2026 hoặc GIAM5PT"
                />
              </div>

              <hr />
              <div className="row g-2 mb-3">
                <div className="col-6">
                  <label className="form-label small fw-semibold">Trả trước (%)</label>
                  <input type="number" min={0} max={90} className="form-control" value={form.downPaymentPercent} onChange={(e) => setForm({ ...form, downPaymentPercent: Number(e.target.value) })} />
                </div>
                <div className="col-6">
                  <label className="form-label small fw-semibold">Kỳ hạn (tháng)</label>
                  <select className="form-select" value={form.installmentMonths} onChange={(e) => setForm({ ...form, installmentMonths: Number(e.target.value) })}>
                    <option value={6}>6 tháng</option>
                    <option value={12}>12 tháng</option>
                    <option value={18}>18 tháng</option>
                    <option value={24}>24 tháng</option>
                  </select>
                </div>
                <div className="col-7">
                  <label className="form-label small fw-semibold">Chiến lược tính lãi</label>
                  <select className="form-select" value={form.installmentType} onChange={(e) => setForm({ ...form, installmentType: e.target.value as InstallmentStrategyType })}>
                    <option value="REDUCING_BALANCE">Dư nợ giảm dần</option>
                    <option value="FLAT_RATE">Lãi suất phẳng</option>
                    <option value="ZERO_INTEREST">Ưu đãi 0% lãi suất</option>
                  </select>
                </div>
                <div className="col-5">
                  <label className="form-label small fw-semibold">Lãi năm (%)</label>
                  <input type="number" step="0.1" min={0} className="form-control" value={form.annualRatePercent} onChange={(e) => setForm({ ...form, annualRatePercent: Number(e.target.value) })} />
                </div>
              </div>

              <button type="submit" className="btn btn-primary w-100">Tính giá lăn bánh &amp; Lịch trả góp</button>
            </div>
          </form>
        </div>

        <div className="col-lg-7">
          {result && (
            <>
              {result.promotionWarning && <div className="alert alert-warning">{result.promotionWarning}</div>}

              <div className="card border-0 shadow-sm mb-3">
                <div className="card-header bg-white fw-bold">Bảng chi tiết giá lăn bánh — {result.provinceLabel}</div>
                <div className="card-body p-0">
                  <table className="table mb-0">
                    <tbody>
                      {result.priceBreakdown.map((line, i) => (
                        <tr key={i}>
                          <td className="ps-3">{line.label}</td>
                          <td className={`text-end pe-3 fw-semibold ${line.amount < 0 ? 'text-success' : ''}`}>
                            {formatCurrency(line.amount)}
                          </td>
                        </tr>
                      ))}
                      <tr className="table-primary">
                        <th className="ps-3">Tổng giá lăn bánh</th>
                        <th className="text-end pe-3 text-danger fs-5">{formatCurrency(result.rollingPrice)}</th>
                      </tr>
                    </tbody>
                  </table>
                </div>
              </div>

              {result.installmentPlan && (
                <div className="card border-0 shadow-sm">
                  <div className="card-header bg-white fw-bold">
                    Kế hoạch trả góp ({result.installmentPlan.strategyName})
                  </div>
                  <div className="card-body">
                    <div className="row text-center g-2 mb-3">
                      <div className="col-md-3">
                        <div className="p-2 bg-light rounded">
                          <div className="small text-muted">Trả trước ({result.downPaymentPercent}%)</div>
                          <div className="fw-bold">{formatCurrency(result.downPaymentAmount)}</div>
                        </div>
                      </div>
                      <div className="col-md-3">
                        <div className="p-2 bg-light rounded">
                          <div className="small text-muted">Số tiền vay</div>
                          <div className="fw-bold">{formatCurrency(result.loanPrincipal)}</div>
                        </div>
                      </div>
                      <div className="col-md-3">
                        <div className="p-2 bg-light rounded">
                          <div className="small text-muted">Tổng tiền lãi</div>
                          <div className="fw-bold text-warning">{formatCurrency(result.installmentPlan.totalInterest)}</div>
                        </div>
                      </div>
                      <div className="col-md-3">
                        <div className="p-2 bg-light rounded">
                          <div className="small text-muted">Tổng phải trả</div>
                          <div className="fw-bold text-danger">{formatCurrency(result.installmentPlan.totalPayment)}</div>
                        </div>
                      </div>
                    </div>

                    <div className="table-responsive" style={{ maxHeight: 340 }}>
                      <table className="table table-sm table-striped mb-0">
                        <thead>
                          <tr>
                            <th>Kỳ</th>
                            <th className="text-end">Gốc</th>
                            <th className="text-end">Lãi</th>
                            <th className="text-end">Phải đóng</th>
                            <th className="text-end">Dư nợ còn lại</th>
                          </tr>
                        </thead>
                        <tbody>
                          {result.installmentPlan.schedule.map((row) => (
                            <tr key={row.period}>
                              <td>Kỳ {row.period}</td>
                              <td className="text-end">{formatCurrency(row.principalAmount)}</td>
                              <td className="text-end">{formatCurrency(row.interestAmount)}</td>
                              <td className="text-end fw-semibold">{formatCurrency(row.totalAmount)}</td>
                              <td className="text-end">{formatCurrency(row.closingBalance)}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
};
