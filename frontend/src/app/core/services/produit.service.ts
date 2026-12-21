import { HttpClient, HttpParameterCodec, HttpParams } from '@angular/common/http';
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
  motCle?: string;
  prixMin?: number;
  prixMax?: number;
}

// Le codec par défaut d'Angular laisse passer le « + » : « c++ » arriverait au serveur comme « c » suivi d'espaces
class CodecStrict implements HttpParameterCodec {
  encodeKey(cle: string): string {
    return encodeURIComponent(cle);
  }
  encodeValue(valeur: string): string {
    return encodeURIComponent(valeur);
  }
  decodeKey(cle: string): string {
    return decodeURIComponent(cle);
  }
  decodeValue(valeur: string): string {
    return decodeURIComponent(valeur);
  }
}

@Injectable({ providedIn: 'root' })
export class ProduitService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/produits`;

  lister(options: OptionsListe = {}): Observable<PageReponse<Produit>> {
    let params = new HttpParams({ encoder: new CodecStrict() });
    if (options.page !== undefined) params = params.set('page', options.page);
    if (options.taille !== undefined) params = params.set('size', options.taille);
    if (options.tri) params = params.set('sort', options.tri);
    if (options.categorieId !== undefined) params = params.set('categorieId', options.categorieId);
    if (options.motCle) params = params.set('q', options.motCle);
    if (options.prixMin !== undefined) params = params.set('prixMin', options.prixMin);
    if (options.prixMax !== undefined) params = params.set('prixMax', options.prixMax);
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