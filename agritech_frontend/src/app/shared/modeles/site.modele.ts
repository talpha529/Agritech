
/**
 * Statuts possibles d'un site agricole.
 */
export type StatutSite = 'ACTIF' | 'INACTIF';

/**
 * Modèle correspondant au SiteDTO du backend Spring Boot.
 */
export interface Site {

  idSite?: number;

  nom: string;

  code: string;

  description?: string;

  latitude: number;

  longitude: number;

  geometrieGeoJson?: string | null;

  statut?: StatutSite;

  dateCreation?: string;
}

/**
 * Modèle utilisé pour créer un site.
 */
export interface SiteCreation {

  nom: string;

  code: string;

  description?: string;

  latitude: number;

  longitude: number;

  geometrieGeoJson?: string | null;
}

/**
 * Modèle utilisé pour modifier un site.
 */
export interface SiteModification extends SiteCreation {

  statut?: StatutSite;
}
