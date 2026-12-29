import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { API_URL } from '../../../core/config/api.config';

@Component({
  selector: 'app-admin-utilisateurs',
  imports: [ReactiveFormsModule],
  template: `
    <select #choix class="form-select w-auto mb-3" aria-label="Type de compte"
            (change)="role = choix.value; charger(0)">
      <option value="CLIENT">Clients</option>
      <option value="LIVREUR">Livreurs</option>
    </select>
    @if (message()) { <div class="alert alert-info">{{ message() }}</div> }
    <ul class="list-group mb-3">
      @for (u of donnees()?.contenu; track u.id) {
        <li class="list-group-item d-flex justify-content-between">
          <span>{{ u.prenom }} {{ u.nom }} · {{ u.email }} · {{ u.actif ? 'Actif' : 'Désactivé' }}</span>
          <button class="btn btn-sm" [class]="u.actif ? 'btn-outline-danger' : 'btn-outline-success'"
                  (click)="basculer(u.id, !u.actif)">{{ u.actif ? 'Désactiver' : 'Activer' }}</button>
        </li>
      } @empty { <li class="list-group-item">Aucun compte.</li> }
    </ul>
    @if (donnees(); as d) {
      <button class="btn btn-outline-secondary me-2" [disabled]="d.premiere" (click)="charger(d.page - 1)">Précédent</button>
      <button class="btn btn-outline-secondary" [disabled]="d.derniere" (click)="charger(d.page + 1)">Suivant</button>
    }

    <h2 class="h5 mt-4">Nouveau livreur</h2>
    <form [formGroup]="formulaire" (ngSubmit)="creer()" style="max-width: 420px" autocomplete="off">
      <input class="form-control mb-2" formControlName="prenom" placeholder="Prénom" />
      <input class="form-control mb-2" formControlName="nom" placeholder="Nom" />
      <input class="form-control mb-2" type="email" formControlName="email" placeholder="E-mail" />
      <input class="form-control mb-2" type="password" formControlName="motDePasse"
             placeholder="Mot de passe (8 caractères minimum)" autocomplete="new-password" />
      <input class="form-control mb-2" formControlName="telephone" placeholder="Téléphone" />
      <button class="btn btn-primary" [disabled]="formulaire.invalid">Créer</button>
    </form>
  `,
})
export class AdminUtilisateurs {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/admin`;
  role = 'CLIENT';
  readonly donnees = signal<any>(null);
  readonly message = signal('');
  readonly formulaire = inject(NonNullableFormBuilder).group({
    prenom: ['', Validators.required],
    nom: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', [Validators.required, Validators.minLength(8)]],
    telephone: ['', Validators.required],
  });

  constructor() {
    this.charger(0);
  }

  charger(page: number): void {
    this.http.get(`${this.url}/utilisateurs`, { params: { role: this.role, page } }).subscribe({
      next: (d) => this.donnees.set(d),
      error: (e) => this.echec(e),
    });
  }

  basculer(id: number, actif: boolean): void {
    this.message.set('');
    this.http.patch(`${this.url}/utilisateurs/${id}/actif`, { actif }).subscribe({
      next: () => this.charger(this.donnees().page),
      error: (e) => this.echec(e),
    });
  }

  creer(): void {
    if (this.formulaire.invalid) return;
    this.message.set('');
    this.http.post(`${this.url}/livreurs`, this.formulaire.getRawValue()).subscribe({
      next: () => {
        this.formulaire.reset();
        this.message.set('Livreur créé.');
        this.charger(0);
      },
      error: (e) => this.echec(e),
    });
  }

  private echec(e: HttpErrorResponse): void {
    const details = Object.values(e.error?.details ?? {}).join(' ');
    this.message.set(`${e.error?.message ?? 'Une erreur est survenue.'} ${details}`);
  }
}
