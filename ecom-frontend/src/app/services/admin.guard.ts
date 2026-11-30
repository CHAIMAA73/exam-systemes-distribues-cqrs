import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';

export const adminGuard: CanActivateFn = () =>
  inject(AuthService).isAdmin ? true : inject(Router).createUrlTree(['/products']);
