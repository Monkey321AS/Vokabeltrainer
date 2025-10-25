# API Testing Setup Guide

## Voraussetzungen

- Docker Desktop installiert und gestartet
- IntelliJ IDEA oder ein anderer HTTP-Client zum Ausführen von REST API-Aufrufen
- Java 21 JDK installiert

## Übersicht

Diese Anleitung bietet Schritt-für-Schritt-Anleitungen zum Einrichten der lokalen Entwicklungsumgebung und zum Ausführen
von API-Tests für die Vocab Trainer-Anwendung. Die Anwendung verwendet Keycloak für Authentifizierung und Autorisierung,
PostgreSQL als Datenbank und MailDev zum Testen von E-Mails.

## Schritt 1: Docker-Container starten

Navigieren Sie zum Projektstammverzeichnis und starten Sie die erforderlichen Services mit Docker Compose:

```bash
cd E:\Projekte\Bachelorarbeit\Vokabeltrainer
docker-compose up -d
```

Dieser Befehl startet folgende Services:

- **PostgreSQL** Datenbankserver auf Port 5432
- **Keycloak** Identity- und Access-Management auf Port 9090
- **MailDev** SMTP-Server und Web-Interface auf Ports 1025 und 1080

**Hinweis:** Warten Sie ca. 30-60 Sekunden, bis Keycloak vollständig initialisiert ist, bevor Sie fortfahren.

## Schritt 2: Keycloak-Konfiguration

### 2.1 Zugriff auf die Keycloak Admin Console

1. Öffnen Sie einen Webbrowser und navigieren Sie zu: http://localhost:9090
2. Authentifizieren Sie sich mit den Standard-Administratoranmeldedaten:
    - Benutzername: `admin`
    - Passwort: `admin`

### 2.2 Realm erstellen

Ein Realm in Keycloak verwaltet eine Sammlung von Benutzern, Anmeldedaten, Rollen und Gruppen.

1. Klicken Sie auf das Dropdown-Menü **"master"** in der oberen linken Ecke
2. Wählen Sie **"Create Realm"**
3. Geben Sie folgende Konfiguration ein:
    - **Realm name**: `vocabtrainer`
4. Klicken Sie auf **"Create"** zum Bestätigen

### 2.3 OpenID Connect Client konfigurieren

Die Anwendung benötigt eine Client-Konfiguration für die Authentifizierung.

1. Navigieren Sie zu **"Clients"** im linken Seitenmenü
2. Klicken Sie auf **"Create client"**
3. Konfigurieren Sie die **General Settings**:
    - **Client ID**: `vocab-trainer-client`
    - **Client type**: `OpenID Connect`
4. Klicken Sie auf **"Next"**

5. Konfigurieren Sie die **Capability Config**:
    - **Client authentication**: ON (aktiviert vertraulichen Zugriffstyp)
    - **Authorization**: OFF
    - **Standard flow**: ON (aktiviert Authorization Code Flow)
    - **Direct access grants**: ON (erforderlich für Resource Owner Password Credentials Grant)
    - **Implicit flow**: OFF
    - **Service accounts roles**: ON
6. Klicken Sie auf **"Next"**

7. Konfigurieren Sie die **Login Settings**:
    - **Valid redirect URIs**: `http://localhost:4200/*`
    - **Valid post logout redirect URIs**: `http://localhost:4200/*`
    - **Web origins**: `http://localhost:4200`
8. Klicken Sie auf **"Save"**

**Hinweis:** Das Client Secret finden Sie unter dem Tab **"Credentials"** und wird für die Frontend-Integration
benötigt.

### 2.4 Test-Benutzer erstellen

Erstellen Sie ein Benutzerkonto zum Testen der API-Endpunkte.

1. Navigieren Sie zu **"Users"** im linken Seitenmenü
2. Klicken Sie auf **"Add user"**
3. Konfigurieren Sie das Benutzerkonto:
    - **Username**: `testuser`
    - **Email**: `test@example.com`
    - **First name**: `Test`
    - **Last name**: `User`
    - **Email verified**: ON
4. Klicken Sie auf **"Create"**

