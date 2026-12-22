import { DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CartService, LignePanier } from '../../core/services/cart.service';

@Component({
  selector: 'app-panier',
  imports: [DecimalPipe, RouterLink],
  templateUrl: './panier.html',
  styleUrl: './panier.css',
})
export class Panier {
  protected readonly cart = inject(CartService);

  augmenter(ligne: LignePanier): void {
    if (ligne.quantite < ligne.produit.stock) {
      this.cart.changerQuantite(ligne.produit.id, ligne.quantite + 1);
    }
  }

  diminuer(ligne: LignePanier): void {
    if (ligne.quantite > 1) {
      this.cart.changerQuantite(ligne.produit.id, ligne.quantite - 1);
    }
  }
}
