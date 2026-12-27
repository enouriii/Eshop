import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/guards/auth.guard';
import { AdminAccueil } from './features/admin/admin-accueil/admin-accueil';
import { Connexion } from './features/auth/connexion/connexion';
import { Inscription } from './features/auth/inscription/inscription';
import { MesCommandes } from './features/client/mes-commandes/mes-commandes';
import { AccesRefuse } from './features/erreurs/acces-refuse/acces-refuse';
import { Home } from './features/home/home';
import { LivreurAccueil } from './features/livreur/livreur-accueil/livreur-accueil';
import { Panier } from './features/panier/panier';
import { Produits } from './features/produits/produits';
import { ProduitDetail } from './features/produit-detail/produit-detail';
import { Checkout } from './features/checkout/checkout';
import { Confirmation } from './features/confirmation/confirmation';
import { Paiement } from './features/paiement/paiement';
import { Commandes } from './features/client/commandes/commandes';
import { CommandeDetail } from './features/client/commande-detail/commande-detail';
import { Adresses } from './features/client/adresses/adresses';
import { Favoris } from './features/client/favoris/favoris';

export const routes: Routes = [
  { path: '', component: Home, title: 'Accueil · eShop' },
  { path: 'produits', component: Produits, title: 'Catalogue · eShop' },
  { path: 'produits/:id', component: ProduitDetail, title: 'Produit · eShop' },
  { path: 'panier', component: Panier, title: 'Mon panier · eShop' },
  { path: 'connexion', component: Connexion, title: 'Connexion · eShop' },
  { path: 'inscription', component: Inscription, title: 'Inscription · eShop' },

  // Espaces protégés
  { path: 'mes-commandes', component: MesCommandes, canActivate: [roleGuard('CLIENT')], title: 'Mes commandes · eShop' },
  { path: 'admin', component: AdminAccueil, canActivate: [roleGuard('ADMIN')], title: 'Administration · eShop' },
  { path: 'livreur', component: LivreurAccueil, canActivate: [roleGuard('LIVREUR')], title: 'Mes livraisons · eShop' },

  { path: 'acces-refuse', component: AccesRefuse, title: 'Accès refusé · eShop' },
  { path: 'checkout', component: Checkout, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'confirmation/:id', component: Confirmation, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'paiement/:id', component: Paiement, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'mes-commandes', component: Commandes, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'mes-commandes/:id', component: CommandeDetail, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'mes-adresses', component: Adresses, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'mes-favoris', component: Favoris, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: '**', redirectTo: '' },
];