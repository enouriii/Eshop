import { Component, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { Role } from '../../models/auth.model';
import { AuthService } from '../../services/auth.service';
import { CartService } from '../../services/cart.service';

const LIBELLES_ROLE: Record<Role, string> = {
  CLIENT: 'Client',
  ADMIN: 'Administrateur',
  LIVREUR: 'Livreur',
};

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar {
  protected readonly auth = inject(AuthService);
  protected readonly cart = inject(CartService);
  private readonly router = inject(Router);

  menuOuvert = signal(false);

  // Visiteurs et clients peuvent acheter ; administrateur et livreur n'ont ni panier ni recherche
  peutAcheter = computed(() => !this.auth.estAdmin() && !this.auth.estLivreur());
  nombreArticles = computed(() =>
    this.cart.lignes().reduce((total, ligne) => total + ligne.quantite, 0),
  );

  nomAffiche = computed(
    () => this.auth.utilisateur()?.prenom ?? this.auth.claims()?.sub ?? '',
  );
  libelleRole = computed(() => {
    const role = this.auth.role();
    return role ? LIBELLES_ROLE[role] : '';
  });

  basculerMenu() {
    this.menuOuvert.update((ouvert) => !ouvert);
  }

  fermerMenu() {
    this.menuOuvert.set(false);
  }

  rechercher(evenement: Event, champ: HTMLInputElement) {
    evenement.preventDefault();
    const q = champ.value.trim();
    this.fermerMenu();
    this.router.navigate(['/produits'], { queryParams: q ? { q } : {} });
    champ.value = '';
  }

  deconnecter() {
    this.fermerMenu();
    this.auth.deconnecter();
  }
}