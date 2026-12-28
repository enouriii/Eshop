import { DecimalPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { API_URL } from '../../../core/config/api.config';
import { StatutPipe } from '../../../shared/statut.pipe';

@Component({
  selector: 'app-commande-detail',
  imports: [RouterLink, DecimalPipe, StatutPipe],
  template: `
    <div class="container py-4">
      <a routerLink="/mes-commandes">Retour</a>
      @if (erreur()) { <div class="alert alert-danger">{{ erreur() }}</div> }
      @if (commande(); as c) {
        <h1 class="h3">Commande {{ c.id }} : {{ c.statut | statut }}</h1>
        <p>{{ c.adresse.rue }}, {{ c.adresse.codePostal }} {{ c.adresse.ville }}, {{ c.adresse.pays }}</p>
        <ul class="list-group mb-3">
          @for (l of c.lignes; track l.id) {
            <li class="list-group-item">{{ l.quantite }} × {{ l.produitNom }} : {{ l.sousTotal | number: '1.2-2' }} TND</li>
          }
          <li class="list-group-item fw-bold">Total : {{ c.total | number: '1.2-2' }} TND</li>
        </ul>
        @if (c.statut === 'EN_ATTENTE') {
          <a class="btn btn-primary me-2" [routerLink]="['/paiement', c.id]">Payer</a>
        }
        @if (c.statut === 'EN_ATTENTE' || c.statut === 'PAYEE') {
          @if (confirmation()) {
            <button class="btn btn-danger" [disabled]="envoi()" (click)="annuler()">Confirmer l’annulation</button>
          } @else {
            <button class="btn btn-outline-danger" (click)="confirmation.set(true)">Annuler la commande</button>
          }
        }
      }
    </div>
  `,
})
export class CommandeDetail {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/commandes/${inject(ActivatedRoute).snapshot.paramMap.get('id')}`;
  readonly commande = signal<any>(null);
  readonly erreur = signal('');
  readonly confirmation = signal(false);
  readonly envoi = signal(false);

  constructor() {
    this.http.get(this.url).subscribe({ next: (c) => this.commande.set(c), error: (e) => this.echec(e) });
  }

  annuler(): void {
    this.envoi.set(true);
    this.http.post(`${this.url}/annulation`, {}).subscribe({
      next: (c) => { this.commande.set(c); this.envoi.set(false); },
      error: (e) => this.echec(e),
    });
  }

  private echec(e: HttpErrorResponse): void {
    this.envoi.set(false);
    this.erreur.set(e.error?.message ?? 'Une erreur est survenue.');
  }
}
