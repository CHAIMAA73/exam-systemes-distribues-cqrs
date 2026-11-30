/** Toutes les requêtes passent par la Gateway Spring Cloud. */
export const GATEWAY_URL = 'http://localhost:8080';

export const KEYCLOAK_CONFIG = {
  url: 'http://localhost:8180',
  realm: 'ecom-realm',
  clientId: 'ecom-frontend'
};
