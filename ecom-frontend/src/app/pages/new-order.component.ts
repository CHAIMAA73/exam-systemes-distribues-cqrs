import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DecimalPipe } from '@angular/common';
import { Router } from '@angular/router';
import { ApiService } from '../services/api.service';
import { Customer, OrderLine, Product } from '../services/models';

@Component({
  selector: 'app-new-order',
  standalone: true,
  imports: [FormsModule, DecimalPipe],
  template: `
  <h2>Nouvelle commande</h2>
  @if (message) { <div class="msg err">{{ message }}</div> }
  <div class="card">
    <div class="form-row">
      <label>Client</label>
      @if (customers.length) {
        <select [(ngModel)]="customerId">
          @for (c of customers; track c.id) { <option [value]="c.id">{{ c.name }}</option> }
        </select>
      } @else {
        <input placeholder="Identifiant client" [(ngModel)]="customerId">
      }
      <label>Livraison</label>
      <input type="date" [(ngModel)]="deliveryDate">
      <input placeholder="Adresse de livraison" [(ngModel)]="deliveryAddress" style="flex:1">
    </div>
  </div>
  <div class="card">
    <h3>Lignes de commande</h3>
    <div class="form-row">
      <select [(ngModel)]="selectedProductId">
        @for (p of availableProducts; track p.id) { <option [value]="p.id">{{ p.name }} — {{ p.price }} DH (stock {{ p.quantity }})</option> }
      </select>
      <input type="number" min="1" [(ngModel)]="quantity" style="width:80px" placeholder="Qté">
      <input type="number" min="0" max="100" [(ngModel)]="discount" style="width:90px" placeholder="Remise %">
      <button class="secondary" (click)="addLine()">Ajouter</button>
    </div>
    <table>
      <tr><th>Produit</th><th>Qté</th><th>Prix unitaire</th><th>Remise</th><th>Montant</th><th></th></tr>
      @for (l of lines; track $index) {
        <tr><td>{{ productName(l.productId) }}</td><td>{{ l.quantity }}</td><td>{{ l.unitPrice | number:'1.2-2' }}</td>
          <td>{{ l.discount }} %</td><td>{{ amount(l) | number:'1.2-2' }}</td>
          <td><button class="danger" (click)="lines.splice($index, 1)">×</button></td></tr>
      }
      <tr><th colspan="4">Total</th><th>{{ total() | number:'1.2-2' }} DH</th><th></th></tr>
    </table>
    <p><button [disabled]="!lines.length || !customerId" (click)="submit()">Valider la commande</button></p>
  </div>`
})
export class NewOrderComponent implements OnInit {
  private api = inject(ApiService);
  private router = inject(Router);
  customers: Customer[] = [];
  products: Product[] = [];
  lines: OrderLine[] = [];
  customerId = '';
  deliveryDate = new Date(Date.now() + 3 * 86400000).toISOString().substring(0, 10);
  deliveryAddress = '';
  selectedProductId = '';
  quantity = 1;
  discount = 0;
  message = '';

  get availableProducts() { return this.products.filter(p => p.state === 'DISPONIBLE'); }

  ngOnInit() {
    this.api.getProducts().subscribe(p => this.products = p);
    this.api.getCustomers().subscribe(c => this.customers = c);
  }
  productName(id: string) { return this.products.find(p => p.id === id)?.name ?? id; }
  amount(l: OrderLine) { return l.quantity * l.unitPrice * (1 - l.discount / 100); }
  total() { return this.lines.reduce((s, l) => s + this.amount(l), 0); }

  addLine() {
    const p = this.products.find(x => x.id === this.selectedProductId);
    if (!p || this.quantity < 1) return;
    this.lines.push({ productId: p.id!, quantity: this.quantity, unitPrice: p.price, discount: this.discount || 0 });
    this.quantity = 1; this.discount = 0;
  }

  submit() {
    this.api.createOrder({ customerId: this.customerId, deliveryDate: this.deliveryDate,
      deliveryAddress: this.deliveryAddress, lines: this.lines }).subscribe({
      next: () => this.router.navigate(['/orders']),
      error: e => this.message = e.error || 'Erreur lors de la création de la commande'
    });
  }
}
