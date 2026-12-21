import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-acces-refuse',
  imports: [RouterLink],
  template: `
    <div class="text-center py-5">
      <h1 class="h3">Accès refusé</h1>
      <p class="text-body-secondary">Vous n'avez pas les droits nécessaires pour consulter cette page.</p>
      <a class="btn btn-primary" routerLink="/">Retour à l'accueil</a>
    </div>
  `,
})
export class AccesRefuse {}