import {Component, Input, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {Router} from '@angular/router';
import {KeycloakService} from '../../services/keycloak/keycloak-service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.scss'
})
export class NavbarComponent implements OnInit {
  @Input() title: string = 'Vocab-Trainer';

  showMenu = signal(false);

  constructor(
    private readonly keycloakService: KeycloakService,
    private readonly router: Router
  ) {
  }

  get userName(): string {
    const profile = this.keycloakService.userProfile;
    if (profile?.firstName && profile?.lastName) {
      return `${profile.firstName} ${profile.lastName}`;
    }
    return profile?.username || 'User';
  }

  ngOnInit() {
    // Close menu when clicking outside
    document.addEventListener('click', () => {
      this.showMenu.set(false);
    });
  }

  toggleMenu(event: Event) {
    event.stopPropagation();
    this.showMenu.set(!this.showMenu());
  }

  closeMenu() {
    this.showMenu.set(false);
  }

  goToProfile() {
    this.closeMenu();
    this.router.navigate(['/profile']);
  }

  logout() {
    this.closeMenu();
    this.keycloakService.logout();
  }
}

