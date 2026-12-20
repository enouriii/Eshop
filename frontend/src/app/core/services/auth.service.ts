import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { API_URL } from '../config/api.config';
import {
  ConnexionReponse,
  ConnexionRequete,
  InscriptionRequete,
  Role,
  Utilisateur,
} from '../models/auth.model';
import { JwtClaims, decoderJwt, estExpire } from '../utils/jwt.util';

const CLE_TOKEN = 'eshop.token';
const CLE_UTILISATEUR = 'eshop.utilisateur';

function lireStockage(cle: string): string | null {
  try {
    return localStorage.getItem(cle);
  } catch {
    return null;
  }
}

function ecrireStockage(cle: string, valeur: string): void {
  try {
    localStorage.setItem(cle, valeur);
  } catch {
    // stockage indisponible (navigation privée) : la session durera jusqu'au rechargement
  }
}

function effacerStockage(cle: string): void {
  try {
    localStorage.removeItem(cle);
  } catch {
    // rien à faire
  }
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly url = `${API_URL}/auth`;

  private minuteur: ReturnType<typeof setTimeout> | null = null;

  private readonly jeton = signal<string | null>(null);
  readonly utilisateur = signal<Utilisateur | null>(null);

  /** Contenu décodé du jeton (affichage uniquement, signature non vérifiée). */
  readonly claims = computed<JwtClaims | null>(() => {
    const jeton = this.jeton();
    return jeton ? decoderJwt(jeton) : null;
  });
  readonly estConnecte = computed(() => this.claims() !== null);
  readonly role = computed<Role | null>(() => this.claims()?.role ?? null);
  readonly estAdmin = computed(() => this.role() === 'ADMIN');
  readonly estClient = computed(() => this.role() === 'CLIENT');
  readonly estLivreur = computed(() => this.role() === 'LIVREUR');

  constructor() {
    this.restaurerSession();
  }

  /** Jeton à envoyer dans l'en-tête Authorization (utilisé par l'intercepteur, à l'étape suivante). */
  get token(): string | null {
    return this.jeton();
  }

  connecter(requete: ConnexionRequete): Observable<ConnexionReponse> {
    return this.http
      .post<ConnexionReponse>(`${this.url}/login`, requete)
      .pipe(tap((reponse) => this.ouvrirSession(reponse)));
  }

  inscrire(requete: InscriptionRequete): Observable<Utilisateur> {
    return this.http.post<Utilisateur>(`${this.url}/register`, requete);
  }

  deconnecter(): void {
    this.fermerSession();
    this.router.navigateByUrl('/');
  }

  /** Vrai si un jeton est présent ET non expiré (utile pour les gardes de routes). */
  sessionValide(): boolean {
    const claims = this.claims();
    if (!claims || estExpire(claims)) {
      if (claims) this.expirer();
      return false;
    }
    return true;
  }

  private ouvrirSession(reponse: ConnexionReponse): void {
    const claims = decoderJwt(reponse.token);
    if (!claims) {
      throw new Error('Jeton invalide reçu du serveur');
    }
    this.jeton.set(reponse.token);
    this.utilisateur.set(reponse.utilisateur);
    ecrireStockage(CLE_TOKEN, reponse.token);
    ecrireStockage(CLE_UTILISATEUR, JSON.stringify(reponse.utilisateur));
    this.programmerExpiration(claims);
  }

  private restaurerSession(): void {
    const jeton = lireStockage(CLE_TOKEN);
    const claims = jeton ? decoderJwt(jeton) : null;

    if (!jeton || !claims || estExpire(claims)) {
      effacerStockage(CLE_TOKEN);
      effacerStockage(CLE_UTILISATEUR);
      return;
    }
    this.jeton.set(jeton);
    this.utilisateur.set(this.lireUtilisateurStocke());
    this.programmerExpiration(claims);
  }

  private lireUtilisateurStocke(): Utilisateur | null {
    const brut = lireStockage(CLE_UTILISATEUR);
    if (!brut) return null;
    try {
      return JSON.parse(brut) as Utilisateur;
    } catch {
      return null;
    }
  }

  private fermerSession(): void {
    this.annulerMinuteur();
    this.jeton.set(null);
    this.utilisateur.set(null);
    effacerStockage(CLE_TOKEN);
    effacerStockage(CLE_UTILISATEUR);
  }

  private programmerExpiration(claims: JwtClaims): void {
    this.annulerMinuteur();
    const reste = claims.exp * 1000 - Date.now();
    if (reste <= 0) {
      this.expirer();
      return;
    }
    // setTimeout est limité à ~24 jours : on re-vérifie à l'échéance
    this.minuteur = setTimeout(() => this.sessionValide(), Math.min(reste, 2_000_000_000));
  }

  private annulerMinuteur(): void {
    if (this.minuteur !== null) {
      clearTimeout(this.minuteur);
      this.minuteur = null;
    }
  }

  private expirer(): void {
    this.fermerSession();
    this.router.navigate(['/connexion'], { queryParams: { session: 'expiree' } });
  }
}