import { DecimalPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { API_URL } from '../../../core/config/api.config';
import { StatutPipe } from '../../../shared/statut.pipe';

@Component({
  selector: 'app-admin-commande-detail',
  imports: [RouterLink, DecimalPipe, StatutPipe],
  template: `
    <a routerLink="/admin/commandes">Retour</a>
    @if (erreur()) { <div class="alert alert-danger">{{ erreur() }}</div> }
    @if (d(); as d) {
      <h2 class="h5">Commande {{ d.commande.id }} : {{ d.commande.statut | statut }}</h2>
      <p>{{ d.client }} ({{ d.email }})<br />
        {{ d.commande.adresse.rue }}, {{ d.commande.adresse.codePostal }} {{ d.commande.adresse.ville }}</p>
      <ul class="list-group mb-3">
        @for (l of d.commande.lignes; track l.id) {
          <li class="list-group-item">{{ l.quantite }} × {{ l.produitNom }} : {{ l.sousTotal | number: '1.2-2' }} TND</li>
        }
        <li class="list-group-item fw-bold">Total : {{ d.commande.total | number: '1.2-2' }} TND</li>
      </ul>
      @if (d.commande.statut === 'PAYEE') {
        <div class="d-flex gap-2 mb-3">
          <select #choix class="form-select w-auto" aria-label="Livreur">
            <option value="">Choisir un livreur</option>
            @for (l of livreurs(); track l.id) {
              <option [value]="l.id" [selected]="l.id === d.livreurId">{{ l.nom }}</option>
            }
          </select>
          <button class="btn btn-primary" (click)="affecter(choix.value)">Affecter</button>
        </div>
        @if (d.livreurId) { <button class="btn btn-warning me-2" (click)="changer('EXPEDIEE')">Marquer expédiée</button> }
      }
      @if (d.commande.statut === 'EXPEDIEE') {
        <button class="btn btn-success" (click)="changer('LIVREE')">Marquer livrée</button>
      }
      @if (d.commande.statut === 'EN_ATTENTE' || d.commande.statut === 'PAYEE') {
        @if (confirmation()) {
          <button class="btn btn-danger" (click)="changer('ANNULEE')">Confirmer l’annulation</button>
        } @else {
          <button class="btn btn-outline-danger" (click)="confirmation.set(true)">Annuler la commande</button>
        }
      }
    }
  `,
})
export class AdminCommandeDetail {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/admin/commandes/${inject(ActivatedRoute).snapshot.paramMap.get('id')}`;
  readonly d = signal<any>(null);
  readonly livreurs = signal<{ id: number; nom: string }[]>([]);
  readonly erreur = signal('');
  readonly confirmation = signal(false);

  constructor() {
    this.http.get(this.url).subscribe({ next: (d) => this.d.set(d), error: (e) => this.echec(e) });
    this.http.get<{ id: number; nom: string }[]>(`${API_URL}/admin/livreurs`)
      .subscribe({ next: (l) => this.livreurs.set(l), error: (e) => this.echec(e) });
  }

  affecter(valeur: string): void {
    if (!valeur) return;
    this.erreur.set('');
    this.http.post(`${this.url}/affectation`, { livreurId: Number(valeur) })
      .subscribe({ next: (d) => this.d.set(d), error: (e) => this.echec(e) });
  }

  changer(statut: string): void {
    this.erreur.set('');
    this.confirmation.set(false);
    this.http.patch(`${this.url}/statut`, { statut })
      .subscribe({ next: (d) => this.d.set(d), error: (e) => this.echec(e) });
  }

  private echec(e: HttpErrorResponse): void {
    this.erreur.set(e.error?.message ?? 'Une erreur est survenue.');
  }
}
