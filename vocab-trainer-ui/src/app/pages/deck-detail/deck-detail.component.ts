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
import {FormArray, FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {createChapter} from '../../services/fn/chapter/create-chapter';
import {updateChapter} from '../../services/fn/chapter/update-chapter';
import {createWord} from '../../services/fn/word/create-word';
import {updateWord} from '../../services/fn/word/update-word';
import {updateDeck} from '../../services/fn/deck/update-deck';
import {getAllTranslationsByWordId} from '../../services/fn/word-translation/get-all-translations-by-word-id';
import {addWordToChapter} from '../../services/fn/chapter/add-word-to-chapter';
import {getChaptersByWord} from '../../services/fn/chapter/get-chapters-by-word';
import {removeWordFromChapter} from '../../services/fn/chapter/remove-word-from-chapter';
import {CdkDrag, CdkDragDrop, CdkDragPlaceholder, CdkDropList} from '@angular/cdk/drag-drop';
import {getMyPermissionForDeck} from '../../services/fn/deck/get-my-permission-for-deck';
import {deleteDeck} from '../../services/fn/deck/delete-deck';
import {deleteWord} from '../../services/fn/word/delete-word';
import {NavbarComponent} from '../../components/navbar/navbar.component';
import {getDueWordsCount} from '../../services/fn/word-progress/get-due-words-count';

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
  selector: 'app-deck-detail',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, CdkDropList, CdkDrag, CdkDragPlaceholder, NavbarComponent],
  templateUrl: './deck-detail.component.html',
  styleUrl: './deck-detail.component.scss'
})
export class DeckDetailComponent implements OnInit {
  deck = signal<DeckResponseDto | null>(null);
  chapters = signal<ChapterResponseDto[]>([]);
  unassignedWords = signal<WordWithTranslations[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  deckId: number | null = null;

  // User permission for this deck
  userPermission = signal<string | null>(null);

  // Settings Context Menu
  showSettingsMenu = signal(false);

  showChapterForm = signal(false);
  chapterForm: FormGroup;
  savingChapter = signal(false);
  chapterError = signal<string | null>(null);

  showWordForm = signal(false);
  wordForm: FormGroup;
  savingWord = signal(false);
  wordError = signal<string | null>(null);

  // Update Word Modal
  showUpdateWordForm = signal(false);
  selectedWordForUpdate = signal<WordWithTranslations | null>(null);
  updatingWord = signal(false);
  updateWordError = signal<string | null>(null);

  // Update Chapter Modal
  showUpdateChapterForm = signal(false);
  selectedChapterForUpdate = signal<ChapterResponseDto | null>(null);
  updatingChapter = signal(false);
  updateChapterError = signal<string | null>(null);

  // Update Deck Modal
  showUpdateDeckForm = signal(false);
  deckForm: FormGroup;
  updatingDeck = signal(false);
  updateDeckError = signal<string | null>(null);

  assigningWord = signal(false);

  // Context Menu
  activeContextMenu = signal<number | null>(null);
  activeChapterContextMenu = signal<number | null>(null);

  // Chapter Assignment Modal
  showChapterModal = signal(false);
  selectedWord = signal<WordWithTranslations | null>(null);
  availableChapters = signal<ChapterResponseDto[]>([]);
  wordChapters = signal<number[]>([]);
  loadingChapters = signal(false);
  assigningChapter = signal(false);

  // Delete Deck Modal
  showDeleteDeckModal = signal(false);
  deletingDeck = signal(false);


  // Delete Word Modal
  showDeleteWordModal = signal(false);
  selectedWordForDeletion = signal<WordWithTranslations | null>(null);
  deletingWord = signal(false);

  // Review Card
  dueWordsCount = signal<number>(0);
  loadingReviewData = signal(false);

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

  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfiguration,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly fb: FormBuilder
  ) {
    this.chapterForm = this.fb.group({
      title: ['', [Validators.required, Validators.minLength(1), Validators.maxLength(255)]],
      orderIndex: [1, [Validators.required, Validators.min(0)]]
    });

    this.wordForm = this.fb.group({
      baseForm: ['', [Validators.required, Validators.minLength(1), Validators.maxLength(255)]],
      scriptForm: ['', [Validators.maxLength(255)]],
      transliteration: ['', [Validators.maxLength(255)]],
      partOfSpeech: [''],
      context: ['', [Validators.maxLength(500)]],
      notes: ['', [Validators.maxLength(1000)]],
      translations: this.fb.array([this.createTranslationControl()])
    });

    this.deckForm = this.fb.group({
      title: ['', [Validators.required, Validators.minLength(1), Validators.maxLength(255)]],
      description: ['', [Validators.maxLength(1000)]],
      language: ['', [Validators.required]],
      isShared: [false]
    });
  }

