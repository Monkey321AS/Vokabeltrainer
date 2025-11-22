import {Component, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {Router} from '@angular/router';
import {DeckResponseDto, PageResponse} from '../../services/models';
import {KeycloakService} from '../../services/keycloak/keycloak-service';
import {HttpClient, HttpParams} from '@angular/common/http';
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
  sharedDecks = signal<DeckResponseDto[]>([]);
  sharedPage = signal(0);
  sharedSize = 8;
  sharedTotalPages = signal(0);
  sharedTotalElements = signal(0);
  sharedSearch = '';
  sharedSearchApplied = '';
  sharedLoading = signal(true);
  sharedError = signal<string | null>(null);
  joiningDeckIds = signal<Set<number>>(new Set());
  userName = signal<string>('');
  // no debounce; filtering happens on button click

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
    this.loadSharedDecks();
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

  async loadSharedDecks(search: string | null = null) {
    try {
      this.sharedLoading.set(true);
      this.sharedError.set(null);
      let params = new HttpParams()
        .set('page', this.sharedPage().toString())
        .set('size', this.sharedSize.toString());
      const query = search ?? this.sharedSearchApplied;
      if (query && query.trim().length > 0) {
        params = params.set('search', query.trim());
      }
      const response = await lastValueFrom(
        this.http.get<PageResponse>(
          `${this.apiConfig.rootUrl}/deck/shared`,
          {params}
        )
      );
      const content = (response.content as DeckResponseDto[]) || [];
      this.sharedDecks.set(content);
      this.sharedTotalPages.set(response.totalPages || 0);
      this.sharedTotalElements.set(response.totalElements || 0);
      this.sharedPage.set(response.pageNumber || 0);
    } catch (err: any) {
      console.error('Error loading shared decks:', err);
      this.sharedError.set('Shared decks could not be loaded. Please try again later.');
      this.sharedDecks.set([]);
      this.sharedTotalPages.set(0);
      this.sharedTotalElements.set(0);
    } finally {
      this.sharedLoading.set(false);
    }
  }

  onSharedSearchInput(value: string) {
    this.sharedSearch = value;
  }

  applySharedSearch() {
    this.sharedPage.set(0);
    this.sharedSearchApplied = this.sharedSearch;
    this.loadSharedDecks(this.sharedSearchApplied);
  }

  changeSharedPage(offset: number) {
    const target = this.sharedPage() + offset;
    if (target < 0 || (this.sharedTotalPages() > 0 && target >= this.sharedTotalPages())) {
      return;
    }
    this.sharedPage.set(target);
    this.loadSharedDecks();
  }

  async addSharedDeck(deckId: number | undefined, event?: MouseEvent) {
    if (!deckId) {
      return;
    }
    event?.stopPropagation();
    const currentSet = new Set(this.joiningDeckIds().values());
    currentSet.add(deckId);
    this.joiningDeckIds.set(currentSet);
    try {
      await lastValueFrom(
        this.http.post<void>(`${this.apiConfig.rootUrl}/deck/${deckId}/shared/join`, {})
      );
      await this.loadDecks();
      this.sharedPage.set(0);
      await this.loadSharedDecks();
    } catch (err: any) {
      console.error('Error joining shared deck:', err);
    } finally {
      const updatedSet = new Set(this.joiningDeckIds().values());
      updatedSet.delete(deckId);
      this.joiningDeckIds.set(updatedSet);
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

  isDeckAlreadyAdded(deckId: number | undefined): boolean {
    if (!deckId) {
      return false;
    }
    return this.decks().some(deck => deck.id === deckId);
  }
}
