import {Component, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, Router} from '@angular/router';
import {HttpClient} from '@angular/common/http';
import {ApiConfiguration} from '../../services/api-configuration';
import {ChapterResponseDto, DeckResponseDto, WordResponseDto} from '../../services/models';
import {lastValueFrom} from 'rxjs';
import {getById1} from '../../services/fn/deck/get-by-id-1';
import {findChaptersByDeck} from '../../services/fn/chapter/find-chapters-by-deck';
import {findUnassignedWordsByDeck} from '../../services/fn/word/find-unassigned-words-by-deck';

@Component({
  selector: 'app-deck-detail',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './deck-detail.component.html',
  styleUrl: './deck-detail.component.scss'
})
export class DeckDetailComponent implements OnInit {
  deck = signal<DeckResponseDto | null>(null);
  chapters = signal<ChapterResponseDto[]>([]);
  unassignedWords = signal<WordResponseDto[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  deckId: number | null = null;

  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfiguration,
    private readonly route: ActivatedRoute,
    private readonly router: Router
  ) {
  }

  ngOnInit() {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) {
        this.deckId = +id;
        this.loadDeckDetails();
      }
    });
  }

  async loadDeckDetails() {
    if (!this.deckId) return;

    try {
      this.loading.set(true);
      this.error.set(null);

      // Load deck, chapters, and unassigned words in parallel
      const [deckResponse, chaptersResponse, unassignedWordsResponse] = await Promise.all([
        lastValueFrom(
          getById1(this.http, this.apiConfig.rootUrl, {'deck-id': this.deckId})
        ),
        lastValueFrom(
          findChaptersByDeck(this.http, this.apiConfig.rootUrl, {'deck-id': this.deckId})
        ),
        lastValueFrom(
          findUnassignedWordsByDeck(this.http, this.apiConfig.rootUrl, {'deck-id': this.deckId})
        )
      ]);

      this.deck.set(deckResponse.body);
      this.chapters.set((chaptersResponse.body as any) || []);
      this.unassignedWords.set(Array.isArray((unassignedWordsResponse.body as any)) ? (unassignedWordsResponse.body as any) : []);

    } catch (err: any) {
      console.error('Error loading deck details:', err);
      this.error.set('Deck details could not be loaded. Please try again later.');
    } finally {
      this.loading.set(false);
    }
  }

  openChapter(chapterId: number | undefined) {
    if (chapterId && this.deckId) {
      // TODO: Navigate to chapter detail view
      console.log('Open chapter:', chapterId);
    }
  }

  openSettings() {
    if (this.deckId) {
      // TODO: Navigate to deck settings
      console.log('Open settings for deck:', this.deckId);
    }
  }

  addChapter() {
    if (this.deckId) {
      // TODO: Navigate to create chapter page or open modal
      console.log('Add chapter to deck:', this.deckId);
    }
  }

  addWord() {
    if (this.deckId) {
      // TODO: Navigate to create word page or open modal
      console.log('Add word to deck:', this.deckId);
    }
  }

  goBack() {
    this.router.navigate(['/dashboard']);
  }
}