5. Navigieren Sie zum Tab **"Credentials"**
6. Klicken Sie auf **"Set password"**
7. Konfigurieren Sie das Passwort:
    - **Password**: `testpassword`
    - **Password confirmation**: `testpassword`
    - **Temporary**: OFF (wichtig - verhindert erzwungenen Passwortwechsel beim ersten Login)
8. Klicken Sie auf **"Save"** und bestätigen Sie die Aktion

### 2.5 Optional: Realm Roles erstellen und zuweisen

Obwohl für grundlegende API-Tests nicht erforderlich, können Realm Roles für feinkörnige Autorisierung verwendet werden.

1. Navigieren Sie zu **"Realm roles"** im linken Seitenmenü
2. Klicken Sie auf **"Create role"**
3. Geben Sie **Role name**: `USER` ein
4. Klicken Sie auf **"Save"**

Um die Rolle dem Test-Benutzer zuzuweisen:

1. Navigieren Sie zu **Users** → Wählen Sie `testuser`
2. Klicken Sie auf den Tab **"Role mapping"**
3. Klicken Sie auf **"Assign role"**
4. Wählen Sie die Rolle `USER`
5. Klicken Sie auf **"Assign"**

## Schritt 3: Spring Boot-Anwendung starten

### Option A: Mit IntelliJ IDEA (Empfohlen)

1. Öffnen Sie das Projekt in IntelliJ IDEA
2. Navigieren Sie zu `src/main/java/com/aschmid/vocabtrainer/VocabTrainerApiApplication.java`
3. Klicken Sie mit der rechten Maustaste auf die Datei und wählen Sie **"Modify Run Configuration..."**
4. Fügen Sie folgende VM-Option hinzu, um das Entwicklungsprofil zu aktivieren:
   ```
   -Dspring.profiles.active=dev
   ```
5. Klicken Sie auf **"OK"** und starten Sie die Anwendung mit dem grünen Play-Button

### Option B: Mit Maven Command Line

Öffnen Sie ein Terminal und führen Sie aus:

