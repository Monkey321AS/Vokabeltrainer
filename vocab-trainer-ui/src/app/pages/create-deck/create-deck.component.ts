import {Component, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {Router} from '@angular/router';
import {FormsModule} from '@angular/forms';
import {HttpClient} from '@angular/common/http';
import {ApiConfiguration} from '../../services/api-configuration';
import {DeckRequestDto} from '../../services/models';
import {NavbarComponent} from '../../components/navbar/navbar.component';

@Component({
  selector: 'app-create-deck',
  standalone: true,
  imports: [CommonModule, FormsModule, NavbarComponent],
  templateUrl: './create-deck.component.html',
  styleUrl: './create-deck.component.scss'
})
export class CreateDeckComponent {
  // Form fields
  title = signal('');
  language = signal('');
  description = signal('');
  isShared = signal(false);

  // Status signals
  loading = signal(false);
  error = signal<string | null>(null);

  // Popular languages with correct ISO 639-3 codes (matching backend)
  popularLanguages = [
    {code: 'eng', name: 'English'},
    {code: 'deu', name: 'German'},
    {code: 'spa', name: 'Spanish'},
    {code: 'fra', name: 'French'},
    {code: 'ita', name: 'Italian'},
    {code: 'por', name: 'Portuguese'},
    {code: 'rus', name: 'Russian'},
    {code: 'jpn', name: 'Japanese'},
    {code: 'cmn', name: 'Chinese'},
    {code: 'ara', name: 'Arabic'}
  ];

  constructor(
    private http: HttpClient,
    private apiConfig: ApiConfiguration,
    private router: Router
  ) {
  }

  async onSubmit() {
    // Validation
    if (!this.title().trim()) {
      this.error.set('Please enter a title.');
      return;
    }

    if (!this.language()) {
      this.error.set('Please select a language.');
      return;
    }

    try {
      this.loading.set(true);
      this.error.set(null);

      const deckData: DeckRequestDto = {
        title: this.title().trim(),
        language: this.language(),
        description: this.description().trim() || undefined,
        isShared: this.isShared()
      };

      await this.http.post<any>(
        `${this.apiConfig.rootUrl}/deck`,
        deckData
      ).toPromise();

      // Navigate back to dashboard
      this.router.navigate(['/dashboard']);
    } catch (err: any) {
      console.error('Error creating deck:', err);
      this.error.set('The deck could not be created. Please try again later.');
    } finally {
      this.loading.set(false);
    }
  }

  cancel() {
    this.router.navigate(['/dashboard']);
  }
}
