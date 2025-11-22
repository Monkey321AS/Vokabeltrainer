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
import {updateWord} from '../../services/fn/word/update-word';
import {FormArray, FormBuilder, FormControl, ReactiveFormsModule, Validators} from '@angular/forms';
import {NavbarComponent} from '../../components/navbar/navbar.component';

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
  imports: [CommonModule, ReactiveFormsModule, NavbarComponent],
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

  // Update Word Modal
  showUpdateWordForm = signal(false);
  wordForm: any;
  updatingWord = signal(false);
  updateWordError = signal<string | null>(null);

  partOfSpeechOptions = [
    {value: '', label: 'Select Part of Speech'},
    {value: 'NOUN', label: 'Noun'},
    {value: 'VERB', label: 'Verb'},
    {value: 'ADJECTIVE', label: 'Adjective'},
    {value: 'ADVERB', label: 'Adverb'},
    {value: 'PRONOUN', label: 'Pronoun'},
    {value: 'PREPOSITION', label: 'Preposition'},
    {value: 'CONJUNCTION', label: 'Conjunction'},
    {value: 'INTERJECTION', label: 'Interjection'},
    {value: 'ARTICLE', label: 'Article'},
    {value: 'PARTICLE', label: 'Particle'},
    {value: 'OTHER', label: 'Other'},
    {value: 'STANDARD', label: 'Standard'}
  ];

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
    private readonly router: Router,
    private readonly fb: FormBuilder
  ) {
    this.wordForm = this.fb.group({
      baseForm: ['', [Validators.required, Validators.minLength(1), Validators.maxLength(255)]],
      scriptForm: ['', [Validators.maxLength(255)]],
      transliteration: ['', [Validators.maxLength(255)]],
      partOfSpeech: [''],
      context: ['', [Validators.maxLength(500)]],
      notes: ['', [Validators.maxLength(1000)]],
      translations: this.fb.array([this.createTranslationControl()])
    });
  }

  get translations(): FormArray {
    return this.wordForm.get('translations') as FormArray;
  }

  createTranslationControl(): FormControl {
    return this.fb.control('', [Validators.required, Validators.minLength(1), Validators.maxLength(255)]);
  }

  addTranslation() {
    this.translations.push(this.createTranslationControl());
  }

  removeTranslation(index: number) {
    if (this.translations.length > 1) {
      this.translations.removeAt(index);
    }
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
    const currentWord = this.word();
    if (!currentWord) return;

    // Populate form with current word data
    this.wordForm.patchValue({
      baseForm: currentWord.baseForm || '',
      scriptForm: currentWord.scriptForm || '',
      transliteration: currentWord.transliteration || '',
      partOfSpeech: currentWord.partOfSpeech || '',
      context: '',
      notes: currentWord.notes || ''
    });

    // Populate translations
    this.translations.clear();
    if (currentWord.translations && currentWord.translations.length > 0) {
      currentWord.translations.forEach(translation => {
        this.translations.push(this.fb.control(translation, [Validators.required, Validators.minLength(1), Validators.maxLength(255)]));
      });
    } else {
      this.translations.push(this.createTranslationControl());
    }

    this.updateWordError.set(null);
    this.showUpdateWordForm.set(true);
  }

  closeUpdateWordForm() {
    this.showUpdateWordForm.set(false);
    this.updateWordError.set(null);
    this.wordForm.reset();
    this.translations.clear();
    this.translations.push(this.createTranslationControl());
  }

  async updateWordSubmit() {
    if (this.wordForm.invalid || !this.wordId) {
      // Mark all fields as touched to show validation errors
      for (const key of Object.keys(this.wordForm.controls)) {
        this.wordForm.get(key)?.markAsTouched();
      }
      for (const control of this.translations.controls) {
        control.markAsTouched();
      }
      return;
    }

    try {
      this.updatingWord.set(true);
      this.updateWordError.set(null);

      // Filter out empty translations and trim them
      const translationsArray = this.translations.value
        .map((t: string) => t.trim())
        .filter((t: string) => t.length > 0);

      if (translationsArray.length === 0) {
        this.updateWordError.set('At least one translation is required');
        this.updatingWord.set(false);
        return;
      }

      const wordData = {
        baseForm: this.wordForm.value.baseForm.trim(),
        scriptForm: this.wordForm.value.scriptForm?.trim() || undefined,
        transliteration: this.wordForm.value.transliteration?.trim() || undefined,
        partOfSpeech: this.wordForm.value.partOfSpeech || undefined,
        context: this.wordForm.value.context?.trim() || undefined,
        notes: this.wordForm.value.notes?.trim() || undefined,
        translations: translationsArray
      };

      await lastValueFrom(
        updateWord(this.http, this.apiConfig.rootUrl, {
          'word-id': this.wordId,
          body: wordData
        })
      );

      // Reload word details after successful update
      await this.loadWordDetails();

      // Close form and reset
      this.closeUpdateWordForm();

    } catch (err: any) {
      console.error('Error updating word:', err);

      // Handle specific error messages from backend
      if (err.error?.error) {
        this.updateWordError.set(err.error.error);
      } else if (err.error?.message) {
        this.updateWordError.set(err.error.message);
      } else {
        this.updateWordError.set('Word could not be updated. Please try again.');
      }
    } finally {
      this.updatingWord.set(false);
    }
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
