# TP Event Sourcing & CQRS — Spring Boot 4.1.3, Axon Framework 4.13.2 & Axon Server

Implémentation complète du TP de gestion de comptes bancaires basée sur les patterns **CQRS (Command Query Responsibility Segregation)**, **Event Sourcing**, **Server-Sent Events (SSE)** et **Axon Server**.

## Stack technique

- **Java 21** & **Spring Boot 4.1.3** (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`)
- **Axon Framework 4.13.2** (`axon-spring-boot-starter`) avec sérialisation JSON **Jackson 3** (`axon.serializer.*=jackson3`)
- **Project Reactor Core** (`Flux<AccountOperation>`) + `QueryUpdateEmitter` pour le suivi temps réel (SSE)
- **SpringDoc OpenAPI 3.2.0** (Swagger UI)
- **PostgreSQL 16**, **PgAdmin 4**, **Axon Server** (Docker Compose) & **H2** (profil rapide / tests)

## Architecture du projet

```text
src/main/java/net/youssfi/accountservice/
├── AccountCqrsAxonApplication.java
├── enums/
│   ├── AccountStatus.java               # CREATED, ACTIVATED, SUSPENDED, BLOCKED
│   └── OperationType.java               # CREDIT, DEBIT
├── events/
│   ├── AccountCreatedEvent.java
│   ├── AccountActivatedEvent.java
│   ├── AccountCreditedEvent.java
│   ├── AccountDebitedEvent.java
│   └── AccountStatusUpdatedEvent.java
├── commands/                            # Côté Commande (Write Side)
│   ├── aggregates/AccountAggregate.java
│   ├── commands/
│   │   ├── AddAccountCommand.java
│   │   ├── CreditAccountCommand.java
│   │   ├── DebitAccountCommand.java
│   │   └── UpdateAccountStatusCommand.java
│   ├── controllers/AccountCommandController.java
│   └── dto/
│       ├── AddNewAccountRequestDTO.java
│       ├── CreditAccountRequestDTO.java
│       ├── DebitAccountRequestDTO.java
│       └── UpdateAccountStatusRequestDTO.java
└── query/                               # Côté Lecture (Read Side + SSE)
    ├── controllers/AccountQueryController.java
    ├── dto/AccountStatementResponseDTO.java
    ├── entities/
    │   ├── Account.java
    │   └── AccountOperation.java
    ├── handlers/
    │   ├── AccountEventHandler.java     # Projections + QueryUpdateEmitter (SSE)
    │   └── AccountQueryHandler.java
    ├── queries/
    │   ├── GetAllAccountsQuery.java
    │   ├── GetAccountStatementQuery.java
    │   └── WatchEventQuery.java
    └── repository/
        ├── AccountRepository.java
        └── AccountOperationRepository.java
```

## Démarrage selon les étapes du TP

### 1. Mode complet avec Axon Server + PostgreSQL + PgAdmin (Étape 7 — profil par défaut)

```bash
docker compose up -d
mvn spring-boot:run
```

- **Swagger UI** : http://localhost:8081/swagger-ui.html
- **Moniteur Temps Réel (SSE)** : http://localhost:8081/
- **Axon Server Dashboard** : http://localhost:8024 (gRPC sur le port `8124`)
- **PgAdmin 4** : http://localhost:8088 (`admin@enset.ma` / `admin`)

### 2. Mode PostgreSQL sans Axon Server (Étapes 4 à 6 — profil `local`)

```bash
docker compose up -d postgres pgadmin4
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### 3. Mode H2 en mémoire sans Docker (Étapes 1 à 3 — profil `h2`)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

- **Console H2** : http://localhost:8081/h2-console (`jdbc:h2:mem:accounts-db`, user `sa`, mot de passe vide)

## Endpoints REST principaux

### Command Side (`/commands/accounts`)

| Méthode | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/commands/accounts/add` | Créer et activer un compte (`{ "initialBalance": 1000, "currency": "MAD" }`) |
| `POST` | `/commands/accounts/credit` | Créditer un compte (`{ "accountId": "...", "amount": 500, "currency": "MAD" }`) |
| `POST` | `/commands/accounts/debit` | Débiter un compte (`{ "accountId": "...", "amount": 200, "currency": "MAD" }`) |
| `PUT` | `/commands/accounts/updateStatus` | Modifier le statut (`{ "accountId": "...", "status": "SUSPENDED" }`) |
| `GET` | `/commands/accounts/events/{accountId}` | Consulter les événements bruts de l'Event Store |

### Query Side (`/query/accounts`)

| Méthode | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/query/accounts/all` | Lister tous les comptes projetés |
| `GET` | `/query/accounts/accountStatement/{accountId}` | Consulter le relevé (compte + historique des opérations) |
| `GET` | `/query/accounts/watch/{accountId}` | Flux temps réel **SSE** (`text/event-stream`) des opérations du compte |

## Exécution des tests

```bash
mvn test
```

Inclut les tests unitaires de l'agrégat (`AccountAggregateTest` avec `AggregateTestFixture`) et le test d'intégration complet CQRS + Event Sourcing + SSE (`AccountCqrsIntegrationTest`).
