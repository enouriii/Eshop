import { AbstractControl } from '@angular/forms';

/** Renvoie le message à afficher sous un champ, ou null s'il n'y a rien à afficher. */
export function messageValidation(
  champ: AbstractControl,
  personnalises: Record<string, string> = {},
): string | null {
  if (!champ.invalid || !(champ.touched || champ.dirty)) return null;

  const erreurs = champ.errors ?? {};
  if (erreurs['serveur']) return String(erreurs['serveur']);
  if (erreurs['required']) return personnalises['required'] ?? 'Ce champ est obligatoire';
  if (erreurs['email']) return 'L’adresse e-mail n’est pas valide';
  if (erreurs['minlength']) return `Minimum ${erreurs['minlength'].requiredLength} caractères`;
  if (erreurs['maxlength']) return `Maximum ${erreurs['maxlength'].requiredLength} caractères`;
  if (erreurs['min']) return 'Le montant ne peut pas être négatif';
  if (erreurs['pattern']) return personnalises['pattern'] ?? 'Format invalide';
  return null;
}