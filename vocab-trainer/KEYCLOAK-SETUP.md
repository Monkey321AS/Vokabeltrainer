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

## 4. Client erstellen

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

## 5. Test-User erstellen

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

## 6. Realm Roles erstellen (optional)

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

## 7. Test: Token abrufen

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

## 8. Token dekodieren und testen

Gehe zu https://jwt.io und füge den `access_token` ein, um zu sehen:

- `sub`: User ID (wird als `userId` in deiner DB gespeichert)
- `preferred_username`: testuser
- `email`: test@example.com
- `realm_access.roles`: Array mit Rollen

## 9. Spring Boot application-dev.yml Konfiguration

Deine Konfiguration sollte sein:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: "http://localhost:9090/realms/vocabtrainer"
```

✅ Das hast du bereits korrekt konfiguriert!

## 10. Wichtige Hinweise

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
