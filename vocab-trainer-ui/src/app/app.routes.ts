import {Routes} from '@angular/router';
import {DashboardComponent} from './pages/dashboard/dashboard.component';
import {CreateDeckComponent} from './pages/create-deck/create-deck.component';
import {DeckDetailComponent} from './pages/deck-detail/deck-detail.component';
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
    path: 'deck/:id',
    component: DeckDetailComponent,
    canActivate: [authGuard]
  }
];
