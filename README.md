# Examen Systèmes Distribués — Event Sourcing & CQRS

**Étudiante :** Chaimaa Zandar — Cycle ingénieur GLSID, ENSET Mohammedia  
**Encadrant :** Pr. Mohamed YOUSSFI

Système distribué de gestion de commandes de produits appartenant à des clients, basé sur une
architecture micro-services **pilotée par les événements** respectant les patterns
**Event Sourcing** et **CQRS** (Axon Framework + Axon Server), avec Spring Cloud, MySQL,
Kafka / Kafka Streams, Angular et Keycloak.

📄 Le rapport (PDF) est déposé séparément sur Google Classroom.

## Architecture

![Architecture](docs/diagrams/architecture.png)

| Module | Port | Rôle |
|---|---|---|
| `common-api` | – | Commandes, événements, requêtes et DTO partagés |
| `discovery-service` | 8761 | Annuaire Eureka |
| `config-service` | 8888 | Configuration centralisée (`config-repo/`) |
| `gateway-service` | 8080 | Spring Cloud Gateway (routage `lb://`, CORS) |
| `customer-service` | 8081 | Clients — Command (agrégat) / Query (MySQL `customer_db`) |
| `inventory-service` | 8082 | Catégories & produits — Command / Query (`inventory_db`) |
| `order-service` | 8083 | Commandes — Command (agrégat + saga) / Query (`order_db`) + publication Kafka |
| `analytics-service` | 8084 | Kafka Streams : nombre & total des commandes par fenêtre de 5 s |
| `ecom-frontend` | 4200 | Application Angular 18 (Keycloak OIDC + PKCE) |
| Axon Server | 8024 / 8124 | Event Store + bus de commandes / requêtes / événements |
| Kafka | 9092 | Topics `orders-events`, `orders-stats` |
| Keycloak | 8180 | Realm `ecom-realm` (rôles `USER`, `ADMIN`) |

## Diagramme de classes

![Classes](docs/diagrams/classes.png)

## Démarrage

### Avec Docker
```bash
mvn clean package -DskipTests
docker compose up -d --build
```
Puis ouvrir http://localhost:4200 — comptes : `user1 / 1234` (USER), `admin / 1234` (USER + ADMIN).

### En local (IntelliJ)
1. Lancer l'infrastructure : `docker compose up -d mysql axonserver kafka keycloak`
2. Démarrer dans l'ordre : `DiscoveryService` → `ConfigService` → `GatewayService` → `Customer/Inventory/Order/AnalyticsService`
3. Frontend : `cd ecom-frontend && npm install && npm start`

## API (via la Gateway `http://localhost:8080`)

| Service | Command (écriture) | Query (lecture) |
|---|---|---|
| Customer | `POST /customer-service/commands/customers/create`, `PUT …/update/{id}` | `GET /customer-service/query/customers[/{id}]` |
| Inventory | `POST /inventory-service/commands/categories/create`, `POST …/products/create`, `PUT …/products/{id}/state/{state}` | `GET /inventory-service/query/categories`, `GET …/products[/{id}]` |
| Order | `POST /order-service/commands/orders/create`, `PUT …/orders/{id}/status/{status}` | `GET /order-service/query/orders[/{id}]` |
| Analytics | – | `GET /analytics-service/analytics/stats?seconds=60`, `GET …/current` |

Chaque service expose aussi `GET /commands/…/eventStore/{id}` pour consulter l'historique des événements d'un agrégat.
Des exemples de requêtes sont fournis dans [`docs/requests.http`](docs/requests.http).
