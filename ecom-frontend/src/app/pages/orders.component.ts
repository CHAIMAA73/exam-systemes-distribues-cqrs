import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ApiService } from '../services/api.service';
import { AuthService } from '../services/auth.service';
import { NEXT_STATUS, Order, OrderStatus } from '../services/models';

@Component({
  selector: 'app-orders',
  standalone: true,
  imports: [DatePipe, DecimalPipe],
  template: `
  <h2>Commandes</h2>
  @if (message) { <div class="msg err">{{ message }}</div> }
  <div class="card">
    <table>
      <tr><th>Date</th><th>Client</th><th>Livraison</th><th>Adresse</th><th>Lignes</th><th>Total (DH)</th><th>Statut</th>
        @if (auth.isAdmin) { <th>Actions</th> }</tr>
      @for (o of orders; track o.id) {
        <tr>
          <td>{{ o.orderDate | date:'dd/MM/yyyy HH:mm:ss' }}</td><td>{{ o.customerId.substring(0, 8) }}…</td>
          <td>{{ o.deliveryDate }}</td><td>{{ o.deliveryAddress }}</td><td>{{ o.lines.length }}</td>
          <td>{{ o.total | number:'1.2-2' }}</td><td><span class="status {{ o.status }}">{{ o.status }}</span></td>
          @if (auth.isAdmin) {
            <td>@for (s of next(o.status); track s) { <button class="secondary" (click)="change(o, s)">{{ s }}</button>&nbsp; }</td>
          }
        </tr>
      }
    </table>
  </div>`
})
export class OrdersComponent implements OnInit, OnDestroy {
  private api = inject(ApiService);
  auth = inject(AuthService);
  orders: Order[] = [];
  message = '';
  private timer?: any;

  ngOnInit() { this.load(); this.timer = setInterval(() => this.load(), 3000); }
  ngOnDestroy() { clearInterval(this.timer); }
  load() { this.api.getOrders().subscribe(o => this.orders = o.sort((a, b) => (b.orderDate ?? '').localeCompare(a.orderDate ?? ''))); }
  next(s?: OrderStatus) { return s ? NEXT_STATUS[s] ?? [] : []; }
  change(o: Order, s: OrderStatus) {
    this.api.changeOrderStatus(o.id!, s).subscribe({ next: () => setTimeout(() => this.load(), 500), error: e => this.message = e.error });
  }
}
