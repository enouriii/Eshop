/**
 * Adresse affichable pour l'image d'un produit.
 * - adresse http(s) : utilisée telle quelle ;
 * - chemin /images/... : fichier du site Angular (dossier public) ;
 * - tout autre contenu (valeur vide, texte inattendu) : pas d'image.
 */
export function urlImage(imageUrl: string | null | undefined): string | null {
  if (!imageUrl) return null;
  const valeur = imageUrl.trim();
  if (/^https?:\/\//i.test(valeur) || valeur.startsWith('/images/')) {
    return valeur;
  }
  return null;
}