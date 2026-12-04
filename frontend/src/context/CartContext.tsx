import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { api } from '../api/client';
import { CartItem } from '../types';

const CART_STORAGE_KEY = 'motoshop_cart_items';

interface CartPayload {
  items: CartItem[];
  subtotal: number;
}

interface CartContextValue {
  items: CartItem[];
  subtotal: number;
  totalQuantity: number;
  loading: boolean;
  refreshCart: () => Promise<CartPayload>;
  addToCart: (variantId: number, quantity: number) => Promise<CartPayload>;
  updateCartQty: (variantId: number, quantity: number) => Promise<CartPayload>;
  removeFromCart: (variantId: number) => Promise<CartPayload>;
  clearCart: () => Promise<void>;
  clearLocalCart: () => void;
}

const CartContext = createContext<CartContextValue | null>(null);

let activeRefreshPromise: Promise<CartPayload> | null = null;

function readStoredCart(): CartItem[] {
  try {
    const raw = localStorage.getItem(CART_STORAGE_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? (parsed as CartItem[]) : [];
  } catch {
    return [];
  }
}

function calcSubtotal(list: CartItem[]): number {
  return list.reduce((sum, item) => sum + item.unitPrice * item.quantity, 0);
}

export const CartProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [items, setItems] = useState<CartItem[]>(() => readStoredCart());
  const [subtotal, setSubtotal] = useState<number>(() => calcSubtotal(readStoredCart()));
  const [loading, setLoading] = useState<boolean>(false);

  const syncState = useCallback((nextItems: CartItem[], nextSubtotal?: number) => {
    const safeItems = nextItems ?? [];
    const computedSubtotal = nextSubtotal !== undefined ? nextSubtotal : calcSubtotal(safeItems);
    setItems(safeItems);
    setSubtotal(computedSubtotal);
    try {
      localStorage.setItem(CART_STORAGE_KEY, JSON.stringify(safeItems));
    } catch {
      // Ignore storage quota errors
    }
    return { items: safeItems, subtotal: computedSubtotal };
  }, []);

  const refreshCart = useCallback(async (): Promise<CartPayload> => {
    if (activeRefreshPromise) {
      return activeRefreshPromise;
    }

    activeRefreshPromise = (async () => {
      setLoading(true);
      try {
        const res = await api.get<CartPayload>('/cart');
        const serverItems = res.data.items ?? [];
        if (serverItems.length === 0) {
          const stored = readStoredCart().filter((st) => st.variantId > 0 && st.quantity > 0);
          if (stored.length > 0) {
            let latest: CartPayload = { items: [], subtotal: 0 };
            for (const st of stored) {
              const safeQty = Math.min(st.quantity, Math.max(1, st.availableStock || st.quantity));
              try {
                const r = await api.post<CartPayload>('/cart/items', {
                  variantId: st.variantId,
                  quantity: safeQty,
                });
                latest = r.data;
              } catch {
                // Bo qua neu bien the khong con kha dung hoac het ton kho
              }
            }
            return syncState(latest.items, latest.subtotal);
          }
        }
        return syncState(serverItems, res.data.subtotal);
      } finally {
        setLoading(false);
        activeRefreshPromise = null;
      }
    })();

    return activeRefreshPromise;
  }, [syncState]);

  useEffect(() => {
    refreshCart().catch(() => { });
  }, [refreshCart]);

  const addToCart = async (variantId: number, quantity: number): Promise<CartPayload> => {
    const res = await api.post<CartPayload>('/cart/items', { variantId, quantity });
    return syncState(res.data.items, res.data.subtotal);
  };

  const updateCartQty = async (variantId: number, quantity: number): Promise<CartPayload> => {
    const res = await api.put<CartPayload>(`/cart/items/${variantId}`, { quantity });
    return syncState(res.data.items, res.data.subtotal);
  };

  const removeFromCart = async (variantId: number): Promise<CartPayload> => {
    const res = await api.delete<CartPayload>(`/cart/items/${variantId}`);
    return syncState(res.data.items, res.data.subtotal);
  };

  const clearCart = async (): Promise<void> => {
    await api.delete('/cart');
    syncState([], 0);
  };

  const clearLocalCart = () => {
    syncState([], 0);
  };

  const totalQuantity = items.reduce((sum, item) => sum + item.quantity, 0);

  return (
    <CartContext.Provider
      value={{
        items,
        subtotal,
        totalQuantity,
        loading,
        refreshCart,
        addToCart,
        updateCartQty,
        removeFromCart,
        clearCart,
        clearLocalCart,
      }}
    >
      {children}
    </CartContext.Provider>
  );
};

export function useCart(): CartContextValue {
  const ctx = useContext(CartContext);
  if (!ctx) throw new Error('useCart must be used inside CartProvider');
  return ctx;
}
