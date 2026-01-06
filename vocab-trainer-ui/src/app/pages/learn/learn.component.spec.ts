import {provideZonelessChangeDetection} from '@angular/core';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {provideRouter} from '@angular/router';
import {provideHttpClient} from '@angular/common/http';
import {LearnComponent} from './learn.component';

// Minimal regression test: the "Prüfen" button must be visible when a question is present
// and the user hasn't submitted yet.
describe('LearnComponent', () => {
  let fixture: ComponentFixture<LearnComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LearnComponent],
      providers: [
        provideZonelessChangeDetection(),
        provideHttpClient(),
        provideRouter([])
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LearnComponent);
  });

  it('should render the "Prüfen" button when a question is loaded and not submitted', () => {
    const component = fixture.componentInstance;

    component.loading.set(false);
    component.error.set(null);
    component.submitted.set(false);
    component.currentQuestion.set({
      wordId: 1,
      queryProperty: 'GERMAN',
      queryValue: 'Hund',
      translationCount: 1
    } as any);
    component.userAnswers = [''];

    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const btn = compiled.querySelector('button.btn-check');

    expect(btn).toBeTruthy();
    expect(btn?.textContent).toContain('Prüfen');
  });
});

