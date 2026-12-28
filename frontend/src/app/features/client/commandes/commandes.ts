import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { API_URL } from '../../../core/config/api.config';
import { StatutPipe } from '../../../shared/statut.pipe';

@Component({
  selector: 'app-commandes',
  imports: [RouterLink, DatePipe, DecimalPipe, StatutPipe],
  template: `
    <div class="container py-4">
      <h1 class="h3">Mes commandes</h1>
      <a routerLink="/mes-adresses">Gérer mes adresses</a>
      @if (erreur()) { <div class="alert alert-danger">Chargement impossible.</div> }
      <div class="list-group my-3">
        @for (c of donnees()?.contenu; track c.id) {
          <a class="list-group-item list-group-item-action" [routerLink]="['/mes-commandes', c.id]">
            Commande {{ c.id }} · {{ c.dateCommande | date: 'dd/MM/yyyy HH:mm' }} · {{ c.statut | statut }} · {{ c.total | number: '1.2-2' }} TND
          </a>
        } @empty {
          @if (donnees()) { <p>Aucune commande.</p> }
        }
      </div>
      @if (donnees(); as d) {
        <button class="btn btn-outline-secondary me-2" [disabled]="d.page === 0" (click)="charger(d.page - 1)">Précédent</button>
        <button class="btn btn-outline-secondary" [disabled]="d.page + 1 >= d.totalPages" (click)="charger(d.page + 1)">Suivant</button>
      }
    </div>
  `,
})
export class Commandes {
  private readonly http = inject(HttpClient);
  readonly donnees = signal<{ contenu: any[]; page: number; totalPages: number } | null>(null);
  readonly erreur = signal(false);

  constructor() {
    this.charger(0);
  }

  charger(page: number): void {
    this.erreur.set(false);
    this.http.get<any>(`${API_URL}/commandes?page=${page}`).subscribe({
      next: (d) => this.donnees.set(d),
      error: () => this.erreur.set(true),
    });
  }
}
