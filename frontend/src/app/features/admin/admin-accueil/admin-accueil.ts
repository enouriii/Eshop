import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { API_URL } from '../../../core/config/api.config';
import { Utilisateur } from '../../../core/models/auth.model';

@Component({
  selector: 'app-admin-accueil',
  template: `
    <h1 class="h3">Administration</h1>
    <p class="text-body-secondary">Espace réservé aux administrateurs (page provisoire).</p>

    <button type="button" class="btn btn-outline-primary" (click)="verifier()">
      Vérifier ma session auprès du serveur
    </button>

    @if (resultat()) {
      <pre class="mt-3 mb-0">{{ resultat() }}</pre>
    }
  `,
})
export class AdminAccueil {
  private readonly http = inject(HttpClient);
  resultat = signal('');

  verifier() {
    this.http.get<Utilisateur>(`${API_URL}/auth/me`).subscribe({
      next: (utilisateur) => this.resultat.set(JSON.stringify(utilisateur, null, 2)),
      error: (e) => this.resultat.set(`Erreur ${e.status}`),
    });
  }
}