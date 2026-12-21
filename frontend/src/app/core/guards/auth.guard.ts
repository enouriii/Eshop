import { inject } from '@angular/core';
import { CanActivateFn, Router, UrlTree } from '@angular/router';
import { Role } from '../models/auth.model';
import { AuthService } from '../services/auth.service';

function versConnexion(auth: AuthService, router: Router, urlDemandee: string): UrlTree {
  // Un jeton présent mais plus valide = session expirée
  const sessionExpiree = auth.estConnecte();
  if (sessionExpiree) {
    auth.terminerSession();
  }
  return router.createUrlTree(['/connexion'], {
    queryParams: { returnUrl: urlDemandee, ...(sessionExpiree ? { session: 'expiree' } : {}) },
  });
}

/** Page réservée aux utilisateurs connectés. */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.sessionValide() ? true : versConnexion(auth, router, state.url);
};

/** Page réservée à un ou plusieurs rôles : roleGuard('ADMIN') ou roleGuard('ADMIN', 'LIVREUR'). */
export function roleGuard(...rolesAutorises: Role[]): CanActivateFn {
  return (_route, state) => {
    const auth = inject(AuthService);
    const router = inject(Router);

    if (!auth.sessionValide()) {
      return versConnexion(auth, router, state.url);
    }
    const role = auth.role();
    return role !== null && rolesAutorises.includes(role) ? true : router.createUrlTree(['/acces-refuse']);
  };
}