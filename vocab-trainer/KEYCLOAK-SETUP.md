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

1. Klicke auf den Dropdown neben "master" oben links
2. Klicke "Create Realm"
3. Name: `vocabtrainer`
4. Klick "Create"

## 4. Client erstellen

1. Gehe zu "Clients" im Menü
2. Klick "Create client"
3. Konfiguration:
    - **Client ID**: `vocab-trainer-client`
    - **Client Protocol**: `openid-connect`
    - Klick "Next"

4. **Capability config**:
    - ✅ Client authentication: ON (für Backend)
    - ✅ Authorization: OFF
    - ✅ Standard flow: ON
    - ✅ Direct access grants: ON (für Password Grant - zum Testen)
    - ✅ Implicit flow: OFF
    - ✅ Service accounts roles: ON
    - Klick "Next"

5. **Login settings**:
    - Valid redirect URIs: `http://localhost:4200/*` (für Angular Frontend)
    - Web Origins: `http://localhost:4200`
    - Klick "Save"

6. **Credentials Tab**:
    - Notiere dir das **Client Secret** (wird später im Frontend benötigt)

## 5. Test-User erstellen

1. Gehe zu "Users" im Menü
2. Klick "Add user"
3. Konfiguration:
    - **Username**: `testuser`
    - **Email**: `test@example.com`
    - **First name**: `Test`
    - **Last name**: `User`
    - ✅ Email verified: ON
    - Klick "Create"

4. **Credentials Tab**:
    - Klick "Set password"
    - **Password**: `testpassword`
    - **Password confirmation**: `testpassword`
    - ✅ Temporary: OFF (wichtig!)
    - Klick "Save"

## 6. Realm Roles erstellen (optional)

1. Gehe zu "Realm roles"
2. Klick "Create role"
3. Role name: `USER`
4. Klick "Save"

5. Weise die Rolle dem User zu:
    - Gehe zu Users → testuser
    - Tab "Role mapping"
    - Klick "Assign role"
    - Wähle "USER"
    - Klick "Assign"

## 7. Token Service Account konfigurieren (für Client Credentials)

1. Gehe zu Clients → `vocab-trainer-client`
2. Tab "Service account roles"
3. Weise benötigte Rollen zu

## 8. Test: Token abrufen

### Mit IntelliJ HTTP Client:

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

## 9. Token dekodieren und testen

Gehe zu https://jwt.io und füge den Access Token ein, um zu sehen:

- `sub`: User ID (wird als `userId` in deiner DB gespeichert)
- `preferred_username`: testuser
- `email`: test@example.com
- `realm_access.roles`: Array mit Rollen

## 10. Spring Boot application-dev.yml Konfiguration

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


