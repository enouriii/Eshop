export type Role = 'CLIENT' | 'ADMIN' | 'LIVREUR';

export interface Utilisateur {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string | null;
  role: Role;
}

export interface ConnexionRequete {
  email: string;
  motDePasse: string;
}

export interface InscriptionRequete {
  nom: string;
  prenom: string;
  email: string;
  motDePasse: string;
  telephone: string | null;
}

export interface ConnexionReponse {
  token: string;
  type: string;
  expiresIn: number;
  utilisateur: Utilisateur;
}