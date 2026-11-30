import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DecimalPipe } from '@angular/common';
import { ApiService } from '../services/api.service';
import { AuthService } from '../services/auth.service';
import { Category, Product, ProductState } from '../services/models';

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [FormsModule, DecimalPipe],
  template: `
  <h2>Catalogue des produits</h2>
  @if (message) { <div class="msg" [class.ok]="!error" [class.err]="error">{{ message }}</div> }
  @if (auth.isAdmin) {
    <div class="card">
      <h3>Nouvelle catégorie</h3>
      <div class="form-row">
        <input placeholder="Nom" [(ngModel)]="category.name">
        <input placeholder="Description" [(ngModel)]="category.description">
        <button (click)="createCategory()">Créer</button>
      </div>
      <h3>Nouveau produit</h3>
      <div class="form-row">
        <input placeholder="Nom" [(ngModel)]="product.name">
        <input type="number" placeholder="Prix" [(ngModel)]="product.price">
        <input type="number" placeholder="Quantité" [(ngModel)]="product.quantity">
        <select [(ngModel)]="product.state">@for (s of states; track s) { <option [value]="s">{{ s }}</option> }</select>
        <select [(ngModel)]="product.categoryId">
          <option [ngValue]="undefined">-- Catégorie --</option>
          @for (c of categories; track c.id) { <option [value]="c.id">{{ c.name }}</option> }
        </select>
        <button (click)="createProduct()">Créer</button>
      </div>
    </div>
  }
  <div class="card">
    <table>
      <tr><th>Produit</th><th>Catégorie</th><th>Prix (DH)</th><th>Stock</th><th>État</th>@if (auth.isAdmin) {<th>Changer l'état</th>}</tr>
      @for (p of products; track p.id) {
        <tr>
          <td>{{ p.name }}</td><td>{{ p.category?.name }}</td><td>{{ p.price | number:'1.2-2' }}</td>
          <td>{{ p.quantity }}</td><td><span class="status {{ p.state }}">{{ p.state }}</span></td>
          @if (auth.isAdmin) {
            <td><select #s (change)="changeState(p, s.value)">
              @for (st of states; track st) { <option [value]="st" [selected]="st === p.state">{{ st }}</option> }
            </select></td>
          }
        </tr>
      }
    </table>
  </div>`
})
export class ProductsComponent implements OnInit {
  private api = inject(ApiService);
  auth = inject(AuthService);
  states: ProductState[] = ['DISPONIBLE', 'RUPTURE', 'PRODUCTION', 'ABANDON'];
  products: Product[] = [];
  categories: Category[] = [];
  category: Category = { name: '', description: '' };
  product: Product = { name: '', price: 0, quantity: 0, state: 'DISPONIBLE' };
  message = ''; error = false;

  ngOnInit() { this.load(); }
  load() {
    this.api.getProducts().subscribe(p => this.products = p);
    this.api.getCategories().subscribe(c => this.categories = c);
  }
  createCategory() { this.handle(this.api.createCategory(this.category), () => this.category = { name: '', description: '' }); }
  createProduct() { this.handle(this.api.createProduct(this.product), () => this.product = { name: '', price: 0, quantity: 0, state: 'DISPONIBLE' }); }
  changeState(p: Product, s: string) { this.handle(this.api.changeProductState(p.id!, s as ProductState), () => {}); }

  private handle(obs: any, after: () => void) {
    obs.subscribe({
      next: () => { this.message = 'Opération enregistrée ✔'; this.error = false; after(); setTimeout(() => this.load(), 500); },
      error: (e: any) => { this.message = e.error || 'Erreur'; this.error = true; }
    });
  }
}
