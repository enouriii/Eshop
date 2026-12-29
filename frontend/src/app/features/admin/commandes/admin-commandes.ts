import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { API_URL } from '../../../core/config/api.config';
import { StatutPipe } from '../../../shared/statut.pipe';

@Component({
  selector: 'app-admin-commandes',
  imports: [RouterLink, DatePipe, DecimalPipe, StatutPipe],
  template: `
    <select #filtre class="form-select w-auto mb-3" aria-label="Filtrer par statut"
            (change)="statut = filtre.value; charger(0)">
      <option value="">Tous les statuts</option>
      @for (s of statuts; track s) { <option [value]="s">{{ s | statut }}</option> }
    </select>
    @if (erreur()) { <div class="alert alert-danger">Chargement impossible.</div> }
    <div class="list-group mb-3">
      @for (c of donnees()?.contenu; track c.id) {
        <a class="list-group-item list-group-item-action" [routerLink]="[c.id]">
          Commande {{ c.id }} · {{ c.dateCommande | date: 'dd/MM/yyyy HH:mm' }} · {{ c.client }} ·
          {{ c.statut | statut }} · {{ c.total | number: '1.2-2' }} TND
        </a>
      } @empty { <p>Aucune commande.</p> }
    </div>
    @if (donnees(); as d) {
      <button class="btn btn-outline-secondary me-2" [disabled]="d.premiere" (click)="charger(d.page - 1)">Précédent</button>
      <button class="btn btn-outline-secondary" [disabled]="d.derniere" (click)="charger(d.page + 1)">Suivant</button>
    }
  `,
})
export class AdminCommandes {
  private readonly http = inject(HttpClient);
  readonly statuts = ['EN_ATTENTE', 'PAYEE', 'EXPEDIEE', 'LIVREE', 'ANNULEE'];
  statut = '';
  readonly donnees = signal<any>(null);
  readonly erreur = signal(false);

  constructor() {
    this.charger(0);
  }

  charger(page: number): void {
    let params = new HttpParams().set('page', page);
    if (this.statut) params = params.set('statut', this.statut);
    this.erreur.set(false);
    this.http.get(`${API_URL}/admin/commandes`, { params }).subscribe({
      next: (d) => this.donnees.set(d),
      error: () => this.erreur.set(true),
    });
  }
}
