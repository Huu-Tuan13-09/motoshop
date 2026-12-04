export type Role = 'GUEST' | 'CUSTOMER' | 'STAFF' | 'ADMIN';
export type VehicleType = 'MOTORBIKE' | 'SCOOTER';
export type VehicleStatus = 'ACTIVE' | 'HIDDEN' | 'DRAFT' | 'DISCONTINUED';
export type OrderStatus = 'PENDING' | 'CONFIRMED' | 'DEPOSITED' | 'READY' | 'DELIVERED' | 'CANCELLED';
export type PaymentMethod = 'VNPAY' | 'MOMO' | 'BANK_TRANSFER' | 'CASH_AT_STORE';
export type PaymentStatus = 'PENDING' | 'SUCCESS' | 'FAILED' | 'REFUNDED';
export type PromotionType = 'FIXED' | 'PERCENT';
export type TestDriveStatus = 'PENDING' | 'CONFIRMED' | 'COMPLETED' | 'CANCELLED';
export type InstallmentStrategyType = 'FLAT_RATE' | 'REDUCING_BALANCE' | 'ZERO_INTEREST';

export interface UserDto {
  id: number;
  email: string;
  fullName: string;
  phone: string;
  role: Role;
  enabled: boolean;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: UserDto;
}

export interface CursorPageDto<T> {
  items: T[];
  nextCursor: number | null;
  hasNext: boolean;
  limit: number;
}

export interface CategoryNode {
  id: number | null;
  name: string;
  productCount: number;
  children: CategoryNode[];
  leaf: boolean;
}

export interface VehicleSummary {
  id: number;
  name: string;
  brandName: string;
  vehicleType: VehicleType;
  vehicleTypeLabel: string;
  basePrice: number;
  engineCc: number;
  imageUrl: string;
  totalStock: number;
  colorNames: string[];
}

export interface VehicleVariant {
  id: number;
  colorName: string;
  colorHex: string;
  priceAdjustment: number;
  effectivePrice: number;
  stockQty: number;
  sku: string;
}

export interface VehicleDetail {
  id: number;
  name: string;
  vehicleType: VehicleType;
  vehicleTypeLabel: string;
  brandId: number;
  brandName: string;
  categoryId: number;
  categoryName: string;
  basePrice: number;
  engineCc: number;
  fuelConsumption: string;
  weight: number;
  seatHeight: number;
  imageUrl: string;
  description: string;
  status: VehicleStatus;
  gearCount: number | null;
  clutchType: string | null;
  trunkCapacity: number | null;
  smartKey: boolean | null;
  variants: VehicleVariant[];
}

export interface HomeSummary {
  totalActiveVehicles: number;
  motorbikeCount: number;
  scooterCount: number;
  brandCount: number;
  featuredVehicles: {
    id: number;
    name: string;
    brandName: string;
    vehicleTypeLabel: string;
    basePrice: number;
    engineCc: number;
    imageUrl: string;
  }[];
}

export interface CartItem {
  variantId: number;
  vehicleId: number;
  vehicleName: string;
  colorName: string;
  colorHex: string;
  sku: string;
  unitPrice: number;
  quantity: number;
  availableStock: number;
  imageUrl: string;
}

export interface OrderConfirmation {
  orderId: number;
  status: OrderStatus;
  totalPrice: number;
  depositAmount: number;
  paymentMethod: PaymentMethod;
  paymentStatus: PaymentStatus;
  transactionRef: string;
  paymentUrl: string | null;
  message: string;
}

export interface OrderSummary {
  id: number;
  status: OrderStatus;
  statusLabel: string;
  totalPrice: number;
  depositAmount: number;
  paymentMethodLabel: string;
  createdAt: string;
  totalVehicles: number;
  primaryVehicleName: string;
}

export interface OrderDetail {
  id: number;
  status: OrderStatus;
  statusLabel: string;
  customerName: string;
  customerEmail: string;
  customerPhone: string;
  province: string;
  totalPrice: number;
  depositAmount: number;
  paymentMethodLabel: string;
  promotionCode: string | null;
  insuranceName: string | null;
  createdAt: string;
  cancellableByCustomer: boolean;
  items: {
    vehicleName: string;
    colorName: string;
    sku: string;
    quantity: number;
    unitPrice: number;
    lineTotal: number;
  }[];
  accessories: { name: string; price: number }[];
  payments: {
    gatewayLabel: string;
    amount: number;
    status: PaymentStatus;
    transactionRef: string;
  }[];
  histories: {
    fromStatusLabel: string;
    toStatusLabel: string;
    changedBy: string;
    changedAt: string;
  }[];
}

export interface NotificationItem {
  id: number;
  channel: 'EMAIL' | 'SMS' | 'IN_APP';
  title: string;
  content: string;
  sentAt: string;
  read: boolean;
  deliveryStatus: string;
}

export interface TestDriveItem {
  id: number;
  vehicleId: number;
  vehicleName: string;
  customerName: string;
  customerEmail: string;
  customerPhone: string;
  scheduledAt: string;
  status: TestDriveStatus;
  statusLabel: string;
  canCancel: boolean;
}
