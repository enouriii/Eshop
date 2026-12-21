import { Component, computed, input, output } from '@angular/core';

/** Numéros à afficher (0 = première page). null représente des points de suspension. */
export function construirePages(courante: number, total: number): (number | null)[] {
  if (total <= 7) {
    return Array.from({ length: total }, (_, i) => i);
  }

  const retenues = new Set<number>([0, total - 1, courante - 1, courante, courante + 1]);
  if (courante <= 2) [1, 2, 3].forEach((p) => retenues.add(p));
  if (courante >= total - 3) [total - 2, total - 3, total - 4].forEach((p) => retenues.add(p));

  const triees = [...retenues].filter((p) => p >= 0 && p < total).sort((a, b) => a - b);
  const resultat: (number | null)[] = [];
  let precedente = -1;
  for (const p of triees) {
    if (precedente !== -1) {
      if (p - precedente === 2) resultat.push(precedente + 1);
      else if (p - precedente > 2) resultat.push(null);
    }
    resultat.push(p);
    precedente = p;
  }
  return resultat;
}

@Component({
  selector: 'app-pagination',
  templateUrl: './pagination.html',
})
export class Pagination {
  readonly page = input.required<number>();
  readonly totalPages = input.required<number>();
  readonly pageChange = output<number>();

  readonly pages = computed(() => construirePages(this.page(), this.totalPages()));
  readonly aPrecedente = computed(() => this.page() > 0);
  readonly aSuivante = computed(() => this.page() < this.totalPages() - 1);

  aller(page: number): void {
    if (page !== this.page() && page >= 0 && page < this.totalPages()) {
      this.pageChange.emit(page);
    }
  }
}