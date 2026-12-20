import { HttpErrorResponse } from '@angular/common/http';
import { ErreurApi } from '../models/erreur.model';

export function messageDepuisErreur(
  erreur: unknown,
  parDefaut = 'Une erreur est survenue. Veuillez réessayer.',
): string {
  if (erreur instanceof HttpErrorResponse) {
    if (erreur.status === 0) {
      return 'Impossible de joindre le serveur. Vérifiez que l’API est démarrée.';
    }
    const corps = erreur.error as Partial<ErreurApi> | null;
    if (corps && typeof corps.message === 'string') {
      return corps.message;
    }
  }
  return parDefaut;
}

export function detailsDepuisErreur(erreur: unknown): Record<string, string> {
  if (erreur instanceof HttpErrorResponse) {
    const details = (erreur.error as Partial<ErreurApi> | null)?.details;
    if (details && typeof details === 'object') {
      return details;
    }
  }
  return {};
}