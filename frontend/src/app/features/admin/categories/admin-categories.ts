import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { API_URL } from '../../../core/config/api.config';

interface Categorie {
  id: number;
  nom: string;
  description: string | null;
}

@Component({
  selector: 'app-admin-categories',
  imports: [ReactiveFormsModule],
  template: `
    @if (erreur()) { <div class="alert alert-danger">{{ erreur() }}</div> }
    <ul class="list-group mb-3">
      @for (c of categories(); track c.id) {
        <li class="list-group-item d-flex justify-content-between">
          <span>{{ c.nom }}</span>
          <span>
            <button class="btn btn-sm btn-link" (click)="editer(c)">Modifier</button>
            @if (aSupprimer() === c.id) {
              <button class="btn btn-sm btn-danger" (click)="supprimer(c.id)">Confirmer</button>
              <button class="btn btn-sm btn-link" (click)="aSupprimer.set(null)">Annuler</button>
            } @else {
              <button class="btn btn-sm btn-link text-danger" (click)="aSupprimer.set(c.id)">Supprimer</button>
            }
          </span>
        </li>
      } @empty { <li class="list-group-item">Aucune catégorie.</li> }
    </ul>
    <h2 class="h5">{{ edition() === null ? 'Ajouter' : 'Modifier' }} une catégorie</h2>
    <form [formGroup]="formulaire" (ngSubmit)="enregistrer()" style="max-width: 480px">
      <input class="form-control mb-2" formControlName="nom" placeholder="Nom" />
      <textarea class="form-control mb-2" formControlName="description" placeholder="Description"></textarea>
      <button class="btn btn-primary me-2" [disabled]="formulaire.invalid">Enregistrer</button>
      <button type="button" class="btn btn-outline-secondary" (click)="vider()">Effacer</button>
    </form>
  `,
})
export class AdminCategories {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/categories`;
  readonly categories = signal<Categorie[]>([]);
  readonly edition = signal<number | null>(null);
  readonly aSupprimer = signal<number | null>(null);
  readonly erreur = signal('');
  readonly formulaire = inject(NonNullableFormBuilder).group({
    nom: ['', Validators.required],
    description: [''],
  });

  constructor() {
    this.charger();
  }

  charger(): void {
    this.http.get<Categorie[]>(this.url).subscribe({
      next: (c) => this.categories.set(c),
      error: (e) => this.echec(e),
    });
  }

  editer(c: Categorie): void {
    this.edition.set(c.id);
    this.formulaire.setValue({ nom: c.nom, description: c.description ?? '' });
  }

  vider(): void {
    this.edition.set(null);
    this.formulaire.reset();
  }

  enregistrer(): void {
    if (this.formulaire.invalid) return;
    const id = this.edition();
    const corps = this.formulaire.getRawValue();
    const appel = id === null ? this.http.post(this.url, corps) : this.http.put(`${this.url}/${id}`, { ...corps, id });
    this.erreur.set('');
    appel.subscribe({ next: () => { this.vider(); this.charger(); }, error: (e) => this.echec(e) });
  }

  supprimer(id: number): void {
    this.aSupprimer.set(null);
    this.erreur.set('');
    this.http.delete(`${this.url}/${id}`).subscribe({
      next: () => { this.vider(); this.charger(); },
      error: (e) => this.echec(e),
    });
  }

  private echec(e: HttpErrorResponse): void {
    const details = Object.values(e.error?.details ?? {}).join(' ');
    this.erreur.set(`${e.error?.message ?? 'Une erreur est survenue.'} ${details}`);
  }
}
