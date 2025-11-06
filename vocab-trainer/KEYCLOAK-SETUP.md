# Keycloak Setup für Vocab Trainer Tests

## 1. Keycloak starten

```bash
docker run -p 9090:8080 -e KEYCLOAK_ADMIN=admin -e KEYCLOAK_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:latest start-dev
```

## 2. Keycloak Admin Console öffnen

- URL: http://localhost:9090
- Username: `admin`
- Password: `admin`

## 3. Realm erstellen

1. Klicke "Manage realms"
2. Klicke auf "Create new realm"
3. Name: `vocabtrainer`
4. Klick "Create"

## 4. Frontend Client erstellen

1. Gehe zu "Clients" im linken Menü
2. Klicke "Create client"

### Schritt 1: General Settings

3. Konfiguration:
    - **Client type**: `OpenID Connect`
    - **Client ID**: `vocab-trainer-client`
    - Klicke "Next"

### Schritt 2: Capability config

4. **Authentication flow** - Setze folgende Häkchen:
    - ✅ **Standard flow** (für Browser-Login mit Authorization Code Flow)
    - ✅ **Direct access grants** (für Username/Password Grant - wichtig für Tests!)
    - ❌ **Implicit flow** (NICHT aktivieren - veraltet und unsicher)
    - ❌ **Service accounts roles** (NICHT benötigt - nur für Machine-to-Machine Authentifizierung)
    - ❌ **OAuth 2.0 Device Authorization Grant** (NICHT benötigt)
    - ❌ **OIDC CIBA Grant** (NICHT benötigt)
    - ❌ **Standard Token Exchange** (NICHT benötigt)

5. **Client authentication**:
    - **Empfehlung für Development/Testing**: ❌ **OFF** (Public Client - kein Secret benötigt)
    - **Alternative für mehr Sicherheit**: ✅ **ON** (Confidential Client - benötigt Client Secret)

   **Wenn du OFF wählst:**
    - Kein Client Secret erforderlich
    - Einfacher für Testing
    - Token-Abruf funktioniert ohne Secret
    - **Setze "Authorization" auf OFF**

   **Wenn du ON wählst (wie in deinem Screenshot):**
    - Client Secret wird generiert
    - Mehr Sicherheit
    - Token-Abruf benötigt das Secret
    - **Setze "Authorization" auf OFF** (außer du brauchst Fine-grained Authorization)

6. **Authorization**:
    - ❌ **OFF** lassen (du brauchst keine Fine-grained Authorization Policies)

7. Klicke "Next"

### Schritt 3: Login settings

6. **Login settings**:
    - **Root URL**: `http://localhost:4200`
    - **Home URL**: `http://localhost:4200`
    - **Valid redirect URIs**: `http://localhost:4200/*`
    - **Valid post logout redirect URIs**: `http://localhost:4200/*`
    - **Web Origins**: `http://localhost:4200`
    - Klicke "Save"

## 5. Backend Service Account Client erstellen (für Permission-Verwaltung)

⚠️ **Wichtig**: Dieser Client wird benötigt, damit das Backend Benutzer per E-Mail suchen und Permissions verwalten
kann!

1. Gehe zu "Clients" im linken Menü
2. Klicke "Create client"

### Schritt 1: General Settings

- **Client type**: `OpenID Connect`
- **Client ID**: `vocab-trainer-backend`
- Klicke "Next"

### Schritt 2: Capability config

- ✅ **Client authentication**: `ON` (wichtig!)
- ❌ **Authorization**: `OFF`
- **Authentication flow**:
    - ❌ **Standard flow**: `OFF`
    - ❌ **Direct access grants**: `OFF`
    - ✅ **Service accounts roles**: `ON` (wichtig!)
    - ❌ **OAuth 2.0 Device Authorization Grant**: `OFF`
    - ❌ **OIDC CIBA Grant**: `OFF`
- Klicke "Next"

### Schritt 3: Login settings

- Lasse alle Felder leer (nicht benötigt für Service Account)
- Klicke "Save"

### Schritt 4: Client Secret kopieren

1. Nach dem Speichern öffnet sich die Client-Detailseite
2. Wechsle zum Tab **"Credentials"**
3. Du siehst das **Client Secret**
4. Klicke auf das Kopier-Symbol neben dem Secret
5. **Bewahre dieses Secret sicher auf!**

