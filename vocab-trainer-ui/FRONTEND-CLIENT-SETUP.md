# Keycloak Client Setup für Angular Frontend

## Client für Angular-Anwendung erstellen

1. **Öffne die Keycloak Admin Console**

- URL: http://localhost:9090
- Login: `admin` / `admin`

2. **Wähle den Realm "vocabtrainer"**

- Falls noch nicht erstellt: Klicke auf "Create Realm" und nenne ihn `vocabtrainer`

3. **Gehe zu "Clients"**

- Klicke im linken Menü auf "Clients"
- Klicke auf "Create client"

## Client-Konfiguration

### Schritt 1: General Settings

- **Client type**: `OpenID Connect`
- **Client ID**: `vocabtrainer` ⚠️ (genau so, ohne Bindestriche!)
- Klicke "Next"

### Schritt 2: Capability config

- ✅ **Client authentication**: OFF (Public Client für Frontend)
- ✅ **Authorization**: OFF
- **Authentication flow**:
  - ✅ **Standard flow** (Authorization Code Flow)
  - ❌ **Direct access grants** (nicht nötig für Frontend)
  - ❌ **Implicit flow** (veraltet)
  - Alle anderen: ❌ OFF
- Klicke "Next"

### Schritt 3: Login settings

- **Root URL**: `http://localhost:4200`
  - ℹ️ Die Basis-URL deiner Anwendung
- **Home URL**: `http://localhost:4200`
  - ℹ️ Die Standard-Startseite, zu der nach dem Login weitergeleitet wird (gleich wie Root URL)
- **Valid redirect URIs**:
  - `http://localhost:4200/*`
  - ℹ️ Erlaubte URLs, zu denen Keycloak nach dem Login zurückleiten darf (Wildcard `*` für alle Unterseiten)
- **Valid post logout redirect URIs**:
  - `http://localhost:4200/*`
  - ℹ️ Erlaubte URLs nach dem Logout
- **Web Origins**:
  - `http://localhost:4200`
  - ℹ️ Für CORS - erlaubt deiner Angular-App, Keycloak-APIs aufzurufen
- Klicke "Save"

## Test-User erstellen

1. **Gehe zu "Users"**

- Klicke "Create new user"

2. **User-Daten**:

- **Username**: `testuser`
- **Email**: `test@example.com`
- **First name**: `Test`
- **Last name**: `User`
- ✅ **Email verified**: ON
- Klicke "Create"

3. **Passwort setzen**:

- Klicke auf den Tab "Credentials"
- Klicke "Set password"
- **Password**: `test123`
- **Password confirmation**: `test123`
- ❌ **Temporary**: OFF (wichtig!)
- Klicke "Save"
- Bestätige mit "Save password"

## Theme aktivieren (Optional, aber empfohlen)

1. **Gehe zu "Realm settings"**
2. **Klicke auf den Tab "Themes"**
3. **Login theme**: Wähle `vocabtrainer`
4. Klicke "Save"

## Testen

1. **Starte deine Angular-Anwendung**:
   ```bash
   cd vocab-trainer-ui
   ng serve
   ```

2. **Öffne im Browser**: http://localhost:4200

3. **Erwartetes Verhalten**:

- Du wirst automatisch zur Keycloak-Login-Seite weitergeleitet
- Login mit: `testuser` / `test123`
- Nach erfolgreichem Login wirst du zurück zur App geleitet

## Troubleshooting

### "Client not found"

- ✅ Prüfe, dass der Client-Name exakt `vocabtrainer` ist (ohne Bindestriche)
- ✅ Prüfe, dass der Realm-Name `vocabtrainer` ist
- ✅ Starte Keycloak neu: `docker-compose restart keycloak`

### "Invalid redirect URI"

- ✅ Prüfe die "Valid redirect URIs" im Client
- ✅ Stelle sicher, dass `http://localhost:4200/*` eingetragen ist

### "CORS error"

- ✅ Prüfe "Web Origins" im Client
- ✅ Füge `http://localhost:4200` oder `*` hinzu

### Login-Loop

- ✅ Prüfe, dass "Email verified" beim User aktiviert ist
- ✅ Prüfe, dass "Temporary password" deaktiviert ist