```bash
cd E:\Projekte\Bachelorarbeit\Vokabeltrainer\vocab-trainer
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

Die Anwendung startet standardmäßig auf **Port 8088**.

**Überprüfung:** Greifen Sie auf http://localhost:8088/swagger-ui/index.html zu, um zu bestätigen, dass die Anwendung
läuft.

## Schritt 4: API-Tests ausführen

### Mit IntelliJ IDEA HTTP Client

1. Öffnen Sie die Datei `vocab-trainer/api-tests.http` in IntelliJ IDEA
2. Führen Sie die HTTP-Requests aus, indem Sie auf den grünen Play-Button (▶) neben jedem Request klicken

### Empfohlene Testreihenfolge

Führen Sie die Tests in folgender Reihenfolge aus, um korrekte Datenabhängigkeiten sicherzustellen:

1. **Test #1: Keycloak Access Token abrufen**
    - Dieser Request authentifiziert den Test-Benutzer und speichert das JWT Access Token
    - Das Token wird automatisch in der Variable `auth_token` für nachfolgende Requests gespeichert

2. **Test #5: Deck erstellen**
    - Erstellt ein neues Vokabel-Deck, das Wörter enthalten wird
    - Notieren Sie die zurückgegebene Deck-ID für nachfolgende Requests

3. **Test #6: Benutzer-Decks abrufen**
    - Listet alle Decks auf, die dem authentifizierten Benutzer gehören
    - Überprüfen Sie die Deck-ID aus dem vorherigen Schritt

4. **Test #2: Wort erstellen**
    - Erstellt einen neuen Worteintrag innerhalb des angegebenen Decks
    - Aktualisieren Sie das Feld `deckId` mit der tatsächlichen Deck-ID aus Test #5

5. **Test #3: Wort nach ID abrufen**
    - Ruft ein bestimmtes Wort anhand seiner eindeutigen Kennung ab

6. **Test #4: Alle Wörter eines Decks abrufen**
    - Gibt eine paginierte Liste aller Wörter im angegebenen Deck zurück

7. **Tests #7-9: Deck-Freigabe und Berechtigungen** (Optional)
    - Testen Sie kollaborative Funktionen und Berechtigungsverwaltung

## Schritt 5: Service-Health überprüfen

### PostgreSQL-Datenbank

Verbinden Sie sich mit der Datenbank über Docker exec:

```bash
docker exec -it postgres-sql-vocabtrainer psql -U username -d vocabtrainer
```

In der PostgreSQL-Shell:

- `\dt` - Alle Tabellen auflisten
- `\q` - Beenden

### Keycloak

- Admin Console: http://localhost:9090
- Realm-Endpunkt: http://localhost:9090/realms/vocabtrainer

### MailDev (E-Mail-Tests)

- Web-Interface: http://localhost:1080
- SMTP-Server: localhost:1025

### Spring Boot-Anwendung

- Swagger UI: http://localhost:8088/swagger-ui/index.html
- Actuator Health Endpoint: http://localhost:8088/actuator/health
- H2 Console (nur Test-Profil): http://localhost:8088/h2-console

## Fehlerbehebung

### Problem: Token-Request gibt 401 Unauthorized zurück

**Mögliche Ursachen:**

- Der Benutzer `testuser` existiert nicht im Keycloak Realm
- Das Passwort ist falsch oder als temporär markiert
- Der Client `vocab-trainer-client` hat "Direct access grants" nicht aktiviert

**Lösung:**

1. Überprüfen Sie, dass der Benutzer in Keycloak existiert und die Anmeldedaten korrekt sind
2. Stellen Sie sicher, dass das Flag "Temporary" auf OFF gesetzt ist
3. Bestätigen Sie, dass die Client-Konfiguration "Direct access grants enabled: ON" enthält

### Problem: Spring Boot-Anwendung startet nicht

**Mögliche Ursachen:**

- PostgreSQL-Container läuft nicht
- Datenbankverbindungsparameter sind falsch
- Port 8088 ist bereits belegt

**Lösung:**

1. Überprüfen Sie, ob PostgreSQL läuft: `docker ps | findstr postgres`
2. Prüfen Sie PostgreSQL-Logs: `docker logs postgres-sql-vocabtrainer`
3. Überprüfen Sie die Datei `application-dev.yml`
4. Stellen Sie sicher, dass keine andere Anwendung Port 8088 verwendet

### Problem: Deck-Erstellung schlägt mit Validierungsfehler fehl

**Ursache:**
Das Feld `language` erfordert einen gültigen ISO 639-3 Sprachcode (dreistelliger Code).

**Lösung:**
Verwenden Sie dreistellige Sprachcodes wie:

- `deu` statt `de` (Deutsch)
- `eng` statt `en` (Englisch)
- `fra` statt `fr` (Französisch)

### Problem: Keycloak Admin Console nicht erreichbar

**Mögliche Ursachen:**

- Keycloak-Container startet noch
- Container ist abgestürzt oder konnte nicht starten

**Lösung:**

1. Container-Status prüfen: `docker ps`
2. Keycloak-Logs überprüfen: `docker logs keycloak-vocabtrainer`
3. Container bei Bedarf neu starten: `docker-compose restart keycloak`

## Services herunterfahren

### Alle Container stoppen

Um alle Services zu stoppen und Daten zu erhalten:

```bash
cd E:\Projekte\Bachelorarbeit\Vokabeltrainer
docker-compose down
```

### Stoppen und alle Daten entfernen

Um Services zu stoppen und alle Volumes zu entfernen (kompletter Reset):

```bash
docker-compose down -v
```

**Warnung:** Das Flag `-v` löscht alle Daten einschließlich der PostgreSQL-Datenbank und der Keycloak-Konfiguration.

## Zusätzliche Ressourcen

- **Keycloak-Dokumentation**: https://www.keycloak.org/documentation
- **Spring Security OAuth2**: https://docs.spring.io/spring-security/reference/servlet/oauth2/index.html
- **OpenAPI-Spezifikation**: http://localhost:8088/v3/api-docs (wenn Anwendung läuft)

## Hinweise

- Das Entwicklungsprofil verwendet PostgreSQL als Datenbank
- Das Test-Profil verwendet H2 In-Memory-Datenbank
- JWT-Tokens haben eine Standard-Ablaufzeit (typischerweise 5-30 Minuten)
- Wenn ein Token abläuft, führen Sie Test #1 erneut aus, um ein neues Access Token zu erhalten
