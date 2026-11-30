import { Routes } from '@angular/router';
import { CustomersComponent } from './pages/customers.component';
import { ProductsComponent } from './pages/products.component';
import { OrdersComponent } from './pages/orders.component';
import { NewOrderComponent } from './pages/new-order.component';
import { AnalyticsComponent } from './pages/analytics.component';
import { adminGuard } from './services/admin.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'products', pathMatch: 'full' },
  { path: 'products', component: ProductsComponent },
  { path: 'orders', component: OrdersComponent },
  { path: 'new-order', component: NewOrderComponent },
  { path: 'analytics', component: AnalyticsComponent },
  { path: 'customers', component: CustomersComponent, canActivate: [adminGuard] },
  { path: '**', redirectTo: 'products' }
];