### Schritt 5: Service Account Roles zuweisen

1. Bleibe auf der Client-Detailseite von `vocab-trainer-backend`
2. Wechsle zum Tab **"Service account roles"**
3. Klicke auf **"Assign role"**
4. **Wichtig**: Wähle oben **"Filter by clients"** aus (NICHT "Filter by realm roles"!)
5. Suche in der Liste nach **`realm-management`** und klappe es auf
6. Suche und aktiviere folgende Rolle:
    - ✅ **`view-users`** (oder `manage-users` für mehr Rechte)
7. Klicke auf **"Assign"**

💡 **Hinweis**: Die `view-users` Rolle ist eine **Client Role** des `realm-management` Clients, nicht eine Realm Role.
Deshalb musst du "Filter by clients" wählen!

### Schritt 6: Client Secret in application-dev.yml einfügen

1. Öffne die Datei `vocab-trainer/src/main/resources/application-dev.yml`
2. Füge das kopierte Client Secret ein:

```yaml
keycloak:
  server-url: http://localhost:9090
  realm: vocabtrainer
  client-id: vocab-trainer-backend
  client-secret: HIER_DEIN_CLIENT_SECRET_EINFÜGEN  # Das kopierte Secret hier einfügen
```

⚠️ **Wichtig**: Das Client Secret sollte **nie** in ein öffentliches Repository committet werden!

## 6. Test-User erstellen

1. Gehe zu "Users" im linken Menü
2. Klicke "Create new user"
3. Konfiguration:
    - **Username**: `testuser`
    - **Email**: `test@example.com`
    - **First name**: `Test`
    - **Last name**: `User`
    - ✅ **Email verified**: ON (wichtig!)
    - Klicke "Create"

4. **Credentials Tab** (Passwort setzen):
    - Klicke auf den Tab "Credentials"
    - Klicke "Set password"
    - **Password**: `testpassword`
    - **Password confirmation**: `testpassword`
    - ❌ **Temporary**: OFF (wichtig! Sonst muss User beim ersten Login das Passwort ändern)
    - Klicke "Save"
    - Bestätige mit "Save password"

## 7. Realm Roles erstellen (optional)

1. Gehe zu "Realm roles" im linken Menü
2. Klicke "Create role"
3. **Role name**: `USER`
4. Klicke "Save"

5. Weise die Rolle dem User zu:
    - Gehe zu "Users" → klicke auf "testuser"
    - Tab "Role mapping"
    - Klicke "Assign role"
    - Filtere bei "realm roles"
    - Wähle "USER"
    - Klicke "Assign"

## 8. Test: Token abrufen

### Mit IntelliJ HTTP Client (empfohlen):

Öffne die Datei `api-tests.http` und führe Schritt 1 aus:

```http
POST http://localhost:9090/realms/vocabtrainer/protocol/openid-connect/token
Content-Type: application/x-www-form-urlencoded

grant_type=password&client_id=vocab-trainer-client&username=testuser&password=testpassword
```

### Mit curl (Windows PowerShell):

```powershell
curl -X POST http://localhost:9090/realms/vocabtrainer/protocol/openid-connect/token `
  -H "Content-Type: application/x-www-form-urlencoded" `
  -d "grant_type=password&client_id=vocab-trainer-client&username=testuser&password=testpassword"
```

### Erwartete Response:

```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI...",
  "expires_in": 300,
  "refresh_expires_in": 1800,
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI...",
  "token_type": "Bearer"
}
```

## 9. Test: Permission API (nach Service Account Setup)

Nach dem Einrichten des Service Account Clients kannst du testen, ob die Permission-Verwaltung funktioniert:

```http
PUT http://localhost:8080/api/v1/deck/permissions
Content-Type: application/json
Authorization: Bearer <dein-jwt-token>

{
  "deckId": 1,
  "email": "test@example.com",
  "role": "EDITOR"
}
```

**Mögliche Rollen für Permissions:**

- **VIEWER** - Kann Deck nur ansehen
- **EDITOR** - Kann Deck bearbeiten
- **OWNER** - Hat volle Rechte

**Wichtige Hinweise:**

- ⚠️ Nur der **ursprüngliche Ersteller** eines Decks kann Permissions vergeben
- ⚠️ Die E-Mail-Adresse muss in Keycloak existieren
- ⚠️ Das Client Secret sollte **nie** in ein öffentliches Repository committet werden

