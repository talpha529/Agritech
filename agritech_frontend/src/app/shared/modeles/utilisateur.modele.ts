
export interface Utilisateur {
  idUtilisateur: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
  dateCreation: string;
  statut: 'EN_ATTENTE' | 'ACTIF' | 'DESACTIVE' | 'BLOQUE';
  role: 'ADMINISTRATEUR' | 'TECHNICIEN' | 'AGRICULTEUR';
}
