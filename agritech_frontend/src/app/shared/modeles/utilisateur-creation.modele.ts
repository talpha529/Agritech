
export interface UtilisateurCreation {
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
  nomRole: 'TECHNICIEN' | 'AGRICULTEUR';

  // Informations du profil agriculteur
  nomExploitation?: string;
  adresse?: string;
  localisation?: string;

  // Informations du profil technicien
  specialite?: string;
  fonction?: string;
  organisme?: string;
}