## 10. Token dekodieren und testen

Gehe zu https://jwt.io und füge den `access_token` ein, um zu sehen:

- `sub`: User ID (wird als `userId` in deiner DB gespeichert)
- `preferred_username`: testuser
- `email`: test@example.com
- `realm_access.roles`: Array mit Rollen

## 11. Spring Boot application-dev.yml Konfiguration

Deine vollständige Konfiguration sollte sein:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: "http://localhost:9090/realms/vocabtrainer"

keycloak:
  server-url: http://localhost:9090
  realm: vocabtrainer
  client-id: vocab-trainer-backend
  client-secret: <dein-client-secret-hier>
```

✅ Das hast du bereits korrekt konfiguriert!

## 12. Wichtige Hinweise

### Warum "Direct access grants"?

- Ermöglicht Username/Password Grant (Resource Owner Password Credentials Flow)
- Ideal für Backend-Tests und die `api-tests.http` Datei
- **Nicht für Produktion empfohlen**, nur für Development und Testing

### Warum "Client authentication" OFF?

- Macht den Client zu einem "Public Client"
- Kein Client Secret erforderlich
- Einfacher für Testing und Frontend-Integration
- Für Produktion: Überlege, ob du einen vertraulichen Client brauchst

### Standard flow vs Direct access grants

- **Standard flow**: Für Browser-basierte Logins (Authorization Code Flow) - sicher für Produktion
- **Direct access grants**: Für direkte Username/Password Authentifizierung - nur für Tests

### Warum zwei Clients?

- **vocab-trainer-client**: Für Frontend und Tests (Public Client)
    - Standard flow für Browser-Login
    - Direct access grants für Tests

- **vocab-trainer-backend**: Für Backend-Operationen (Service Account)
    - Service accounts roles für Keycloak Admin API
    - Benötigt Client Secret
    - Wird für Permission-Verwaltung verwendet

## Schnell-Setup Script (PowerShell)

```powershell
# Keycloak starten
docker run -d -p 9090:8080 `
  -e KEYCLOAK_ADMIN=admin `
  -e KEYCLOAK_ADMIN_PASSWORD=admin `
  --name keycloak-vocabtrainer `
  quay.io/keycloak/keycloak:latest start-dev

# Warte 30 Sekunden bis Keycloak gestartet ist
Start-Sleep -Seconds 30

Write-Host "Keycloak läuft auf http://localhost:9090"
Write-Host "Admin Credentials: admin / admin"
Write-Host ""
Write-Host "Nächste Schritte:"
Write-Host "1. Öffne http://localhost:9090"
Write-Host "2. Erstelle Realm 'vocabtrainer'"
Write-Host "3. Erstelle Client 'vocab-trainer-client'"
Write-Host "4. Erstelle User 'testuser' mit Passwort 'testpassword'"
```

## Keycloak stoppen/starten

```powershell
# Stoppen
docker stop keycloak-vocabtrainer

# Starten
docker start keycloak-vocabtrainer

# Löschen
docker rm -f keycloak-vocabtrainer
```

## Wichtige Endpunkte

- **Admin Console**: http://localhost:9090
- **Token Endpoint**: http://localhost:9090/realms/vocabtrainer/protocol/openid-connect/token
- **User Info**: http://localhost:9090/realms/vocabtrainer/protocol/openid-connect/userinfo
- **JWKS (Public Keys)**: http://localhost:9090/realms/vocabtrainer/protocol/openid-connect/certs
- **Well-Known Config**: http://localhost:9090/realms/vocabtrainer/.well-known/openid-configuration

## Troubleshooting

### "Invalid credentials" beim Token-Abruf

- Prüfe, ob der User `testuser` existiert
- Prüfe, ob das Passwort korrekt gesetzt ist
- Stelle sicher, dass "Temporary" auf OFF steht

### "Client not found"

- Prüfe, ob der Realm `vocabtrainer` aktiv ist (Dropdown oben links)
- Prüfe die Client ID: `vocab-trainer-client` (exakt so schreiben)

### "Unauthorized" beim API-Aufruf

- Prüfe, ob der Token nicht abgelaufen ist (expires_in: 300 Sekunden = 5 Minuten)
- Prüfe, ob die `issuer-uri` in `application-dev.yml` korrekt ist
- Stelle sicher, dass Keycloak läuft
