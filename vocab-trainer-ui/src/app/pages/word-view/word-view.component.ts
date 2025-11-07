import {Component, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, Router} from '@angular/router';
import {HttpClient} from '@angular/common/http';
import {ApiConfiguration} from '../../services/api-configuration';
import {WordResponseDto} from '../../services/models';
import {lastValueFrom} from 'rxjs';
import {getById} from '../../services/fn/word/get-by-id';
import {getAllTranslationsByWordId} from '../../services/fn/word-translation/get-all-translations-by-word-id';

interface WordTranslationResponse {
  id?: number;
  translation?: string;
  context?: string;
  wordId?: number;
  createdDate?: string;
  lastModifiedDate?: string;
}

interface WordWithTranslations extends WordResponseDto {
  translations?: string[];
}

@Component({
  selector: 'app-word-view',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './word-view.component.html',
  styleUrl: './word-view.component.scss'
})
export class WordViewComponent implements OnInit {
  word = signal<WordWithTranslations | null>(null);
  loading = signal(true);
  error = signal<string | null>(null);

  wordId: number | null = null;
  deckId: number | null = null;
  chapterId: number | null = null;

  // Context Menu
  showContextMenu = signal(false);

  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfiguration,
    private readonly route: ActivatedRoute,
    private readonly router: Router
  ) {
  }

  ngOnInit() {
    this.route.paramMap.subscribe(params => {
      const wordId = params.get('wordId');
      const deckId = params.get('deckId');
      const chapterId = params.get('chapterId');

      if (wordId) {
        this.wordId = +wordId;
        this.deckId = deckId ? +deckId : null;
        this.chapterId = chapterId ? +chapterId : null;
        this.loadWordDetails();
      }
    });

    // Close context menu when clicking outside
    document.addEventListener('click', () => {
      this.showContextMenu.set(false);
    });
  }

  async loadWordDetails() {
    if (!this.wordId) return;

    try {
      this.loading.set(true);
      this.error.set(null);

      // Load word details
      const wordResponse = await lastValueFrom(
        getById(this.http, this.apiConfig.rootUrl, {'word-id': this.wordId})
      );

      const wordData = wordResponse.body as WordResponseDto;

      // Load translations
      const translationsResponse = await lastValueFrom(
        getAllTranslationsByWordId(this.http, this.apiConfig.rootUrl, {'word-id': this.wordId})
      );

      const translationObjects = Array.isArray(translationsResponse.body)
        ? translationsResponse.body as WordTranslationResponse[]
        : [];
      const translationStrings = translationObjects
        .map(t => t.translation)
        .filter((t): t is string => !!t);

      this.word.set({
        ...wordData,
        translations: translationStrings
      });

    } catch (err: any) {
      console.error('Error loading word details:', err);
      this.error.set('Word details could not be loaded. Please try again later.');
    } finally {
      this.loading.set(false);
    }
  }

  goBack() {
    if (this.chapterId && this.deckId) {
      this.router.navigate(['/deck', this.deckId, 'chapter', this.chapterId]);
    } else if (this.deckId) {
      this.router.navigate(['/deck', this.deckId]);
    } else {
      this.router.navigate(['/dashboard']);
    }
  }

  openSettings(event: Event) {
    event.stopPropagation();
    this.showContextMenu.set(!this.showContextMenu());
  }

  assignToChapters() {
    this.showContextMenu.set(false);
    // TODO: Navigate to chapter assignment
    console.log('Assign to chapters for word:', this.wordId);
  }

  updateWord() {
    this.showContextMenu.set(false);
    // TODO: Navigate to edit word
    console.log('Update word:', this.wordId);
  }

  deleteWord() {
    this.showContextMenu.set(false);
    // TODO: Implement delete word functionality
    console.log('Delete word:', this.wordId);
  }
}
