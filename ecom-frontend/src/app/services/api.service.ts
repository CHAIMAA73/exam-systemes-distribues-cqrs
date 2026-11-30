import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { GATEWAY_URL } from './config';
import { Category, Customer, Order, OrderStatus, Product, ProductState, WindowStats } from './models';

/**
 * Accès aux micro-services via la Gateway.
 * Partie Command : POST/PUT sur /commands/** — Partie Query : GET sur /query/**
 */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  private customers = `${GATEWAY_URL}/customer-service`;
  private inventory = `${GATEWAY_URL}/inventory-service`;
  private orders = `${GATEWAY_URL}/order-service`;
  private analytics = `${GATEWAY_URL}/analytics-service`;
  private text = { responseType: 'text' as const };

  // ----- Customer-Service
  getCustomers(): Observable<Customer[]> { return this.http.get<Customer[]>(`${this.customers}/query/customers`); }
  createCustomer(c: Customer) { return this.http.post(`${this.customers}/commands/customers/create`, c, this.text); }
  updateCustomer(id: string, c: Customer) { return this.http.put(`${this.customers}/commands/customers/update/${id}`, c, this.text); }

  // ----- Inventory-Service
  getCategories(): Observable<Category[]> { return this.http.get<Category[]>(`${this.inventory}/query/categories`); }
  createCategory(c: Category) { return this.http.post(`${this.inventory}/commands/categories/create`, c, this.text); }
  getProducts(): Observable<Product[]> { return this.http.get<Product[]>(`${this.inventory}/query/products`); }
  createProduct(p: Product) { return this.http.post(`${this.inventory}/commands/products/create`, p, this.text); }
  changeProductState(id: string, s: ProductState) { return this.http.put(`${this.inventory}/commands/products/${id}/state/${s}`, {}, this.text); }

  // ----- Order-Service
  getOrders(): Observable<Order[]> { return this.http.get<Order[]>(`${this.orders}/query/orders`); }
  createOrder(o: Order) { return this.http.post(`${this.orders}/commands/orders/create`, o, this.text); }
  changeOrderStatus(id: string, s: OrderStatus) { return this.http.put(`${this.orders}/commands/orders/${id}/status/${s}`, {}, this.text); }

  // ----- Analytics-Service (Kafka Streams)
  getStats(seconds = 60): Observable<WindowStats[]> { return this.http.get<WindowStats[]>(`${this.analytics}/analytics/stats?seconds=${seconds}`); }
}
