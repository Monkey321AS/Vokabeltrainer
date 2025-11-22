import {Component, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {Router} from '@angular/router';
import {DeckResponseDto} from '../../services/models';
import {KeycloakService} from '../../services/keycloak/keycloak-service';
import {HttpClient} from '@angular/common/http';
import {ApiConfiguration} from '../../services/api-configuration';
import {lastValueFrom} from 'rxjs';
import {NavbarComponent} from '../../components/navbar/navbar.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, NavbarComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  decks = signal<DeckResponseDto[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  userName = signal<string>('');

  // Language code mapping (ISO 639-3 to display name)
  private readonly languageNames: { [key: string]: string } = {
    'eng': 'English',
    'deu': 'German',
    'spa': 'Spanish',
    'fra': 'French',
    'ita': 'Italian',
    'por': 'Portuguese',
    'rus': 'Russian',
    'jpn': 'Japanese',
    'cmn': 'Chinese',
    'ara': 'Arabic',
    'nld': 'Dutch',
    'swe': 'Swedish',
    'dan': 'Danish',
    'nor': 'Norwegian',
    'ron': 'Romanian',
    'pol': 'Polish',
    'ces': 'Czech',
    'slk': 'Slovak',
    'ell': 'Greek',
    'kor': 'Korean',
    'tha': 'Thai',
    'vie': 'Vietnamese',
    'heb': 'Hebrew',
    'tur': 'Turkish',
    'fin': 'Finnish',
    'hun': 'Hungarian',
    'und': 'Unknown'
  };

  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfiguration,
    private readonly router: Router,
    private readonly keycloakService: KeycloakService
  ) {
  }

  ngOnInit() {
    this.loadUserInfo();
    this.loadDecks();
  }

  loadUserInfo() {
    const profile = this.keycloakService.userProfile;
    if (profile) {
      this.userName.set(profile.firstName || profile.username || 'User');
    }
  }

  async loadDecks() {
    try {
      this.loading.set(true);
      this.error.set(null);

      const decks = await lastValueFrom(
        this.http.get<DeckResponseDto[]>(
          `${this.apiConfig.rootUrl}/deck/my-decks`
        )
      );

      this.decks.set(decks || []);
    } catch (err: any) {
      console.error('Error loading decks:', err);
      this.error.set('Decks could not be loaded. Please try again later.');
      this.decks.set([]);
    } finally {
      this.loading.set(false);
    }
  }

  openDeck(deckId: number | undefined) {
    if (deckId) {
      this.router.navigate(['/deck', deckId]);
    }
  }

  createNewDeck() {
    this.router.navigate(['/deck/new']);
  }

  logout() {
    this.keycloakService.logout();
  }

  getLanguageName(code: string | undefined): string {
    if (!code) return 'Unknown';
    return this.languageNames[code.toLowerCase()] || 'Unknown';
  }

  getCreatorDisplay(createdBy: string | undefined, createdByUsername: string | undefined): string {
    const currentUserId = this.keycloakService.userProfile?.id;
    const currentUsername = this.keycloakService.userProfile?.username;

    // Check if the creator is the current user (by ID or username)
    if (currentUserId && createdBy === currentUserId) {
      return 'By me';
    }

    if (currentUsername && createdByUsername === currentUsername) {
      return 'By me';
    }

    // If we have a username from the backend, use it
    if (createdByUsername) {
      return createdByUsername;
    }

    // Fallback: show 'Unknown'
    return 'Unknown';
  }
}
