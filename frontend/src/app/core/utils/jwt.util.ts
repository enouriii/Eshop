import { Role } from '../models/auth.model';

export const ROLES: readonly Role[] = ['CLIENT', 'ADMIN', 'LIVREUR'];

export interface JwtClaims {
  sub: string; // e-mail
  role: Role;
  exp: number; // expiration, en secondes
  iat?: number;
  iss?: string;
}

/**
 * Lit le contenu d'un jeton. ATTENTION : la signature n'est PAS vérifiée ici
 * (Angular n'a pas le secret). À utiliser uniquement pour l'affichage.
 */
export function decoderJwt(token: string): JwtClaims | null {
  try {
    const [, corps] = token.split('.');
    if (!corps || token.split('.').length !== 3) return null;

    const base64 = corps.replace(/-/g, '+').replace(/_/g, '/');
    const rempli = base64 + '='.repeat((4 - (base64.length % 4)) % 4);
    const octets = Uint8Array.from(atob(rempli), (c) => c.charCodeAt(0));
    const charge = JSON.parse(new TextDecoder().decode(octets)) as Partial<JwtClaims>;

    if (
      typeof charge.sub !== 'string' ||
      typeof charge.exp !== 'number' ||
      !ROLES.includes(charge.role as Role)
    ) {
      return null;
    }
    return charge as JwtClaims;
  } catch {
    return null;
  }
}

export function estExpire(claims: JwtClaims, margeSecondes = 0): boolean {
  return claims.exp * 1000 <= Date.now() + margeSecondes * 1000;
}