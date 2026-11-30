import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';
import { KEYCLOAK_CONFIG } from './config';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private keycloak = new Keycloak(KEYCLOAK_CONFIG);

  async init(): Promise<boolean> {
    return this.keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false });
  }

  /** Renvoie un jeton d'accès valide (rafraîchi s'il expire dans moins de 30 s). */
  async getToken(): Promise<string | undefined> {
    try {
      await this.keycloak.updateToken(30);
    } catch {
      await this.keycloak.login();
    }
    return this.keycloak.token;
  }

  get username(): string {
    return (this.keycloak.tokenParsed as any)?.preferred_username ?? '';
  }

  hasRole(role: string): boolean {
    return this.keycloak.hasRealmRole(role);
  }

  get isAdmin(): boolean {
    return this.hasRole('ADMIN');
  }

  logout(): void {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
