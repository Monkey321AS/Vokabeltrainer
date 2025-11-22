import {Component, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, Router} from '@angular/router';
import {HttpClient} from '@angular/common/http';
import {ApiConfiguration} from '../../services/api-configuration';
import {ChapterResponseDto, WordResponseDto} from '../../services/models';
import {lastValueFrom} from 'rxjs';
import {getById2} from '../../services/fn/chapter/get-by-id-2';
import {getWordsByChapter} from '../../services/fn/chapter/get-words-by-chapter';
import {getAllTranslationsByWordId} from '../../services/fn/word-translation/get-all-translations-by-word-id';
import {findChaptersByDeck} from '../../services/fn/chapter/find-chapters-by-deck';
import {addWordToChapter} from '../../services/fn/chapter/add-word-to-chapter';
import {getChaptersByWord} from '../../services/fn/chapter/get-chapters-by-word';
import {removeWordFromChapter} from '../../services/fn/chapter/remove-word-from-chapter';
import {deleteChapter} from '../../services/fn/chapter/delete-chapter';
import {deleteChapterWithWords} from '../../services/fn/chapter/delete-chapter-with-words';
import {updateChapter} from '../../services/fn/chapter/update-chapter';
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
  selector: 'app-chapter-view',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, NavbarComponent],
  templateUrl: './chapter-view.component.html',
  styleUrl: './chapter-view.component.scss'
})
export class ChapterViewComponent implements OnInit {
  chapter = signal<ChapterResponseDto | null>(null);
  words = signal<WordWithTranslations[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);

  deckId: number | null = null;
  chapterId: number | null = null;

  // Settings Context Menu
  showSettingsMenu = signal(false);

  // Context Menu
  activeContextMenu = signal<number | null>(null);

  // Update Word Modal
  showUpdateWordForm = signal(false);
  selectedWordForUpdate = signal<WordWithTranslations | null>(null);
  wordForm: any;
  updatingWord = signal(false);
  updateWordError = signal<string | null>(null);

  // Update Chapter Modal
  showUpdateChapterForm = signal(false);
  chapterForm: any;
  updatingChapter = signal(false);
  updateChapterError = signal<string | null>(null);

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
  selectedWord = signal<WordWithTranslations | null>(null);
  availableChapters = signal<ChapterResponseDto[]>([]);
  wordChapters = signal<number[]>([]);
  loadingChapters = signal(false);
  assigningChapter = signal(false);

  // Delete Chapter Modal
  showDeleteChapterModal = signal(false);
  deletingChapter = signal(false);

  // Delete Word Modal
  showDeleteWordModal = signal(false);
  selectedWordForDeletion = signal<WordWithTranslations | null>(null);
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

    this.chapterForm = this.fb.group({
      title: ['', [Validators.required, Validators.minLength(1), Validators.maxLength(255)]],
      orderIndex: [1, [Validators.required, Validators.min(0)]]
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
      const deckId = params.get('deckId');
      const chapterId = params.get('chapterId');

      if (deckId && chapterId) {
        this.deckId = +deckId;
        this.chapterId = +chapterId;
        this.loadChapterDetails();
      }
    });

