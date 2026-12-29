import { DecimalPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { AfterViewInit, Component, ElementRef, OnDestroy, ViewChild, inject, signal } from '@angular/core';
import Chart from 'chart.js/auto';
import { forkJoin } from 'rxjs';
import { API_URL } from '../../../core/config/api.config';

@Component({
  selector: 'app-dashboard',
  imports: [DecimalPipe],
  template: `
    @if (erreur()) { <div class="alert alert-danger">Chargement impossible.</div> }
    <div class="row g-3 mb-4">
      @for (c of chiffres(); track c.libelle) {
        <div class="col-6 col-md-3">
          <div class="card card-body">
            <div class="text-muted small">{{ c.libelle }}</div>
            <div class="h4 mb-0">{{ c.valeur | number: c.format }}</div>
          </div>
        </div>
      }
    </div>
    <div class="row g-4">
      <div class="col-12"><h2 class="h6">Chiffre d’affaires par mois (TND)</h2>
        <div style="height: 280px"><canvas #ca></canvas></div></div>
      <div class="col-md-6"><h2 class="h6">Top 5 des produits (quantités)</h2>
        <div style="height: 280px"><canvas #top></canvas></div></div>
      <div class="col-md-6"><h2 class="h6">Commandes par statut</h2>
        <div style="height: 280px"><canvas #statuts></canvas></div></div>
    </div>
  `,
})
export class Dashboard implements AfterViewInit, OnDestroy {
  @ViewChild('ca') ca!: ElementRef<HTMLCanvasElement>;
  @ViewChild('top') top!: ElementRef<HTMLCanvasElement>;
  @ViewChild('statuts') statuts!: ElementRef<HTMLCanvasElement>;

  private readonly http = inject(HttpClient);
  private graphiques: Chart[] = [];
  readonly chiffres = signal<{ libelle: string; valeur: number; format: string }[]>([]);
  readonly erreur = signal(false);

  ngAfterViewInit(): void {
    const url = `${API_URL}/admin/statistiques`;
    forkJoin({
      mois: this.http.get<{ annee: number; mois: number; total: number }[]>(`${url}/chiffre-affaires`),
      ventes: this.http.get<{ nom: string; quantite: number }[]>(`${url}/top-produits`),
      parStatut: this.http.get<Record<string, number>>(`${url}/commandes-par-statut`),
      totaux: this.http.get<{ clients: number; produits: number }>(`${url}/totaux`),
    }).subscribe({
      next: ({ mois, ventes, parStatut, totaux }) => {
        this.chiffres.set([
          { libelle: 'Chiffre d’affaires (TND)', valeur: mois.reduce((s, m) => s + m.total, 0), format: '1.2-2' },
          { libelle: 'Commandes (tous statuts)', valeur: Object.values(parStatut).reduce((s, n) => s + n, 0), format: '1.0-0' },
          { libelle: 'Clients', valeur: totaux.clients, format: '1.0-0' },
          { libelle: 'Produits actifs', valeur: totaux.produits, format: '1.0-0' },
        ]);
        this.dessiner(this.ca, 'bar', mois.map((m) => `${m.mois}/${m.annee}`), mois.map((m) => m.total), 'TND');
        this.dessiner(this.top, 'bar', ventes.map((v) => v.nom), ventes.map((v) => v.quantite), 'Quantité');
        this.dessiner(this.statuts, 'doughnut', Object.keys(parStatut), Object.values(parStatut), 'Commandes');
      },
      error: () => this.erreur.set(true),
    });
  }

  ngOnDestroy(): void {
    this.graphiques.forEach((g) => g.destroy());
  }

  private dessiner(cible: ElementRef<HTMLCanvasElement>, type: 'bar' | 'doughnut',
                   labels: string[], data: number[], label: string): void {
    this.graphiques.push(new Chart(cible.nativeElement, {
      type,
      data: { labels, datasets: [{ label, data }] },
      options: { maintainAspectRatio: false },
    }));
  }
}
