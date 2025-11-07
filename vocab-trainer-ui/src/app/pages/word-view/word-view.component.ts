import {Component, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, Router} from '@angular/router';
import {HttpClient} from '@angular/common/http';
import {ApiConfiguration} from '../../services/api-configuration';
import {ChapterResponseDto, WordResponseDto} from '../../services/models';
import {lastValueFrom} from 'rxjs';
import {getById} from '../../services/fn/word/get-by-id';
import {getAllTranslationsByWordId} from '../../services/fn/word-translation/get-all-translations-by-word-id';
import {findChaptersByDeck} from '../../services/fn/chapter/find-chapters-by-deck';
import {getChaptersByWord} from '../../services/fn/chapter/get-chapters-by-word';
import {addWordToChapter} from '../../services/fn/chapter/add-word-to-chapter';
import {removeWordFromChapter} from '../../services/fn/chapter/remove-word-from-chapter';
import {deleteWord} from '../../services/fn/word/delete-word';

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

  // Chapter Assignment Modal
  showChapterModal = signal(false);
  availableChapters = signal<ChapterResponseDto[]>([]);
  wordChapters = signal<number[]>([]);
  loadingChapters = signal(false);
  assigningChapter = signal(false);

  // Delete Word Modal
  showDeleteModal = signal(false);
  deletingWord = signal(false);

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

      // Set deckId from word data if not already set from route params
      if (!this.deckId && wordData.deckId) {
        this.deckId = wordData.deckId;
      }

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
    this.showChapterModal.set(true);

    if (!this.deckId || !this.wordId) {
      console.error('Cannot assign to chapters: deckId or wordId is missing');
      return;
    }

    this.loadChaptersForAssignment();
  }

  async loadChaptersForAssignment() {
    if (!this.deckId || !this.wordId) return;

    try {
      this.loadingChapters.set(true);

      // Load all chapters for this deck
      const chaptersResponse = await lastValueFrom(
        findChaptersByDeck(this.http, this.apiConfig.rootUrl, {'deck-id': this.deckId})
      );
      this.availableChapters.set((chaptersResponse.body as any) || []);

      // Load chapters this word is already assigned to
      const wordChaptersResponse = await lastValueFrom(
        getChaptersByWord(this.http, this.apiConfig.rootUrl, {'word-id': this.wordId})
      );
      const assignedChapters = Array.isArray(wordChaptersResponse.body)
        ? wordChaptersResponse.body as ChapterResponseDto[]
        : [];
      this.wordChapters.set(assignedChapters.map(ch => ch.id!));

    } catch (err) {
      console.error('Error loading chapters:', err);
    } finally {
      this.loadingChapters.set(false);
    }
  }

  closeChapterModal() {
    this.showChapterModal.set(false);
    this.availableChapters.set([]);
    this.wordChapters.set([]);
  }

  isWordInChapter(chapterId: number): boolean {
    return this.wordChapters().includes(chapterId);
  }

  async toggleChapterAssignment(chapterId: number, event: any) {
    const isChecked = event.target.checked;
    const wordId = this.wordId;

    if (!wordId) return;

    try {
      this.assigningChapter.set(true);

      if (isChecked) {
        // Add word to chapter
        await lastValueFrom(
          addWordToChapter(this.http, this.apiConfig.rootUrl, {
            body: {wordId, chapterId}
          })
        );
        this.wordChapters.set([...this.wordChapters(), chapterId]);
      } else {
        // Remove word from chapter
        await lastValueFrom(
          removeWordFromChapter(this.http, this.apiConfig.rootUrl, {
            'chapter-id': chapterId,
            'word-id': wordId
          })
        );
        this.wordChapters.set(this.wordChapters().filter(id => id !== chapterId));
      }

    } catch (err) {
      console.error('Error toggling chapter assignment:', err);
      // Revert checkbox state on error
      event.target.checked = !isChecked;
    } finally {
      this.assigningChapter.set(false);
    }
  }

  updateWord() {
    this.showContextMenu.set(false);
    // Navigate to edit word page (to be implemented)
    // For now, just log - the edit functionality would need a separate edit form/modal
    console.log('Update word:', this.wordId);
    // TODO: Implement edit word form/modal
  }

  deleteWord() {
    this.showContextMenu.set(false);
    this.showDeleteModal.set(true);
  }

  closeDeleteModal() {
    this.showDeleteModal.set(false);
  }

  async confirmDeleteWord() {
    if (!this.wordId) return;

    try {
      this.deletingWord.set(true);
      await lastValueFrom(
        deleteWord(this.http, this.apiConfig.rootUrl, {'word-id': this.wordId})
      );
      this.showDeleteModal.set(false);
      // Navigate back after successful deletion
      this.goBack();
    } catch (err) {
      console.error('Error deleting word:', err);
      alert('Failed to delete word. Please try again.');
    } finally {
      this.deletingWord.set(false);
    }
  }
}
