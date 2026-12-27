import { HttpClient } from '@angular/common/http';
import { Injectable, effect, inject, signal, untracked } from '@angular/core';
import { API_URL } from '../config/api.config';
import { Produit } from '../models/produit.model';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class FavoriService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  readonly favoris = signal<Produit[]>([]);
  readonly erreur = signal('');

  constructor() {
    // Recharge à la connexion, vide à la déconnexion
    effect(() => {
      const client = this.auth.estClient();
      untracked(() => (client ? this.charger() : this.favoris.set([])));
    });
  }

  estFavori(id: number): boolean {
    return this.favoris().some((p) => p.id === id);
  }

  basculer(id: number): void {
    const url = `${API_URL}/favoris/${id}`;
    const appel = this.estFavori(id) ? this.http.delete(url) : this.http.put(url, null);
    this.erreur.set('');
    appel.subscribe({ next: () => this.charger(), error: () => this.erreur.set('L’opération a échoué.') });
  }

  private charger(): void {
    this.http.get<Produit[]>(`${API_URL}/favoris`).subscribe({
      next: (liste) => this.favoris.set(liste),
      error: () => this.erreur.set('Impossible de charger les favoris.'),
    });
  }
}