  get isDragDisabled(): boolean {
    return this.assigningWord() || !this.canEdit();
  }

  get translations(): FormArray {
    return this.wordForm.get('translations') as FormArray;
  }

  ngOnInit() {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) {
        this.deckId = +id;
        this.loadDeckDetails();
      }
    });

    // Close context menus when clicking outside
    document.addEventListener('click', () => {
      this.activeContextMenu.set(null);
      this.activeChapterContextMenu.set(null);
      this.showSettingsMenu.set(false);
    });
  }

  async loadDeckDetails() {
    if (!this.deckId) return;

    try {
      this.loading.set(true);
      this.error.set(null);

      // Load deck, chapters, unassigned words, and user permission in parallel
      const [deckResponse, chaptersResponse, unassignedWordsResponse, permissionResponse] = await Promise.all([
        lastValueFrom(
          getById1(this.http, this.apiConfig.rootUrl, {'deck-id': this.deckId})
        ),
        lastValueFrom(
          findChaptersByDeck(this.http, this.apiConfig.rootUrl, {'deck-id': this.deckId})
        ),
        lastValueFrom(
          findUnassignedWordsByDeck(this.http, this.apiConfig.rootUrl, {'deck-id': this.deckId})
        ),
        lastValueFrom(
          getMyPermissionForDeck(this.http, this.apiConfig.rootUrl, {'deck-id': this.deckId})
        )
      ]);

      this.deck.set(deckResponse.body);
      this.chapters.set((chaptersResponse.body as any) || []);
      this.userPermission.set(permissionResponse.body || null);


      const words = Array.isArray((unassignedWordsResponse.body as any)) ? (unassignedWordsResponse.body as any) : [];

      // Load translations for each word
      const wordsWithTranslations = await Promise.all(
        words.map(async (word: WordResponseDto) => {
          if (word.id) {
            try {
              const translationsResponse = await lastValueFrom(
                getAllTranslationsByWordId(this.http, this.apiConfig.rootUrl, {'word-id': word.id})
              );
              // Extract translation strings from response objects
              const translationObjects = Array.isArray(translationsResponse.body) ? translationsResponse.body as WordTranslationResponse[] : [];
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

      this.unassignedWords.set(wordsWithTranslations);

      // Don't automatically load review data to avoid 404 errors
      // The buttons will work regardless of the count display

    } catch (err: any) {
      console.error('Error loading deck details:', err);
      this.error.set('Deck details could not be loaded. Please try again later.');
    } finally {
      this.loading.set(false);
    }
  }


  async loadReviewData() {
    if (!this.deckId) return;

    this.loadingReviewData.set(true);

    // Use the due-count endpoint to get the exact count
    getDueWordsCount(this.http, this.apiConfig.rootUrl)
      .subscribe({
        next: (response) => {
          this.dueWordsCount.set(response.body?.count || 0);
          this.loadingReviewData.set(false);
        },
        error: (err) => {
          console.error('Error loading review count:', err);
          this.dueWordsCount.set(0);
          this.loadingReviewData.set(false);
        }
      });
  }

  startReview() {
    if (!this.deckId) return;

    // TODO: Navigate to review page when implemented
    // For now, show alert with the endpoint that would be called
    alert(`Review mode for deck ${this.deckId}\nEndpoint: GET /word-progress/deck/${this.deckId}/next-review`);
    console.log('Review endpoint:', `GET /word-progress/deck/${this.deckId}/next-review`);
  }

  startLearning() {
    if (!this.deckId) return;

    // TODO: Navigate to learning page when implemented
    // For now, show alert with the endpoint that would be called
    alert(`Learn mode for deck ${this.deckId}\nEndpoint: GET /word-progress/deck/${this.deckId}/new`);
    console.log('Learn endpoint:', `GET /word-progress/deck/${this.deckId}/new`);
  }

  startPractice() {
    if (!this.deckId) return;

    // TODO: Navigate to practice page when implemented
    // For now, show alert with the endpoint that would be called
    alert(`Practice mode for deck ${this.deckId}\nEndpoint: GET /word-progress/deck/${this.deckId}/practice`);
    console.log('Practice endpoint:', `GET /word-progress/deck/${this.deckId}/practice`);
  }

  openChapter(chapterId: number | undefined) {
    if (chapterId && this.deckId) {
      this.router.navigate(['/deck', this.deckId, 'chapter', chapterId]);
    }
  }

  openWord(wordId: number | undefined) {
    if (wordId && this.deckId) {
      this.router.navigate(['/deck', this.deckId, 'word', wordId]);
    }
  }

  openSettings(event: Event) {
    event.stopPropagation();
    this.showSettingsMenu.set(!this.showSettingsMenu());
  }

  updateDeck() {
    this.showSettingsMenu.set(false);
    if (!this.deck()) return;

    // Populate form with current deck data
    this.deckForm.patchValue({
      title: this.deck()?.title || '',
      description: this.deck()?.description || '',
      language: this.deck()?.language || '',
      isShared: this.deck()?.isShared || false
    });

    this.updateDeckError.set(null);
    this.showUpdateDeckForm.set(true);
  }

  deleteDeck() {
    this.showSettingsMenu.set(false);
    this.showDeleteDeckModal.set(true);
  }

  closeDeleteDeckModal() {
    this.showDeleteDeckModal.set(false);
  }

  async confirmDeleteDeck() {
    if (!this.deckId) return;

    try {
      this.deletingDeck.set(true);
      await lastValueFrom(
        deleteDeck(this.http, this.apiConfig.rootUrl, {'deck-id': this.deckId})
      );
      this.showDeleteDeckModal.set(false);
      // Navigate back to dashboard after successful deletion
      this.router.navigate(['/dashboard']);
    } catch (err) {
      console.error('Error deleting deck:', err);
      alert('Error deleting deck. Please try again.');
    } finally {
      this.deletingDeck.set(false);
    }
  }

  async toggleDeckVisibility() {
    this.showSettingsMenu.set(false);
    // TODO: Implement toggle deck visibility (shared/private)
    console.log('Toggle deck visibility:', this.deckId);
  }

  addChapter() {
    if (this.deckId) {
      // Set default orderIndex to next available position
      const nextOrder = this.chapters().length + 1;
      this.chapterForm.patchValue({
        title: '',
        orderIndex: nextOrder
      });
      this.chapterError.set(null);
      this.showChapterForm.set(true);
    }
  }

  closeChapterForm() {
    this.showChapterForm.set(false);
    this.chapterError.set(null);
    this.chapterForm.reset({
      title: '',
      orderIndex: 1
    });
  }

  isTitleDuplicate(): boolean {
    const title = this.chapterForm.get('title')?.value?.trim();
    if (!title) return false;

    return this.chapters().some(chapter =>
      chapter.title?.toLowerCase() === title.toLowerCase()
    );
  }

  isOrderIndexDuplicate(): boolean {
    const orderIndex = this.chapterForm.get('orderIndex')?.value;
    if (orderIndex === null || orderIndex === undefined) return false;

    return this.chapters().some(chapter =>
      chapter.orderIndex === orderIndex
    );
  }

  async saveChapter() {
    if (this.chapterForm.invalid || !this.deckId) {
      return;
    }

    // Client-side validation for duplicates
    if (this.isTitleDuplicate()) {
      this.chapterError.set('A chapter with this title already exists in this deck');
      return;
    }

    if (this.isOrderIndexDuplicate()) {
      this.chapterError.set('A chapter with this order index already exists in this deck');
      return;
    }

    try {
      this.savingChapter.set(true);
      this.chapterError.set(null);

      const chapterData = {
        title: this.chapterForm.value.title.trim(),
        orderIndex: this.chapterForm.value.orderIndex,
        deckId: this.deckId
      };

      await lastValueFrom(
        createChapter(this.http, this.apiConfig.rootUrl, {
          body: chapterData
        })
      );

      // Reload chapters after successful creation
      await this.loadDeckDetails();

      // Close form and reset
      this.closeChapterForm();

    } catch (err: any) {
      console.error('Error creating chapter:', err);

      // Handle specific error messages from backend
      if (err.error?.error) {
        this.chapterError.set(err.error.error);
      } else if (err.error?.message) {
        this.chapterError.set(err.error.message);
      } else {
        this.chapterError.set('Chapter could not be created. Please try again.');
      }
    } finally {
      this.savingChapter.set(false);
    }
  }

  addWord() {
    if (this.deckId) {
      this.wordForm.reset({
        baseForm: '',
        scriptForm: '',
        transliteration: '',
        partOfSpeech: '',
        context: '',
        notes: ''
      });
      // Reset translations array to have one empty field
      this.translations.clear();
      this.translations.push(this.createTranslationControl());
      this.wordError.set(null);
      this.showWordForm.set(true);
    }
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

  closeWordForm() {
    this.showWordForm.set(false);
    this.wordError.set(null);
    this.wordForm.reset();
    this.translations.clear();
    this.translations.push(this.createTranslationControl());
  }

  async saveWord() {
    if (this.wordForm.invalid || !this.deckId) {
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
      this.savingWord.set(true);
      this.wordError.set(null);

      // Filter out empty translations and trim them
      const translationsArray = this.translations.value
        .map((t: string) => t.trim())
        .filter((t: string) => t.length > 0);

      if (translationsArray.length === 0) {
        this.wordError.set('At least one translation is required');
        this.savingWord.set(false);
        return;
      }

      const wordData = {
        baseForm: this.wordForm.value.baseForm.trim(),
        scriptForm: this.wordForm.value.scriptForm?.trim() || undefined,
        transliteration: this.wordForm.value.transliteration?.trim() || undefined,
        partOfSpeech: this.wordForm.value.partOfSpeech || undefined,
        context: this.wordForm.value.context?.trim() || undefined,
        notes: this.wordForm.value.notes?.trim() || undefined,
        translations: translationsArray,
        deckId: this.deckId
      };

      await lastValueFrom(
        createWord(this.http, this.apiConfig.rootUrl, {
          body: wordData
        })
      );

      // Reload unassigned words after successful creation
      await this.loadDeckDetails();

      // Close form and reset
      this.closeWordForm();

    } catch (err: any) {
      console.error('Error creating word:', err);

      // Handle specific error messages from backend
      if (err.error?.error) {
        this.wordError.set(err.error.error);
      } else if (err.error?.message) {
        this.wordError.set(err.error.message);
      } else {
        this.wordError.set('Word could not be created. Please try again.');
      }
    } finally {
      this.savingWord.set(false);
    }
  }

  async onWordDroppedOnChapter(event: CdkDragDrop<ChapterResponseDto, any, WordWithTranslations>) {
    // Wenn das Item aus der gleichen Liste kommt, ignorieren
    if (event.previousContainer === event.container) {
      return;
    }

    const word = event.item.data as WordWithTranslations;
    const chapter = event.container.data as ChapterResponseDto;

    if (!word.id || !chapter.id) {
      console.error('Word or chapter ID is missing');
      return;
    }

    try {
      this.assigningWord.set(true);

      await lastValueFrom(
        addWordToChapter(this.http, this.apiConfig.rootUrl, {
          body: {
            wordId: word.id,
            chapterId: chapter.id
          }
        })
      );


      // Reload deck details to refresh the lists
      await this.loadDeckDetails();

    } catch (err: any) {
      console.error('Error assigning word to chapter:', err);
      this.error.set('Word could not be assigned to chapter. Please try again.');
    } finally {
      this.assigningWord.set(false);
    }
  }

  getChapterDropListIds(): string[] {
    return this.chapters().map((_, index) => `chapter-list-${index}`);
  }

  canDropWord = (drag: any, drop: any): boolean => {
    return !this.assigningWord();
  };

  goBack() {
    this.router.navigate(['/dashboard']);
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
    const word = this.unassignedWords().find(w => w.id === wordId);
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

      // Reload deck details after successful update
      await this.loadDeckDetails();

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
      // Reload deck details to update the word list
      await this.loadDeckDetails();
    } catch (err) {
      console.error('Error deleting word:', err);
      alert('Error deleting word. Please try again.');
    } finally {
      this.deletingWord.set(false);
    }
  }


  async showChapterAssignment(word: WordWithTranslations) {
    this.activeContextMenu.set(null);
    this.selectedWord.set(word);
    this.showChapterModal.set(true);

    if (!this.deckId || !word.id) return;

    try {
      this.loadingChapters.set(true);

      // Use already loaded chapters
      this.availableChapters.set(this.chapters());

      // Load chapters this word is already assigned to
      const chaptersResponse = await lastValueFrom(
        getChaptersByWord(this.http, this.apiConfig.rootUrl, {'word-id': word.id})
      );
      const assignedChapters = Array.isArray(chaptersResponse.body)
        ? chaptersResponse.body as ChapterResponseDto[]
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

        // Reload deck details to update the unassigned words list
        await this.loadDeckDetails();
      } else {
        // Remove word from chapter
        await lastValueFrom(
          removeWordFromChapter(this.http, this.apiConfig.rootUrl, {
            'chapter-id': chapterId,
            'word-id': wordId
          })
        );
        this.wordChapters.set(this.wordChapters().filter(id => id !== chapterId));

        // Reload deck details to update the unassigned words list
        await this.loadDeckDetails();
      }

    } catch (err) {
      console.error('Error toggling chapter assignment:', err);
      // Revert checkbox state on error
      event.target.checked = !isChecked;
    } finally {
      this.assigningChapter.set(false);
    }
  }

  closeUpdateDeckForm() {
    this.showUpdateDeckForm.set(false);
    this.updateDeckError.set(null);
    this.deckForm.reset();
  }

  async updateDeckSubmit() {
    if (this.deckForm.invalid || !this.deckId) {
      // Mark all fields as touched to show validation errors
      for (const key of Object.keys(this.deckForm.controls)) {
        this.deckForm.get(key)?.markAsTouched();
      }
      return;
    }

    try {
      this.updatingDeck.set(true);
      this.updateDeckError.set(null);

      const deckData = {
        title: this.deckForm.value.title.trim(),
        description: this.deckForm.value.description?.trim() || undefined,
        language: this.deckForm.value.language,
        isShared: this.deckForm.value.isShared
      };

      await lastValueFrom(
        updateDeck(this.http, this.apiConfig.rootUrl, {
          'deck-id': this.deckId,
          body: deckData
        })
      );

      // Reload deck details after successful update
      await this.loadDeckDetails();

      // Close form
      this.closeUpdateDeckForm();

    } catch (err: any) {
      console.error('Error updating deck:', err);

      if (err.error?.error) {
        this.updateDeckError.set(err.error.error);
      } else if (err.error?.message) {
        this.updateDeckError.set(err.error.message);
      } else {
        this.updateDeckError.set('Deck could not be updated. Please try again.');
      }
    } finally {
      this.updatingDeck.set(false);
    }
  }

  editChapter(chapter: ChapterResponseDto) {
    this.activeChapterContextMenu.set(null);
    this.selectedChapterForUpdate.set(chapter);

    // Populate form with current chapter data
    this.chapterForm.patchValue({
      title: chapter.title || '',
      orderIndex: chapter.orderIndex || 1
    });

    this.updateChapterError.set(null);
    this.showUpdateChapterForm.set(true);
  }

  toggleChapterContextMenu(event: Event, chapterId: number) {
    event.stopPropagation();
    if (this.activeChapterContextMenu() === chapterId) {
      this.activeChapterContextMenu.set(null);
    } else {
      this.activeChapterContextMenu.set(chapterId);
    }
  }

  deleteChapter(chapter: ChapterResponseDto) {
    this.activeChapterContextMenu.set(null);
    // TODO: Implement delete chapter
    console.log('Delete chapter:', chapter.id);
  }

  closeUpdateChapterForm() {
    this.showUpdateChapterForm.set(false);
    this.updateChapterError.set(null);
    this.selectedChapterForUpdate.set(null);
    this.chapterForm.reset();
  }

  async updateChapterSubmit() {
    if (this.chapterForm.invalid || !this.selectedChapterForUpdate()?.id) {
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
          'chapter-id': this.selectedChapterForUpdate()!.id!,
          body: chapterData
        })
      );

      // Reload deck details after successful update
      await this.loadDeckDetails();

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

  /**
   * Check if the user has editor or owner permission for this deck
   */
  canEdit(): boolean {
    const permission = this.userPermission();
    return permission === 'EDITOR' || permission === 'OWNER';
  }
}
