import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-admin-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <div class="container py-4">
      <h1 class="h4">Administration</h1>
      <ul class="nav nav-tabs mb-3">
        <li class="nav-item"><a class="nav-link" routerLink="/admin/produits" routerLinkActive="active">Produits</a></li>
        <li class="nav-item"><a class="nav-link" routerLink="/admin/categories" routerLinkActive="active">Catégories</a></li>
      </ul>
      <router-outlet />
    </div>
  `,
})
export class AdminLayout {}
