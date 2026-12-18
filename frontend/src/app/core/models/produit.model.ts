// Ce que l'API renvoie
export interface Produit {
  id: number;
  nom: string;
  description: string | null;
  prix: number;
  stock: number;
  imageUrl: string | null;
  actif: boolean;
  categorieId: number;
  categorieNom: string;
}

// Ce qu'on envoie pour créer ou modifier un produit
export interface ProduitSaisie {
  nom: string;
  description?: string | null;
  prix: number;
  stock: number;
  imageUrl?: string | null;
  actif?: boolean;
  categorieId: number;
}