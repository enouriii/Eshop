import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/guards/auth.guard';
import { Connexion } from './features/auth/connexion/connexion';
import { Inscription } from './features/auth/inscription/inscription';
import { MesCommandes } from './features/client/mes-commandes/mes-commandes';
import { AccesRefuse } from './features/erreurs/acces-refuse/acces-refuse';
import { Home } from './features/home/home';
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
import { Livraisons } from './features/livreur/livraisons/livraisons';
import { AdminLayout } from './features/admin/layout/admin-layout';
import { AdminProduits } from './features/admin/produits/admin-produits';
import { ProduitForm } from './features/admin/produit-form/produit-form';
import { AdminCategories } from './features/admin/categories/admin-categories';
import { AdminCommandes } from './features/admin/commandes/admin-commandes';
import { AdminCommandeDetail } from './features/admin/commande-detail/admin-commande-detail';
import { AdminUtilisateurs } from './features/admin/utilisateurs/admin-utilisateurs';
import { Dashboard } from './features/admin/dashboard/dashboard';

export const routes: Routes = [
  { path: '', component: Home, title: 'Accueil · eShop' },
  { path: 'produits', component: Produits, title: 'Catalogue · eShop' },
  { path: 'produits/:id', component: ProduitDetail, title: 'Produit · eShop' },
  { path: 'panier', component: Panier, title: 'Mon panier · eShop' },
  { path: 'connexion', component: Connexion, title: 'Connexion · eShop' },
  { path: 'inscription', component: Inscription, title: 'Inscription · eShop' },

  // Espaces protégés
  { path: 'mes-commandes', component: MesCommandes, canActivate: [roleGuard('CLIENT')], title: 'Mes commandes · eShop' },
  { path: 'admin', component: AdminLayout, canActivate: [roleGuard('ADMIN')], title: 'Administration · eShop' },
  { path: 'admin/produits', component: AdminProduits, canActivate: [roleGuard('ADMIN')], title: 'Gestion des produits · eShop' },
  { path: 'admin/produits/new', component: ProduitForm, canActivate: [roleGuard('ADMIN')], title: 'Nouveau produit · eShop' },
  { path: 'admin/produits/:id', component: ProduitForm, canActivate: [roleGuard('ADMIN')], title: 'Modifier produit · eShop' },
  { path: 'admin/categories', component: AdminCategories, canActivate: [roleGuard('ADMIN')], title: 'Gestion des catégories · eShop' },
  { path: 'admin/commandes', component: AdminCommandes, canActivate: [roleGuard('ADMIN')], title: 'Gestion des commandes · eShop' },
  { path: 'admin/commandes/:id', component: AdminCommandeDetail, canActivate: [roleGuard('ADMIN')], title: 'Détail de la commande · eShop' },
  { path: 'admin/utilisateurs', component: AdminUtilisateurs, canActivate: [roleGuard('ADMIN')], title: 'Gestion des utilisateurs · eShop' },
  { path: 'admin/dashboard', component: Dashboard, canActivate: [roleGuard('ADMIN')], title: 'Tableau de bord · eShop' },
  
  { path: 'acces-refuse', component: AccesRefuse, title: 'Accès refusé · eShop' },
  { path: 'checkout', component: Checkout, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'confirmation/:id', component: Confirmation, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'paiement/:id', component: Paiement, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'mes-commandes', component: Commandes, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'mes-commandes/:id', component: CommandeDetail, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'mes-adresses', component: Adresses, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'mes-favoris', component: Favoris, canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'livreur', component: Livraisons, canActivate: [authGuard, roleGuard('LIVREUR')] },
  { path: '**', redirectTo: '' },
];