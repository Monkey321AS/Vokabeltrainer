import {Component, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {KeycloakService} from '../../services/keycloak/keycloak-service';
import {NavbarComponent} from '../../components/navbar/navbar.component';
import {Router} from '@angular/router';

@Component({
  selector: 'app-user-profile',
  standalone: true,
  imports: [CommonModule, NavbarComponent],
  templateUrl: './user-profile.component.html',
  styleUrl: './user-profile.component.scss'
})
export class UserProfileComponent implements OnInit {
  username = signal<string>('');
  email = signal<string>('');
  firstName = signal<string>('');
  lastName = signal<string>('');
  userId = signal<string>('');

  constructor(
    private readonly keycloakService: KeycloakService,
    private readonly router: Router
  ) {
  }

  get fullName(): string {
    const first = this.firstName();
    const last = this.lastName();
    if (first && last) {
      return `${first} ${last}`;
    }
    return first || last || this.username();
  }

  ngOnInit() {
    const profile = this.keycloakService.userProfile;
    if (profile) {
      this.username.set(profile.username || '');
      this.email.set(profile.email || '');
      this.firstName.set(profile.firstName || '');
      this.lastName.set(profile.lastName || '');
      this.userId.set(profile.id || '');
    }
  }

  goBack() {
    this.router.navigate(['/dashboard']);
  }
}

