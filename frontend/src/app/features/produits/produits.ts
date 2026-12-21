import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { Produit } from '../../core/models/produit.model';
import { ProduitService } from '../../core/services/produit.service';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-produits',
  imports: [DecimalPipe, RouterLink],
  templateUrl: './produits.html',
  styleUrl: './produits.css',
    
})
export class Produits implements OnInit {
  private readonly produitService = inject(ProduitService);

  produits = signal<Produit[]>([]);
  total = signal(0);
  chargement = signal(true);
  erreur = signal<string | null>(null);
  imagesEnErreur = signal<number[]>([]);

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.chargement.set(true);
    this.erreur.set(null);

    this.produitService.lister({ taille: 12, tri: 'id,desc' }).subscribe({
      next: (page) => {
        this.produits.set(page.contenu);
        this.total.set(page.totalElements);
        this.chargement.set(false);
      },
      error: (e) => {
        this.erreur.set(
          e.status === 0
            ? "Impossible de joindre le serveur. Vérifiez que l'API est démarrée."
            : `Le chargement a échoué (erreur ${e.status}).`,
        );
        this.chargement.set(false);
      },
    });
  }

  afficherImage(produit: Produit): boolean {
    return !!produit.imageUrl && !this.imagesEnErreur().includes(produit.id);
  }

  marquerImageEnErreur(id: number) {
    this.imagesEnErreur.update((liste) => [...liste, id]);
  }
}