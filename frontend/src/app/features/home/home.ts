import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ProduitService } from '../../core/services/produit.service';

@Component({
  selector: 'app-home',
  imports: [RouterLink],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {
  private readonly produitService = inject(ProduitService);

  // Provisoire : sert uniquement à vérifier que l'API répond
  resultat = signal('Chargement...');

  constructor() {
    this.produitService.lister({ taille: 5 }).subscribe({
      next: (page) => this.resultat.set(`${page.totalElements} produit(s) reçu(s) de l'API`),
      error: (erreur) => this.resultat.set(`Erreur ${erreur.status} : appel impossible`),
    });
  }
}