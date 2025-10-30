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
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {createChapter} from '../../services/fn/chapter/create-chapter';

@Component({
  selector: 'app-deck-detail',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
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

  showChapterForm = signal(false);
  chapterForm: FormGroup;
  savingChapter = signal(false);
  chapterError = signal<string | null>(null);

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
      // TODO: Navigate to create word page or open modal
      console.log('Add word to deck:', this.deckId);
    }
  }

  goBack() {
    this.router.navigate(['/dashboard']);
  }
}
