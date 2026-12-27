import { Component, inject, input } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { FavoriService } from '../../core/services/favori.service';

@Component({
  selector: 'app-bouton-favori',
  template: `
    @if (auth.estClient()) {
      <button type="button" class="btn btn-link text-danger fs-4 p-0 text-decoration-none"
              [attr.aria-label]="favoris.estFavori(produitId()) ? 'Retirer des favoris' : 'Ajouter aux favoris'"
              [attr.aria-pressed]="favoris.estFavori(produitId())" (click)="cliquer($event)">
        {{ favoris.estFavori(produitId()) ? '♥' : '♡' }}
      </button>
    }
  `,
})
export class BoutonFavori {
  readonly produitId = input.required<number>();
  readonly auth = inject(AuthService);
  readonly favoris = inject(FavoriService);

  cliquer(e: Event): void {
    e.preventDefault();
    e.stopPropagation(); // la carte ne doit pas s'ouvrir
    this.favoris.basculer(this.produitId());
  }
}
