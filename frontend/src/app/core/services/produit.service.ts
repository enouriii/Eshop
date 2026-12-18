import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../config/api.config';
import { PageReponse } from '../models/page.model';
import { Produit, ProduitSaisie } from '../models/produit.model';

export interface OptionsListe {
  page?: number;
  taille?: number;
  tri?: string;
  categorieId?: number;
}

@Injectable({ providedIn: 'root' })
export class ProduitService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/produits`;

  lister(options: OptionsListe = {}): Observable<PageReponse<Produit>> {
    let params = new HttpParams();
    if (options.page !== undefined) params = params.set('page', options.page);
    if (options.taille !== undefined) params = params.set('size', options.taille);
    if (options.tri) params = params.set('sort', options.tri);
    if (options.categorieId !== undefined) params = params.set('categorieId', options.categorieId);
    return this.http.get<PageReponse<Produit>>(this.url, { params });
  }

  trouver(id: number): Observable<Produit> {
    return this.http.get<Produit>(`${this.url}/${id}`);
  }

  creer(produit: ProduitSaisie): Observable<Produit> {
    return this.http.post<Produit>(this.url, produit);
  }

  modifier(id: number, produit: ProduitSaisie): Observable<Produit> {
    return this.http.put<Produit>(`${this.url}/${id}`, produit);
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}