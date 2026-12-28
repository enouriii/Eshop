import { Pipe, PipeTransform } from '@angular/core';

const LIBELLES: Record<string, string> = {
  EN_ATTENTE: 'En attente',
  PAYEE: 'Payée',
  AFFECTEE: 'Affectée',
  EXPEDIEE: 'Expédiée',
  LIVREE: 'Livrée',
  ANNULEE: 'Annulée',
};

@Pipe({ name: 'statut' })
export class StatutPipe implements PipeTransform {
  transform(valeur: string): string {
    return LIBELLES[valeur] ?? valeur;
  }
}
