import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Adresse, AdresseService } from '../../../core/services/adresse.service';

@Component({
  selector: 'app-adresses',
  imports: [ReactiveFormsModule],
  template: `
    <div class="container py-4">
      <h1 class="h3">Mes adresses</h1>
      @if (erreur()) { <div class="alert alert-danger">{{ erreur() }}</div> }
      <ul class="list-group mb-3">
        @for (a of adresses(); track a.id) {
          <li class="list-group-item">
            {{ a.rue }}, {{ a.codePostal }} {{ a.ville }}, {{ a.pays }}
            <button class="btn btn-sm btn-link" (click)="editer(a)">Modifier</button>
            <button class="btn btn-sm btn-link text-danger" (click)="supprimer(a.id)">Supprimer</button>
          </li>
        } @empty { <li class="list-group-item">Aucune adresse.</li> }
      </ul>
      <h2 class="h5">{{ edition() === null ? 'Ajouter' : 'Modifier' }} une adresse</h2>
      <form [formGroup]="formulaire" (ngSubmit)="enregistrer()">
        <input class="form-control mb-2" formControlName="rue" placeholder="Rue" maxlength="150" />
        <input class="form-control mb-2" formControlName="ville" placeholder="Ville" maxlength="100" />
        <input class="form-control mb-2" formControlName="codePostal" placeholder="Code postal" maxlength="10" />
        <input class="form-control mb-2" formControlName="pays" placeholder="Pays" maxlength="60" />
        <button class="btn btn-primary me-2" [disabled]="formulaire.invalid">Enregistrer</button>
        <button type="button" class="btn btn-outline-secondary" (click)="vider()">Effacer</button>
      </form>
    </div>
  `,
})
export class Adresses {
  private readonly service = inject(AdresseService);
  readonly adresses = signal<Adresse[]>([]);
  readonly edition = signal<number | null>(null);
  readonly erreur = signal('');
  readonly formulaire = inject(NonNullableFormBuilder).group({
    rue: ['', Validators.required],
    ville: ['', Validators.required],
    codePostal: ['', Validators.required],
    pays: ['Tunisie', Validators.required],
  });

  constructor() {
    this.charger();
  }

  charger(): void {
    this.service.lister().subscribe({ next: (l) => this.adresses.set(l), error: () => this.echec() });
  }

  editer(a: Adresse): void {
    this.edition.set(a.id);
    this.formulaire.patchValue(a);
  }

  vider(): void {
    this.edition.set(null);
    this.formulaire.reset();
  }

  enregistrer(): void {
    if (this.formulaire.invalid) return;
    const id = this.edition();
    const saisie = this.formulaire.getRawValue();
    const appel = id === null ? this.service.creer(saisie) : this.service.modifier(id, saisie);
    this.erreur.set('');
    appel.subscribe({ next: () => { this.vider(); this.charger(); }, error: () => this.echec() });
  }

  supprimer(id: number): void {
    this.erreur.set('');
    this.service.supprimer(id).subscribe({ next: () => { this.vider(); this.charger(); }, error: () => this.echec() });
  }

  private echec(): void {
    this.erreur.set('L’opération a échoué.');
  }
}
