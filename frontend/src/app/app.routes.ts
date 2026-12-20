import { Routes } from '@angular/router';
import { Home } from './features/home/home';
import { Produits } from './features/produits/produits';
import { Connexion } from './features/auth/connexion/connexion';
import { Inscription } from './features/auth/inscription/inscription';


export const routes: Routes = [
  { path: '', component: Home, title: 'Accueil · eShop' },
  { path: 'produits', component: Produits, title: 'Catalogue · eShop' },
   { path: 'connexion', component: Connexion, title: 'Connexion · eShop' },
  { path: 'inscription', component: Inscription, title: 'Inscription · eShop' },
  { path: '**', redirectTo: '' },
];