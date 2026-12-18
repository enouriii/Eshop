import { Routes } from '@angular/router';
import { Home } from './features/home/home';
import { Produits } from './features/produits/produits';


export const routes: Routes = [
  { path: '', component: Home, title: 'Accueil · eShop' },
  { path: 'produits', component: Produits, title: 'Catalogue · eShop' },
  { path: '**', redirectTo: '' },
];