import {Component, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {HttpClient} from '@angular/common/http';
import {ApiConfiguration} from '../../services/api-configuration';
import {ReviewAnswerRequestDto, ReviewAnswerResponseDto, ReviewQuestionDto} from '../../services/models';
import {catchError, lastValueFrom, of} from 'rxjs';
import {getNextDueWordFromDeck} from '../../services/fn/word-progress/get-next-due-word-from-deck';
import {getNextNewWordFromDeck} from '../../services/fn/word-progress/get-next-new-word-from-deck';
import {getNextWordForPractice} from '../../services/fn/word-progress/get-next-word-for-practice';
import {submitReviewAnswer} from '../../services/fn/word-progress/submit-review-answer';
import {submitPracticeAnswer} from '../../services/fn/word-progress/submit-practice-answer';

type LearnMode = 'review' | 'new' | 'practice';

@Component({
  selector: 'app-learn',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './learn.component.html',
  styleUrl: './learn.component.scss'
})
export class LearnComponent implements OnInit {
  deckId: number | null = null;
  mode: LearnMode = 'review';

  currentQuestion = signal<ReviewQuestionDto | null>(null);
  userAnswers: string[] = [];
  loading = signal(true);
  error = signal<string | null>(null);
  completed = signal(false);

  // After submitting
  submitted = signal(false);
  checking = signal(false);
  result = signal<ReviewAnswerResponseDto | null>(null);

  // Track seen words in practice mode to avoid repetition
  seenWordIds: number[] = [];
  totalWordsCount = signal<number>(0);
  currentWordIndex = signal<number>(0);

  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfiguration,
    private readonly route: ActivatedRoute,
    private readonly router: Router
  ) {
  }

  ngOnInit() {
    this.route.params.subscribe(params => {
      this.deckId = +params['deckId'];
      this.mode = params['mode'] as LearnMode;
      // Reset seen words when starting a new session
      this.seenWordIds = [];
      this.loadNextWord();
    });
  }

  async loadNextWord() {
    if (!this.deckId) return;

    // Reset UI state before fetching a new question
    this.loading.set(true);
    this.error.set(null);
    this.submitted.set(false);
    this.checking.set(false);
    this.result.set(null);
    this.currentQuestion.set(null);
    this.completed.set(false);
    this.userAnswers = [];

    try {
      let observable;

      switch (this.mode) {
        case 'review':
          observable = getNextDueWordFromDeck(this.http, this.apiConfig.rootUrl, {
            'deck-id': this.deckId
          }).pipe(
            catchError(err => {
              if (err.status === 404) {
                // Return null response for 404 to handle gracefully
                return of({body: null, status: 404} as any);
              }
              throw err;
            })
          );
          break;
        case 'new':
          observable = getNextNewWordFromDeck(this.http, this.apiConfig.rootUrl, {
            'deck-id': this.deckId
          }).pipe(
            catchError(err => {
              if (err.status === 404) {
                return of({body: null, status: 404} as any);
              }
              throw err;
            })
          );
          break;
        case 'practice':
          observable = getNextWordForPractice(this.http, this.apiConfig.rootUrl, {
            'deck-id': this.deckId,
            body: {
              excludeWordIds: this.seenWordIds
            }
          }).pipe(
            catchError(err => {
              if (err.status === 404) {
                return of({body: null, status: 404} as any);
              }
              throw err;
            })
          );
          break;
      }

      const response = await lastValueFrom(observable);

      // Check if this is a 404 response (no more words)
      if (response.status === 404 || !response.body) {
        // No more words available - show completion message
        this.loading.set(false);
        this.error.set(null);
        this.completed.set(true);

        // Redirect back to deck after showing completion message
        setTimeout(() => {
          this.router.navigate(['/deck', this.deckId]);
        }, 2000);

        return;
      }

      const question = response.body;

      this.currentQuestion.set(question);
      // Add current word to seen list if in practice mode
      if (this.mode === 'practice' && question.wordId) {
        this.seenWordIds.push(question.wordId);
        this.currentWordIndex.set(this.seenWordIds.length);
      }
      // Initialize empty answers based on translation count
      const count = question.translationCount || 1;
      this.userAnswers = new Array(count).fill('');
    } catch (err: any) {
      // Only log non-404 errors
      console.error('Error loading next word:', err);
      this.error.set(err.error?.message || 'Failed to load next word');
    } finally {
      this.loading.set(false);
    }
  }

  async submitAnswers() {
    const question = this.currentQuestion();
    if (!question?.wordId || !question?.queryProperty) return;

    this.checking.set(true);
    this.error.set(null);

    try {
      const request: ReviewAnswerRequestDto = {
        wordId: question.wordId,
        queryProperty: question.queryProperty,
        answers: this.userAnswers
      };

      let observable;

      if (this.mode === 'practice') {
        observable = submitPracticeAnswer(this.http, this.apiConfig.rootUrl, {
          body: request
        });
      } else {
        observable = submitReviewAnswer(this.http, this.apiConfig.rootUrl, {
          body: request
        });
      }

      const response = await lastValueFrom(observable);
      this.result.set(response.body);
      this.submitted.set(true);
    } catch (err: any) {
      console.error('Error submitting answer:', err);
      this.error.set(err.error?.message || 'Failed to submit answer');
    } finally {
      this.checking.set(false);
    }
  }

  nextWord() {
    this.loadNextWord();
  }

  goBack() {
    if (this.deckId) {
      this.router.navigate(['/deck', this.deckId]);
    } else {
      this.router.navigate(['/dashboard']);
    }
  }

  isAnswerCorrect(index: number): boolean {
    const results = this.result()?.results;
    return results?.[index]?.correct || false;
  }

  getCorrectAnswer(index: number): string {
    const results = this.result()?.results;
    return results?.[index]?.correctAnswer || '';
  }

  getModeTitle(): string {
    switch (this.mode) {
      case 'review':
        return 'Review Words';
      case 'new':
        return 'Learn New Words';
      case 'practice':
        return 'Practice';
      default:
        return 'Learn';
    }
  }

  getCompletionMessage(): string {
    switch (this.mode) {
      case 'review':
        return 'Great job! No more words due for review.';
      case 'new':
        return 'Excellent! You\'ve learned all new words in this deck.';
      case 'practice':
        return `Amazing! You've practiced all ${this.currentWordIndex()} words.`;
      default:
        return 'Session complete!';
    }
  }

  trackByIndex(index: number): number {
    return index;
  }
}

