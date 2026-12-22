import { DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Title } from '@angular/platform-browser';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { BehaviorSubject, Observable, catchError, combineLatest, map, of, switchMap, tap } from 'rxjs';
import { Produit } from '../../core/models/produit.model';
import { CartService } from '../../core/services/cart.service';
import { ProduitService } from '../../core/services/produit.service';
import { urlImage } from '../../core/utils/image.util';

type Etat = 'chargement' | 'ok' | 'introuvable' | 'erreur';
type Resultat = { etat: 'ok'; produit: Produit } | { etat: 'introuvable' | 'erreur' };

const QUANTITE_MAX = 99;

@Component({
  selector: 'app-produit-detail',
  imports: [DecimalPipe, RouterLink],
  templateUrl: './produit-detail.html',
  styleUrl: './produit-detail.css',
})
export class ProduitDetail {
  private readonly route = inject(ActivatedRoute);
  private readonly cart = inject(CartService);
  private readonly produitService = inject(ProduitService);
  private readonly titre = inject(Title);
  private readonly relance = new BehaviorSubject<void>(undefined);

  etat = signal<Etat>('chargement');
  produit = signal<Produit | null>(null);
  quantite = signal(1);
  imageEnErreur = signal(false);
  ajoutReussi = signal(false);

  stockMax = computed(() => {
    const produit = this.produit();
    if (!produit) return 0;
    const quantiteDansPanier =
      this.cart.lignes().find((ligne) => ligne.produit.id === produit.id)?.quantite ?? 0;
    return Math.min(Math.max(0, produit.stock - quantiteDansPanier), QUANTITE_MAX);
  });
  sourceImage = computed(() =>
    this.imageEnErreur() ? null : urlImage(this.produit()?.imageUrl),
  );
  stockLibelle = computed(() => {
    const stock = this.produit()?.stock ?? 0;
    if (stock === 0) return 'Rupture de stock';
    if (stock <= 5) return `Plus que ${stock} en stock`;
    return 'En stock';
  });

  stockClasse = computed(() => {
    const stock = this.produit()?.stock ?? 0;
    if (stock === 0) return 'text-danger-emphasis';
    if (stock <= 5) return 'text-warning-emphasis';
    return 'text-success-emphasis';
  });

  constructor() {
    // Se relance quand l'adresse change (autre produit) ou quand on clique sur « Réessayer »
    combineLatest([this.route.paramMap, this.relance])
      .pipe(
        tap(() => {
          this.etat.set('chargement');
          this.produit.set(null);
          this.quantite.set(1);
          this.imageEnErreur.set(false);
          this.ajoutReussi.set(false);
        }),
        switchMap(([params]) => this.charger(params.get('id'))),
        takeUntilDestroyed(),
      )
      .subscribe((resultat) => {
        if (resultat.etat === 'ok') {
          this.produit.set(resultat.produit);
          this.titre.setTitle(`${resultat.produit.nom} · eShop`);
        } else {
          this.titre.setTitle(
            resultat.etat === 'introuvable' ? 'Produit introuvable · eShop' : 'Erreur · eShop',
          );
        }
        this.etat.set(resultat.etat);
      });
  }

  private charger(idBrut: string | null): Observable<Resultat> {
    // Un identifiant qui n'est pas un entier positif (/produits/abc) ne part même pas vers l'API
    if (!idBrut || !/^[1-9]\d*$/.test(idBrut)) {
      return of<Resultat>({ etat: 'introuvable' });
    }
    return this.produitService.trouver(Number(idBrut)).pipe(
      map((produit): Resultat => ({ etat: 'ok', produit })),
      catchError((e: unknown) =>
        of<Resultat>({
          etat: e instanceof HttpErrorResponse && e.status === 404 ? 'introuvable' : 'erreur',
        }),
      ),
    );
  }

  reessayer() {
    this.relance.next();
  }

  augmenter() {
    this.quantite.update((q) => Math.min(q + 1, this.stockMax()));
    this.ajoutReussi.set(false);
  }

  diminuer() {
    this.quantite.update((q) => Math.max(q - 1, 1));
    this.ajoutReussi.set(false);
  }

  ajouterAuPanier() {
    const produit = this.produit();
    if (!produit || this.quantite() > this.stockMax()) return;

    this.cart.ajouter(produit, this.quantite());
    this.quantite.set(1);
    this.ajoutReussi.set(true);
  }

  marquerImageEnErreur() {
    this.imageEnErreur.set(true);
  }
}