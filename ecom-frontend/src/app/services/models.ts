export type ProductState = 'DISPONIBLE' | 'RUPTURE' | 'PRODUCTION' | 'ABANDON';
export type OrderStatus = 'CREATED' | 'ACTIVATED' | 'ABANDONED' | 'IN_PREPARATION' | 'SHIPPED' | 'DELIVERED';

export interface Customer { id?: string; name: string; address: string; email: string; phone: string; }
export interface Category { id?: string; name: string; description: string; }
export interface Product { id?: string; name: string; price: number; quantity: number; state: ProductState; category?: Category; categoryId?: string; }
export interface OrderLine { id?: string; productId: string; quantity: number; unitPrice: number; discount: number; }
export interface Order {
  id?: string; customerId: string; orderDate?: string; deliveryDate: string; deliveryAddress: string;
  status?: OrderStatus; total?: number; lines: OrderLine[];
}
export interface WindowStats { windowStart: number; windowEnd: number; count: number; total: number; }

export const NEXT_STATUS: Partial<Record<OrderStatus, OrderStatus[]>> = {
  CREATED: ['ACTIVATED', 'ABANDONED'],
  ACTIVATED: ['IN_PREPARATION', 'ABANDONED'],
  IN_PREPARATION: ['SHIPPED'],
  SHIPPED: ['DELIVERED']
};
