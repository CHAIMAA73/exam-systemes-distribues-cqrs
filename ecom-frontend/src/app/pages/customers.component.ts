import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../services/api.service';
import { Customer } from '../services/models';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [FormsModule],
  template: `
  <h2>Clients</h2>
  @if (message) { <div class="msg" [class.ok]="!error" [class.err]="error">{{ message }}</div> }
  <div class="card">
    <h3>{{ editingId ? 'Modifier le client' : 'Nouveau client' }}</h3>
    <div class="form-row">
      <input placeholder="Nom" [(ngModel)]="form.name">
      <input placeholder="Adresse" [(ngModel)]="form.address">
      <input placeholder="Email" [(ngModel)]="form.email">
      <input placeholder="Téléphone" [(ngModel)]="form.phone">
      <button (click)="save()">{{ editingId ? 'Mettre à jour' : 'Créer' }}</button>
      @if (editingId) { <button class="secondary" (click)="reset()">Annuler</button> }
    </div>
  </div>
  <div class="card">
    <table>
      <tr><th>Nom</th><th>Adresse</th><th>Email</th><th>Téléphone</th><th></th></tr>
      @for (c of customers; track c.id) {
        <tr><td>{{ c.name }}</td><td>{{ c.address }}</td><td>{{ c.email }}</td><td>{{ c.phone }}</td>
          <td><button class="secondary" (click)="edit(c)">Modifier</button></td></tr>
      }
    </table>
  </div>`
})
export class CustomersComponent implements OnInit {
  private api = inject(ApiService);
  customers: Customer[] = [];
  form: Customer = this.empty();
  editingId?: string;
  message = ''; error = false;

  ngOnInit() { this.load(); }
  load() { this.api.getCustomers().subscribe(c => this.customers = c); }
  empty(): Customer { return { name: '', address: '', email: '', phone: '' }; }
  edit(c: Customer) { this.editingId = c.id; this.form = { ...c }; }
  reset() { this.editingId = undefined; this.form = this.empty(); }

  save() {
    const req = this.editingId ? this.api.updateCustomer(this.editingId, this.form) : this.api.createCustomer(this.form);
    req.subscribe({
      next: () => { this.notify('Commande envoyée au Command side ✔', false); this.reset(); setTimeout(() => this.load(), 500); },
      error: e => this.notify(e.error || 'Erreur', true)
    });
  }
  private notify(m: string, err: boolean) { this.message = m; this.error = err; }
}
