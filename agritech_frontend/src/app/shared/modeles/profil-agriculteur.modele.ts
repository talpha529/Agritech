export interface ProfilAgriculteur {
  idProfilAgriculteur: number;
  nomExploitation: string | null;
  adresse: string | null;
  localisation: string | null;

  idUtilisateur: number;
  nom: string;
  prenom: string;
  email: string;
}