    // Close context menu when clicking outside
    document.addEventListener('click', () => {
      this.activeContextMenu.set(null);
      this.showSettingsMenu.set(false);
    });
  }

  async loadChapterDetails() {
    if (!this.chapterId) return;

    try {
      this.loading.set(true);
      this.error.set(null);

      // Load chapter and words in parallel
      const [chapterResponse, wordsResponse] = await Promise.all([
        lastValueFrom(
          getById2(this.http, this.apiConfig.rootUrl, {'chapter-id': this.chapterId})
        ),
        lastValueFrom(
          getWordsByChapter(this.http, this.apiConfig.rootUrl, {'chapter-id': this.chapterId})
        )
      ]);

      this.chapter.set(chapterResponse.body as ChapterResponseDto);

      const words = Array.isArray(wordsResponse.body) ? wordsResponse.body as WordResponseDto[] : [];

      // Load translations for each word
      const wordsWithTranslations = await Promise.all(
        words.map(async (word: WordResponseDto) => {
          if (word.id) {
            try {
              const translationsResponse = await lastValueFrom(
                getAllTranslationsByWordId(this.http, this.apiConfig.rootUrl, {'word-id': word.id})
              );
              const translationObjects = Array.isArray(translationsResponse.body)
                ? translationsResponse.body as WordTranslationResponse[]
                : [];
              const translationStrings = translationObjects
                .map(t => t.translation)
                .filter((t): t is string => !!t);

              return {
                ...word,
                translations: translationStrings
              };
            } catch (err) {
              console.error(`Error loading translations for word ${word.id}:`, err);
              return {...word, translations: []};
            }
          }
          return {...word, translations: []};
        })
      );

      this.words.set(wordsWithTranslations);

    } catch (err: any) {
      console.error('Error loading chapter details:', err);
      this.error.set('Chapter details could not be loaded. Please try again later.');
    } finally {
      this.loading.set(false);
    }
  }

  goBack() {
    if (this.deckId) {
      this.router.navigate(['/deck', this.deckId]);
    } else {
      this.router.navigate(['/dashboard']);
    }
  }

  openWord(wordId: number | undefined) {
    if (wordId && this.deckId && this.chapterId) {
      this.router.navigate(['/deck', this.deckId, 'chapter', this.chapterId, 'word', wordId]);
    }
  }

  openSettings(event: Event) {
    event.stopPropagation();
    this.showSettingsMenu.set(!this.showSettingsMenu());
  }

  updateChapter() {
    this.showSettingsMenu.set(false);
    if (!this.chapter()) return;

    // Populate form with current chapter data
    this.chapterForm.patchValue({
      title: this.chapter()?.title || '',
      orderIndex: this.chapter()?.orderIndex || 1
    });

    this.updateChapterError.set(null);
    this.showUpdateChapterForm.set(true);
  }

  closeUpdateChapterForm() {
    this.showUpdateChapterForm.set(false);
    this.updateChapterError.set(null);
    this.chapterForm.reset();
  }

  async updateChapterSubmit() {
    if (this.chapterForm.invalid || !this.chapterId) {
      // Mark all fields as touched to show validation errors
      for (const key of Object.keys(this.chapterForm.controls)) {
        this.chapterForm.get(key)?.markAsTouched();
      }
      return;
    }

    try {
      this.updatingChapter.set(true);
      this.updateChapterError.set(null);

      const chapterData = {
        title: this.chapterForm.value.title.trim(),
        orderIndex: this.chapterForm.value.orderIndex
      };

      await lastValueFrom(
        updateChapter(this.http, this.apiConfig.rootUrl, {
          'chapter-id': this.chapterId,
          body: chapterData
        })
      );

      // Reload chapter details after successful update
      await this.loadChapterDetails();

      // Close form
      this.closeUpdateChapterForm();

    } catch (err: any) {
      console.error('Error updating chapter:', err);

      if (err.error?.error) {
        this.updateChapterError.set(err.error.error);
      } else if (err.error?.message) {
        this.updateChapterError.set(err.error.message);
      } else {
        this.updateChapterError.set('Chapter could not be updated. Please try again.');
      }
    } finally {
      this.updatingChapter.set(false);
    }
  }

  deleteChapter() {
    this.showSettingsMenu.set(false);
    this.showDeleteChapterModal.set(true);
  }

  closeDeleteChapterModal() {
    this.showDeleteChapterModal.set(false);
  }

  async deleteChapterOnly() {
    if (!this.chapterId) return;

    try {
      this.deletingChapter.set(true);
      await lastValueFrom(
        deleteChapter(this.http, this.apiConfig.rootUrl, {'chapter-id': this.chapterId})
      );
      this.showDeleteChapterModal.set(false);
      this.goBack();
    } catch (err) {
      console.error('Error deleting chapter:', err);
      alert('Error deleting chapter. Please try again.');
    } finally {
      this.deletingChapter.set(false);
    }
  }

  async deleteChapterWithWords() {
    if (!this.chapterId) return;

    try {
      this.deletingChapter.set(true);
      await lastValueFrom(
        deleteChapterWithWords(this.http, this.apiConfig.rootUrl, {'chapter-id': this.chapterId})
      );
      this.showDeleteChapterModal.set(false);
      this.goBack();
    } catch (err) {
      console.error('Error deleting chapter with words:', err);
      alert('Error deleting chapter with words. Please try again.');
    } finally {
      this.deletingChapter.set(false);
    }
  }

  // Context Menu Methods
  toggleContextMenu(event: Event, wordId: number) {
    event.stopPropagation();
    if (this.activeContextMenu() === wordId) {
      this.activeContextMenu.set(null);
    } else {
      this.activeContextMenu.set(wordId);
    }
  }

  editWord(wordId: number) {
    this.activeContextMenu.set(null);
    const word = this.words().find(w => w.id === wordId);
    if (!word) return;

    this.selectedWordForUpdate.set(word);

    // Populate form with current word data
    this.wordForm.patchValue({
      baseForm: word.baseForm || '',
      scriptForm: word.scriptForm || '',
      transliteration: word.transliteration || '',
      partOfSpeech: word.partOfSpeech || '',
      context: '',
      notes: word.notes || ''
    });

    // Populate translations
    this.translations.clear();
    if (word.translations && word.translations.length > 0) {
      word.translations.forEach(translation => {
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
    this.selectedWordForUpdate.set(null);
    this.wordForm.reset();
    this.translations.clear();
    this.translations.push(this.createTranslationControl());
  }

  async updateWordSubmit() {
    if (this.wordForm.invalid || !this.selectedWordForUpdate()?.id) {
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
          'word-id': this.selectedWordForUpdate()!.id!,
          body: wordData
        })
      );

      // Reload chapter details after successful update
      await this.loadChapterDetails();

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

  deleteWord(word: WordWithTranslations) {
    this.activeContextMenu.set(null);
    this.selectedWordForDeletion.set(word);
    this.showDeleteWordModal.set(true);
  }

  closeDeleteWordModal() {
    this.showDeleteWordModal.set(false);
    this.selectedWordForDeletion.set(null);
  }

  async confirmDeleteWord() {
    const word = this.selectedWordForDeletion();
    if (!word || !word.id) return;

    try {
      this.deletingWord.set(true);
      await lastValueFrom(
        deleteWord(this.http, this.apiConfig.rootUrl, {'word-id': word.id})
      );
      this.showDeleteWordModal.set(false);
      this.selectedWordForDeletion.set(null);
      // Reload chapter details to update the word list
      await this.loadChapterDetails();
    } catch (err) {
      console.error('Error deleting word:', err);
      alert('Error deleting word. Please try again.');
    } finally {
      this.deletingWord.set(false);
    }
  }

  async assignToChapters(word: WordWithTranslations) {
    this.activeContextMenu.set(null);
    this.selectedWord.set(word);
    this.showChapterModal.set(true);

    if (!this.deckId || !word.id) return;

    try {
      this.loadingChapters.set(true);

      // Load all chapters for this deck
      const chaptersResponse = await lastValueFrom(
        findChaptersByDeck(this.http, this.apiConfig.rootUrl, {'deck-id': this.deckId})
      );
      this.availableChapters.set((chaptersResponse.body as any) || []);

      // Load chapters this word is already assigned to
      const wordChaptersResponse = await lastValueFrom(
        getChaptersByWord(this.http, this.apiConfig.rootUrl, {'word-id': word.id})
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
    this.selectedWord.set(null);
    this.availableChapters.set([]);
    this.wordChapters.set([]);
  }

  isWordInChapter(chapterId: number): boolean {
    return this.wordChapters().includes(chapterId);
  }

  async toggleChapterAssignment(chapterId: number, event: any) {
    const isChecked = event.target.checked;
    const wordId = this.selectedWord()?.id;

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

      // Reload chapter details if we modified the current chapter
      if (chapterId === this.chapterId) {
        await this.loadChapterDetails();
      }

    } catch (err) {
      console.error('Error toggling chapter assignment:', err);
      // Revert checkbox state on error
      event.target.checked = !isChecked;
    } finally {
      this.assigningChapter.set(false);
    }
  }
}
