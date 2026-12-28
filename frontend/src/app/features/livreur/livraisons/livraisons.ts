import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { API_URL } from '../../../core/config/api.config';
import { StatutPipe } from '../../../shared/statut.pipe';

@Component({
  selector: 'app-livraisons',
  imports: [StatutPipe],
  template: `
    <div class="container py-4">
      <h1 class="h3">Mes livraisons</h1>
      <button class="btn btn-sm btn-outline-secondary mb-3" (click)="charger()">Actualiser</button>
      @if (erreur()) { <div class="alert alert-danger">{{ erreur() }}</div> }

      <h2 class="h5">À prendre en charge</h2>
      <ul class="list-group mb-4">
        @for (c of disponibles(); track c.commandeId) {
          <li class="list-group-item">
            Commande {{ c.commandeId }} : {{ c.adresse.rue }}, {{ c.adresse.ville }}
            <button class="btn btn-sm btn-primary ms-2" [disabled]="envoi()"
                    (click)="agir('commandes/' + c.commandeId)">Prendre en charge</button>
          </li>
        } @empty { <li class="list-group-item">Aucune commande disponible.</li> }
      </ul>

      <h2 class="h5">Mes livraisons</h2>
      <ul class="list-group">
        @for (l of miennes(); track l.id) {
          <li class="list-group-item">
            <strong>Commande {{ l.commandeId }}</strong> :
            {{ l.statutCommande === 'ANNULEE' ? 'Annulée' : (l.statut | statut) }}<br />
            {{ l.client }}, {{ l.telephone }}<br />
            {{ l.adresse.rue }}, {{ l.adresse.codePostal }} {{ l.adresse.ville }}
            @if (l.statut === 'AFFECTEE' && l.statutCommande === 'PAYEE') {
              <button class="btn btn-sm btn-warning d-block mt-2" [disabled]="envoi()"
                      (click)="agir(l.id + '/expedition')">Marquer expédiée</button>
            }
            @if (l.statut === 'EXPEDIEE') {
              <button class="btn btn-sm btn-success d-block mt-2" [disabled]="envoi()"
                      (click)="agir(l.id + '/livraison')">Marquer livrée</button>
            }
          </li>
        } @empty { <li class="list-group-item">Aucune livraison.</li> }
      </ul>
    </div>
  `,
})
export class Livraisons {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/livraisons`;
  readonly disponibles = signal<any[]>([]);
  readonly miennes = signal<any[]>([]);
  readonly envoi = signal(false);
  readonly erreur = signal('');

  constructor() {
    this.charger();
  }

  charger(): void {
    this.erreur.set('');
    this.lire();
  }

  agir(chemin: string): void {
    this.envoi.set(true);
    this.erreur.set('');
    this.http.post(`${this.url}/${chemin}`, {}).subscribe({
      next: () => { this.envoi.set(false); this.lire(); },
      error: (e: HttpErrorResponse) => {
        this.envoi.set(false);
        this.echec(e);
        this.lire();
      },
    });
  }

  private lire(): void {
    this.http.get<any[]>(`${this.url}/disponibles`).subscribe({
      next: (d) => this.disponibles.set(d),
      error: (e) => this.echec(e),
    });
    this.http.get<any[]>(this.url).subscribe({
      next: (d) => this.miennes.set(d),
      error: (e) => this.echec(e),
    });
  }

  private echec(e: HttpErrorResponse): void {
    this.erreur.set(e.error?.message ?? 'Une erreur est survenue.');
  }
}
