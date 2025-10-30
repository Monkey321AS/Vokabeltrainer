import {Routes} from '@angular/router';
import {DashboardComponent} from './pages/dashboard/dashboard.component';
import {CreateDeckComponent} from './pages/create-deck/create-deck.component';
import {DeckDetailComponent} from './pages/deck-detail/deck-detail.component';
import {ChapterViewComponent} from './pages/chapter-view/chapter-view.component';
import {WordViewComponent} from './pages/word-view/word-view.component';
import {authGuard} from './guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [authGuard]
  },
  {
    path: 'deck/new',
    component: CreateDeckComponent,
    canActivate: [authGuard]
  },
  {
    path: 'deck/:deckId/chapter/:chapterId/word/:wordId',
    component: WordViewComponent,
    canActivate: [authGuard]
  },
  {
    path: 'deck/:deckId/chapter/:chapterId',
    component: ChapterViewComponent,
    canActivate: [authGuard]
  },
  {
    path: 'deck/:deckId/word/:wordId',
    component: WordViewComponent,
    canActivate: [authGuard]
  },
  {
    path: 'deck/:id',
    component: DeckDetailComponent,
    canActivate: [authGuard]
  }
];
