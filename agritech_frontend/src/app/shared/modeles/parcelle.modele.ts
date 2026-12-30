
/**
 * Statuts possibles d'une parcelle agricole.
 */
export type StatutParcelle = 'ACTIVE' | 'INACTIVE';

/**
 * Modèle correspondant au ParcelleDTO du backend Spring Boot.
 */
export interface Parcelle {

  idParcelle?: number;

  nom: string;

  description?: string;

  superficie?: number;

  geometrieGeoJson?: string | null;

  statut?: StatutParcelle;

  dateCreation?: string;

  idSite: number;

  nomSite?: string;
}

/**
 * Modèle utilisé pour créer une parcelle.
 *
 * La superficie est calculée automatiquement
 * par le backend à partir de la géométrie.
 */
export interface ParcelleCreation {

  nom: string;

  description?: string;

  geometrieGeoJson: string;

  idSite: number;
}

/**
 * Modèle utilisé pour modifier une parcelle.
 */
export interface ParcelleModification extends ParcelleCreation {

  statut?: StatutParcelle;
}
