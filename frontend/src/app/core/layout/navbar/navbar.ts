import { Component, signal } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar {
  menuOuvert = signal(false);

  basculerMenu() {
    this.menuOuvert.update((ouvert) => !ouvert);
  }

  fermerMenu() {
    this.menuOuvert.set(false);
  }
}
