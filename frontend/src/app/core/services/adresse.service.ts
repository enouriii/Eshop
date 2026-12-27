import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../config/api.config';

export interface AdresseSaisie {
  rue: string;
  ville: string;
  codePostal: string;
  pays: string;
}

export interface Adresse extends AdresseSaisie {
  id: number;
}

@Injectable({ providedIn: 'root' })
export class AdresseService {
  private readonly http = inject(HttpClient);

  lister() {
    return this.http.get<Adresse[]>(`${API_URL}/adresses`);
  }

  creer(saisie: AdresseSaisie) {
    return this.http.post<Adresse>(`${API_URL}/adresses`, saisie);
  }

  modifier(id: number, saisie: AdresseSaisie) {
    return this.http.put<Adresse>(`${API_URL}/adresses/${id}`, saisie);
  }

  supprimer(id: number) {
    return this.http.delete<void>(`${API_URL}/adresses/${id}`);
  }
}
