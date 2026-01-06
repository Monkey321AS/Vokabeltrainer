# Vokabeltrainer – Schnellstart

## Voraussetzungen

- Java 21 (für Spring Boot)
- Maven Wrapper (liegt bei, kein globales Maven nötig)
- Node.js 20+ und npm; Angular CLI empfohlen (`npm install -g @angular/cli`)
- Docker & Docker Compose

## TL;DR – In 5 Schritten starten

1. **Infra hochfahren**
   ```bash
   docker-compose up -d
   ```
2. **Keycloak einrichten (Realm & Clients)** – Admin-UI auf `http://localhost:9090` mit `admin/admin` öffnen und wie
   unten beschrieben Realm/Clients/User anlegen.
3. **Backend starten** (Port 8088)
   ```bash
   cd vocab-trainer
   ./mvnw spring-boot:run
   ```
   (Windows: `mvnw.cmd spring-boot:run`)
4. **Frontend starten** (Port 4200)
   ```bash
   cd vocab-trainer-ui
   npm install
   ng serve
   ```
5. **Im Browser testen** – `http://localhost:4200`, Login mit dem angelegten User (z.B. `testuser`/`test123`).

## Infrastruktur (Docker)

- PostgreSQL auf Port `5432`, DB-Name/User/Passwort: `vocabtrainer` / `username` / `password` (siehe
  `docker-compose.yml`).
- Keycloak auf Port `9090`, Admin-Creds: `admin` / `admin`, Theme-Mount: `./keycloak-theme/vocabtrainer`.
- Stopp/Entfernen bei Bedarf:
  ```bash
  docker-compose stop
  docker-compose down
  ```

## Keycloak kurz einrichten

1. Admin-Console: `http://localhost:9090` → Login `admin/admin`.
2. Realm anlegen: `vocabtrainer`.
3. Frontend-Client anlegen:
    - Client Type: OpenID Connect, Client ID: `vocabtrainer`, Client authentication: OFF.
    - Root/Home URL: `http://localhost:4200`
    - Redirect/Post-logout URIs: `http://localhost:4200/*`
    - Web Origins: `http://localhost:4200`
4. Backend-Service-Client anlegen:
    - Client ID: `vocab-trainer-backend`, Client authentication: ON, Service accounts roles: ON, Standard/Direct flows:
      OFF.
    - In „Credentials“ das Client Secret kopieren.
    - Unter „Service account roles“ → „Filter by clients“ → `realm-management` → Rolle `view-users` (oder
      `manage-users`) zuweisen.
5. Test-User anlegen:
    - Username: `testuser`, Email verified: ON, Passwort z.B. `test123`, Temporary: OFF.
6. Optional: Realm Role `USER` anlegen und dem User zuweisen.
7. Login-Theme aktivieren (optional, empfohlen): Realm settings → Themes → Login theme `vocabtrainer`.

> Details und Screenshots: `vocab-trainer/KEYCLOAK-SETUP.md` (Backend-Client) und
`vocab-trainer-ui/FRONTEND-CLIENT-SETUP.md` (Frontend-Client).

## Backend (Spring Boot API)

- Pfad: `vocab-trainer`
- Port: `8088`, API-Basis: `/api/v1`
- Konfiguration: `src/main/resources/application-dev.yml`
    - DB: `jdbc:postgresql://localhost:5432/vocabtrainer`, User/Passwort `username/password`
    - Keycloak: `issuer-uri http://localhost:9090/realms/vocabtrainer`
    - **Wichtig**: `keycloak.client-secret` kommt aus der Umgebungsvariable `KEYCLOAK_CLIENT_SECRET` (nicht committen).
        - Beispiel Start (PowerShell):
          ```powershell
          $env:KEYCLOAK_CLIENT_SECRET="<dein-secret>"
          mvnw.cmd spring-boot:run
          ```
- Start:
  ```bash
  cd vocab-trainer
  ./mvnw spring-boot:run
  # oder
  mvnw.cmd spring-boot:run
  ```

## Frontend (Angular)

- Pfad: `vocab-trainer-ui`
- Port: `4200`
- Keycloak-Client-ID laut Code: `vocabtrainer` (siehe `src/app/services/keycloak/keycloak-service.ts`).
- Start:
  ```bash
  cd vocab-trainer-ui
  npm install
  ng serve
  ```
- Aufruf im Browser: `http://localhost:4200` (weiterleitung zum Keycloak-Login wird erwartet).

## Kurzer Funktionstest

1. Mit `testuser`/`test123` im Frontend anmelden.
2. API-Token testweise holen (optional, z.B. mit `api-tests.http`).
3. Bei Bedarf Swagger/OpenAPI prüfen: `http://localhost:8088/swagger-ui.html` (falls aktiviert durch springdoc).

## Troubleshooting

- **Login-Loop oder 401**: Prüfe Keycloak-Client-URLs/Redirects und `issuer-uri` in `application-dev.yml`.
- **Client not found**: Stelle sicher, Realm `vocabtrainer` und Client IDs exakt wie oben.
- **Invalid redirect URI**: `http://localhost:4200/*` in Redirect/Post-logout URIs eintragen.
- **DB-Verbindung**: Läuft der Postgres-Container? Stimmen User/Passwort zu `application-dev.yml`?

