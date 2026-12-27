import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  selector: 'app-confirmation',
  imports: [RouterLink],
  template: `
    <div class="container py-5 text-center">
      <h1 class="h3">Commande enregistrée</h1>
      <p>Votre numéro de commande est le <strong>{{ numero }}</strong>.</p>
      <p>Statut : en attente de paiement.</p>
      <a [routerLink]="['/paiement', numero]" class="btn btn-primary">Payer maintenant</a>
    </div>
  `,
})
export class Confirmation {
  readonly numero = inject(ActivatedRoute).snapshot.paramMap.get('id');
}
