import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { API_URL } from '../config/api.config';
import { AuthService } from '../services/auth.service';
import { estExpire } from '../utils/jwt.util';

export const authInterceptor: HttpInterceptorFn = (requete, suivant) => {
  // On ne touche qu'aux requêtes vers notre API : le jeton ne part jamais ailleurs
  if (!requete.url.startsWith(API_URL)) {
    return suivant(requete);
  }

  const auth = inject(AuthService);
  const router = inject(Router);

  // Connexion et inscription n'ont pas besoin de jeton, et un 401 y signifie « mauvais identifiants »
  const estRequeteAuth =
    requete.url.startsWith(`${API_URL}/auth/login`) ||
    requete.url.startsWith(`${API_URL}/auth/register`);

  const claims = auth.claims();
  const token = auth.token;
  const avecJeton =
    !estRequeteAuth && token !== null && claims !== null && !estExpire(claims)
      ? requete.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
      : requete;

  return suivant(avecJeton).pipe(
    catchError((erreur: unknown) => {
      if (erreur instanceof HttpErrorResponse && erreur.status === 401 && !estRequeteAuth) {
        auth.gererNonAutorise(router.url);
      }
      return throwError(() => erreur);
    }),
  );
};