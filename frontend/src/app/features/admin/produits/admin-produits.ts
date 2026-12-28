import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { API_URL } from '../../../core/config/api.config';

@Component({
  selector: 'app-admin-produits',
  imports: [RouterLink],
  template: `
    <div class="d-flex gap-2 mb-3">
      <input #saisie class="form-control" placeholder="Rechercher par nom" (keyup.enter)="chercher(saisie.value)" />
      <button class="btn btn-outline-secondary" (click)="chercher(saisie.value)">Rechercher</button>
      <a class="btn btn-primary text-nowrap" routerLink="new">Ajouter</a>
    </div>
    @if (message()) { <div class="alert alert-info">{{ message() }}</div> }
    <div class="table-responsive">
      <table class="table align-middle">
        <thead><tr><th>Nom</th><th>Catégorie</th><th>Prix</th><th>Stock</th><th>État</th><th></th></tr></thead>
        <tbody>
          @for (p of donnees()?.contenu; track p.id) {
            <tr [class.table-warning]="p.stock > 0 && p.stock <= 5" [class.table-danger]="p.stock === 0">
              <td>{{ p.nom }}</td><td>{{ p.categorieNom }}</td><td>{{ p.prix }}</td><td class="text-nowrap">
                <input #stock type="number" min="0" step="1" class="form-control form-control-sm d-inline-block"
                       style="width: 80px" [value]="p.stock" />
                <button class="btn btn-sm btn-link" (click)="changerStock(p.id, stock.value)">OK</button>
                @if (p.stock === 0) { <span class="badge text-bg-danger">Rupture</span> }
                @else if (p.stock <= 5) { <span class="badge text-bg-warning">Faible</span> }
              </td>
              <td>{{ p.actif ? 'Actif' : 'Inactif' }}</td>
              <td class="text-nowrap">
                <a class="btn btn-sm btn-link" [routerLink]="[p.id]">Modifier</a>
                @if (aSupprimer() === p.id) {
                  <button class="btn btn-sm btn-danger" (click)="supprimer(p.id)">Confirmer</button>
                  <button class="btn btn-sm btn-link" (click)="aSupprimer.set(null)">Annuler</button>
                } @else {
                  <button class="btn btn-sm btn-link text-danger" (click)="aSupprimer.set(p.id)">Supprimer</button>
                }
              </td>
            </tr>
          } @empty { <tr><td colspan="6">Aucun produit.</td></tr> }
        </tbody>
      </table>
    </div>
    @if (donnees(); as d) {
      <button class="btn btn-outline-secondary me-2" [disabled]="d.premiere" (click)="charger(d.page - 1)">Précédent</button>
      <span class="me-2">Page {{ d.page + 1 }} / {{ d.totalPages || 1 }}</span>
      <button class="btn btn-outline-secondary" [disabled]="d.derniere" (click)="charger(d.page + 1)">Suivant</button>
    }
  `,
})
export class AdminProduits {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/admin/produits`;
  private q = '';
  readonly donnees = signal<any>(null);
  readonly aSupprimer = signal<number | null>(null);
  readonly message = signal('');

  constructor() {
    this.charger(0);
  }

  chercher(q: string): void {
    this.q = q;
    this.charger(0);
  }

  charger(page: number): void {
    this.http.get(this.url, { params: { q: this.q, page } }).subscribe({
      next: (d) => this.donnees.set(d),
      error: () => this.message.set('Chargement impossible.'),
    });
  }

  changerStock(id: number, saisie: string): void {
    const stock = Number(saisie);
    if (saisie === '' || !Number.isInteger(stock) || stock < 0) {
      this.message.set('Le stock doit être un entier positif ou nul.');
      return;
    }
    this.http.patch(`${this.url}/${id}/stock`, { stock }).subscribe({
      next: () => {
        this.message.set('Stock mis à jour.');
        this.charger(this.donnees().page);
      },
      error: (e) => this.message.set(e.error?.message ?? 'Mise à jour impossible.'),
    });
  }

  supprimer(id: number): void {
    this.aSupprimer.set(null);
    this.http.delete<{ efface: boolean }>(`${this.url}/${id}`).subscribe({
      next: (r) => {
        this.message.set(r.efface ? 'Produit supprimé.' : 'Produit désactivé car il est commandé ou en favori.');
        this.charger(0);
      },
      error: (e) => this.message.set(e.error?.message ?? 'Suppression impossible.'),
    });
  }
}
