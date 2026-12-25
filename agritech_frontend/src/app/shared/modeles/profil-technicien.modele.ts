export interface ProfilTechnicien {
  idProfilTechnicien: number;
  specialite: string | null;
  fonction: string | null;
  organisme: string | null;

  idUtilisateur: number;
  nom: string;
  prenom: string;
  email: string;
}