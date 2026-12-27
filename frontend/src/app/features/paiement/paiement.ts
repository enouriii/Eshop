import { DecimalPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { API_URL } from '../../core/config/api.config';

@Component({
  selector: 'app-paiement',
  imports: [ReactiveFormsModule, RouterLink, DecimalPipe],
  template: `
    <div class="container py-4" style="max-width: 420px">
      <h1 class="h3">Paiement de la commande {{ id }}</h1>
      @if (montant() !== null) {
        <div class="alert alert-success">Paiement de {{ montant() | number: '1.2-2' }} TND accepté.</div>
        <a routerLink="/produits" class="btn btn-primary">Continuer mes achats</a>
      } @else {
        <p class="text-muted">Paiement simulé : n’utilisez jamais une vraie carte.</p>
        @if (erreur()) { <div class="alert alert-danger">{{ erreur() }}</div> }
        <form [formGroup]="formulaire" (ngSubmit)="payer()" autocomplete="off">
          <label class="form-label" for="numeroCarte">Numéro (16 chiffres)</label>
          <input class="form-control mb-2" id="numeroCarte" formControlName="numeroCarte" maxlength="16" inputmode="numeric" />
          <label class="form-label" for="expiration">Expiration (MM/AA)</label>
          <input class="form-control mb-2" id="expiration" formControlName="expiration" maxlength="5" />
          <label class="form-label" for="cvv">Code (3 chiffres)</label>
          <input class="form-control mb-3" id="cvv" type="password" formControlName="cvv" maxlength="3" />
          <button class="btn btn-primary w-100" [disabled]="formulaire.invalid || envoi()">Payer</button>
        </form>
      }
    </div>
  `,
})
export class Paiement {
  private readonly http = inject(HttpClient);
  readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id');
  readonly montant = signal<number | null>(null);
  readonly envoi = signal(false);
  readonly erreur = signal('');

  readonly formulaire = inject(NonNullableFormBuilder).group({
    numeroCarte: ['', [Validators.required, Validators.pattern(/^\d{16}$/)]],
    expiration: ['', [Validators.required, Validators.pattern(/^(0[1-9]|1[0-2])\/\d{2}$/)]],
    cvv: ['', [Validators.required, Validators.pattern(/^\d{3}$/)]],
  });

  payer(): void {
    if (this.formulaire.invalid || this.envoi()) return;
    this.envoi.set(true);
    this.erreur.set('');
    const saisie = this.formulaire.getRawValue();
    this.formulaire.reset(); // le numéro ne reste pas à l'écran
    this.http.post<{ montant: number }>(`${API_URL}/commandes/${this.id}/paiement`, saisie).subscribe({
      next: (p) => this.montant.set(p.montant),
      error: (e: HttpErrorResponse) => {
        this.envoi.set(false);
        this.erreur.set(e.status === 402 ? 'Paiement refusé. Essayez une autre carte.' : (e.error?.message ?? 'Paiement impossible.'));
      },
    });
  }
}
