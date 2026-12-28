import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { API_URL } from '../../../core/config/api.config';

@Component({
  selector: 'app-produit-form',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <h2 class="h5">{{ id ? 'Modifier' : 'Ajouter' }} un produit</h2>
    @for (e of erreurs(); track e) { <div class="alert alert-danger py-1">{{ e }}</div> }
    <form [formGroup]="formulaire" (ngSubmit)="enregistrer()" style="max-width: 560px">
      <label class="form-label" for="nom">Nom</label>
      <input id="nom" class="form-control mb-2" formControlName="nom" />
      @if (id) {
        <label class="form-label" for="id">ID</label>
        <input id="id" class="form-control mb-2" [value]="id" readonly />
      }
      <label class="form-label" for="description">Description</label>
      <textarea id="description" class="form-control mb-2" formControlName="description"></textarea>
      <label class="form-label" for="prix">Prix (TND)</label>
      <input id="prix" type="number" step="0.01" class="form-control mb-2" formControlName="prix" />
      <label class="form-label" for="stock">Stock</label>
      <input id="stock" type="number" class="form-control mb-2" formControlName="stock" />
      <label class="form-label" for="image">Image (http... ou /images/produits/...)</label>
      <input id="image" class="form-control mb-2" formControlName="imageUrl" />
      <label class="form-label" for="categorie">Catégorie</label>
      <select id="categorie" class="form-select mb-2" formControlName="categorieId">
        @for (c of categories(); track c.id) { <option [ngValue]="c.id">{{ c.nom }}</option> }
      </select>
      <div class="form-check mb-3">
        <input id="actif" type="checkbox" class="form-check-input" formControlName="actif" />
        <label class="form-check-label" for="actif">Visible dans la boutique</label>
      </div>
      <button class="btn btn-primary me-2" [disabled]="formulaire.invalid || envoi()">Enregistrer</button>
      <a class="btn btn-outline-secondary" routerLink="/admin/produits">Annuler</a>
    </form>
  `,
})
export class ProduitForm {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id');
  readonly categories = signal<{ id: number; nom: string }[]>([]);
  readonly erreurs = signal<string[]>([]);
  readonly envoi = signal(false);
  readonly formulaire = inject(NonNullableFormBuilder).group({
    nom: ['', Validators.required],
    description: [''],
    prix: [0, [Validators.required, Validators.min(0.01)]],
    stock: [0, [Validators.required, Validators.min(0)]],
    imageUrl: [''],
    categorieId: [0, Validators.min(1)],
    actif: [true],
  });

  constructor() {
    this.http.get<{ id: number; nom: string }[]>(`${API_URL}/categories`).subscribe({
      next: (c) => this.categories.set(c),
      error: (e) => this.echec(e),
    });
    if (this.id) {
      this.envoi.set(true);
      this.http.get<any>(`${API_URL}/admin/produits/${this.id}`).subscribe({
        next: (p) => { this.formulaire.patchValue(p); this.envoi.set(false); },
        error: (e) => this.echec(e),
      });
    }
  }

  enregistrer(): void {
    if (this.formulaire.invalid || this.envoi()) return;
    this.envoi.set(true);
    this.erreurs.set([]);
    const v = this.formulaire.getRawValue();
    const corps = { ...v, imageUrl: v.imageUrl || null };
    const appel = this.id
      ? this.http.put(`${API_URL}/produits/${this.id}`, { ...corps, id: Number(this.id) })
      : this.http.post(`${API_URL}/produits`, corps);
    appel.subscribe({ next: () => this.router.navigate(['/admin/produits']), error: (e) => this.echec(e) });
  }

  private echec(e: HttpErrorResponse): void {
    this.envoi.set(false);
    this.erreurs.set([e.error?.message ?? 'Une erreur est survenue.', ...Object.values<string>(e.error?.details ?? {})]);
  }
}
