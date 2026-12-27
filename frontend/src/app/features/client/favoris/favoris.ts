import { DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FavoriService } from '../../../core/services/favori.service';
import { BoutonFavori } from '../../../shared/bouton-favori/bouton-favori';

@Component({
  selector: 'app-favoris',
  imports: [RouterLink, DecimalPipe, BoutonFavori],
  template: `
    <div class="container py-4">
      <h1 class="h3">Mes favoris</h1>
      @if (service.erreur()) { <div class="alert alert-danger">{{ service.erreur() }}</div> }
      <ul class="list-group">
        @for (p of service.favoris(); track p.id) {
          <li class="list-group-item d-flex justify-content-between align-items-center">
            <a [routerLink]="['/produits', p.id]">{{ p.nom }}</a>
            <span>{{ p.prix | number: '1.2-2' }} TND <app-bouton-favori [produitId]="p.id" /></span>
          </li>
        } @empty { <li class="list-group-item">Aucun favori.</li> }
      </ul>
    </div>
  `,
})
export class Favoris {
  readonly service = inject(FavoriService);
}
