import {Component, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {HttpClient} from '@angular/common/http';
import {ApiConfiguration} from '../../services/api-configuration';
import {ReviewAnswerRequestDto, ReviewAnswerResponseDto, ReviewQuestionDto} from '../../services/models';
import {lastValueFrom} from 'rxjs';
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

  // After submitting
  submitted = signal(false);
  checking = signal(false);
  result = signal<ReviewAnswerResponseDto | null>(null);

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
    this.userAnswers = [];

    try {
      let observable;

      switch (this.mode) {
        case 'review':
          observable = getNextDueWordFromDeck(this.http, this.apiConfig.rootUrl, {
            'deck-id': this.deckId
          });
          break;
        case 'new':
          observable = getNextNewWordFromDeck(this.http, this.apiConfig.rootUrl, {
            'deck-id': this.deckId
          });
          break;
        case 'practice':
          observable = getNextWordForPractice(this.http, this.apiConfig.rootUrl, {
            'deck-id': this.deckId
          });
          break;
      }

      const response = await lastValueFrom(observable);
      const question = response.body;

      if (!question) {
        this.error.set('No question returned by server');
        return;
      }

      this.currentQuestion.set(question);
      // Initialize empty answers based on translation count
      const count = question.translationCount || 1;
      this.userAnswers = new Array(count).fill('');
    } catch (err: any) {
      console.error('Error loading next word:', err);
      if (err.status === 404) {
        // No more words available, redirect back to deck
        this.router.navigate(['/deck', this.deckId]);
      } else {
        this.error.set(err.error?.message || 'Failed to load next word');
      }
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

  trackByIndex(index: number): number {
    return index;
  }
}

