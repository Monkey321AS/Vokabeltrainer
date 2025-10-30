import {Injectable} from '@angular/core';
import Keycloak from 'keycloak-js';
import {UserProfile} from './user-profile';

@Injectable({
  providedIn: 'root'
})
export class KeycloakService {
  private _profile: UserProfile | undefined;

  constructor() {
  }

  private _keycloak: Keycloak | undefined;

  get keycloak() {
    this._keycloak ??= new Keycloak({
      url: 'http://localhost:9090',
      realm: 'vocabtrainer',
      clientId: 'vocabtrainer'
    });
    return this._keycloak;
  }

  get userProfile(): UserProfile | undefined {
    return this._profile;
  }

  async init() {
    const authenticated = await this.keycloak.init({
      onLoad: 'login-required'
    });

    if (authenticated) {
      this._profile = (await this.keycloak?.loadUserProfile()) as UserProfile;
      this._profile.token = this.keycloak?.token;

      // Extract user ID from token (sub claim)
      const tokenParsed = this.keycloak?.tokenParsed;
      if (tokenParsed && tokenParsed['sub']) {
        this._profile.id = tokenParsed['sub'] as string;
      }
    }
  }

  login() {
    return this.keycloak?.login();
  }

  logout() {
    return this.keycloak?.logout({redirectUri: 'http://localhost:4200'});
  }
}
