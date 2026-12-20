// Format des erreurs renvoyées par GestionnaireErreurs (Spring Boot)
export interface ErreurApi {
  horodatage: string;
  status: number;
  erreur: string;
  message: string;
  chemin: string;
  details: Record<string, string>;
}