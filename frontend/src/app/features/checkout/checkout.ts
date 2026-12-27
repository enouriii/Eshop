import { DecimalPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { API_URL } from '../../core/config/api.config';
import { Adresse, AdresseService } from '../../core/services/adresse.service';
import { CartService } from '../../core/services/cart.service';

@Component({
  selector: 'app-checkout',
  imports: [ReactiveFormsModule, RouterLink, DecimalPipe],
  templateUrl: './checkout.html',
})
export class Checkout {
  readonly panier = inject(CartService);
  private readonly adresseService = inject(AdresseService);
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly adresses = signal<Adresse[]>([]);
  readonly choix = signal<number | null>(null); // null = nouvelle adresse
  readonly chargement = signal(true);
  readonly erreurChargement = signal(false);
  readonly envoi = signal(false);
  readonly erreur = signal('');
  readonly details = signal<string[]>([]);

  readonly formulaire = inject(NonNullableFormBuilder).group({
    rue: ['', [Validators.required, Validators.maxLength(150)]],
    ville: ['', [Validators.required, Validators.maxLength(100)]],
    codePostal: ['', [Validators.required, Validators.maxLength(10)]],
    pays: ['Tunisie', [Validators.required, Validators.maxLength(60)]],
  });

  readonly champs = [
    { nom: 'rue', libelle: 'Rue' },
    { nom: 'ville', libelle: 'Ville' },
    { nom: 'codePostal', libelle: 'Code postal' },
    { nom: 'pays', libelle: 'Pays' },
  ] as const;

  constructor() {
    this.charger();
  }

  charger(): void {
    this.chargement.set(true);
    this.erreurChargement.set(false);
    this.adresseService.lister().subscribe({
      next: (liste) => {
        this.adresses.set(liste);
        this.choix.set(liste[0]?.id ?? null);
        this.chargement.set(false);
      },
      error: () => {
        this.erreurChargement.set(true);
        this.chargement.set(false);
      },
    });
  }

  confirmer(): void {
    if (this.envoi() || this.panier.lignes().length === 0) return;
    const id = this.choix();
    if (id === null && this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    this.envoi.set(true);
    this.erreur.set('');
    this.details.set([]);
    if (id !== null) {
      this.commander(id);
      return;
    }
    this.adresseService.creer(this.formulaire.getRawValue()).subscribe({
      next: (adresse) => {
        // Gardée dans la liste : un second essai ne la recrée pas
        this.adresses.update((liste) => [adresse, ...liste]);
        this.choix.set(adresse.id);
        this.commander(adresse.id);
      },
      error: (e: HttpErrorResponse) => this.echec(e),
    });
  }

  private commander(adresseId: number): void {
    const lignes = this.panier.lignes().map((l) => ({ produitId: l.produit.id, quantite: l.quantite }));
    this.http.post<{ id: number }>(`${API_URL}/commandes`, { adresseId, lignes }).subscribe({
      next: (commande) => {
        this.panier.vider();
        this.router.navigate(['/confirmation', commande.id]);
      },
      error: (e: HttpErrorResponse) => this.echec(e),
    });
  }

  private echec(e: HttpErrorResponse): void {
    this.envoi.set(false);
    this.erreur.set(e.status === 0 ? 'Serveur injoignable.' : (e.error?.message ?? 'Une erreur est survenue.'));
    this.details.set(Object.values<string>(e.error?.details ?? {}));
  }
}
