import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { UtilisateurService } from '../../../../core/services/utilisateur.services';
import { Utilisateur } from '../../../../shared/modeles/utilisateur.modele';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-liste-utilisateurs',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './liste-utilisateurs.html',
  styleUrl: './liste-utilisateurs.css'
})
export class ListeUtilisateurs implements OnInit {

  // Injection du service utilisateur
  private utilisateurService = inject(UtilisateurService);
  private routeur = inject(Router);
  // Liste des utilisateurs récupérés depuis le backend
  listeUtilisateurs = signal<Utilisateur[]>([]);

  // État du chargement
  chargement = signal<boolean>(false);

  // Gestion des erreurs
  erreur = signal<string | null>(null);

  // Critères de recherche et de filtrage
recherche = signal<string>('');
filtreRole = signal<string>('');
filtreStatut = signal<string>('');

      // Statistiques des utilisateurs
    nombreTotal = computed(() => this.listeUtilisateurs().length);

    nombreAgriculteurs = computed(() =>
      this.listeUtilisateurs().filter(
        utilisateur => utilisateur.role === 'AGRICULTEUR'
      ).length
    );

    nombreTechniciens = computed(() =>
      this.listeUtilisateurs().filter(
        utilisateur => utilisateur.role === 'TECHNICIEN'
      ).length
    );

  ngOnInit(): void {
    this.chargerUtilisateurs();
  }

  chargerUtilisateurs(): void {

    this.chargement.set(true);
    this.erreur.set(null);

    this.utilisateurService.obtenirTous().subscribe({

      next: (utilisateurs) => {
        this.listeUtilisateurs.set(utilisateurs);
        this.chargement.set(false);
      },

      error: (erreur) => {
        console.error('Erreur lors du chargement des utilisateurs :', erreur);

        this.erreur.set(
          'Impossible de récupérer la liste des utilisateurs.'
        );

        this.chargement.set(false);
      }
      

    });
  }
  utilisateursFiltres = computed(() => {

    const texteRecherche = this.recherche()
      .trim()
      .toLocaleLowerCase('fr');
  
    const roleSelectionne = this.filtreRole();
    const statutSelectionne = this.filtreStatut();
  
    return this.listeUtilisateurs().filter(utilisateur => {
  
      // Regrouper le nom et le prénom
      const nomComplet =
        `${utilisateur.prenom} ${utilisateur.nom}`.toLocaleLowerCase('fr');
  
      const nomInverse =
        `${utilisateur.nom} ${utilisateur.prenom}`.toLocaleLowerCase('fr');
  
      const email = utilisateur.email.toLocaleLowerCase('fr');
      const telephone = utilisateur.telephone.toLowerCase();
  
      // Vérifier la recherche
      const correspondRecherche =
        nomComplet.includes(texteRecherche) ||
        nomInverse.includes(texteRecherche) ||
        email.includes(texteRecherche) ||
        telephone.includes(texteRecherche);
  
      // Vérifier le rôle
      const correspondRole =
        !roleSelectionne || utilisateur.role === roleSelectionne;
  
      // Vérifier le statut
      const correspondStatut =
        !statutSelectionne || utilisateur.statut === statutSelectionne;
  
      return correspondRecherche && correspondRole && correspondStatut;
  
    });
  
  });
  // Configuration de la pagination
taillePage = 5;

// Numéro de la page actuelle
pageActuelle = signal<number>(1);

// Nombre total de pages
nombrePages = computed(() =>
  Math.max(1, Math.ceil(
    this.utilisateursFiltres().length / this.taillePage
  ))
);

// Numéro de page effectif
pageAffichee = computed(() =>
  Math.min(this.pageActuelle(), this.nombrePages())
);

// Utilisateurs affichés sur la page actuelle
utilisateursPagines = computed(() => {

  const debut = (this.pageAffichee() - 1) * this.taillePage;
  const fin = debut + this.taillePage;

  return this.utilisateursFiltres().slice(debut, fin);

});
// Passer à la page précédente
pagePrecedente(): void {
  if (this.pageAffichee() > 1) {
    this.pageActuelle.update(page => page - 1);
  }
}

// Passer à la page suivante
pageSuivante(): void {
  if (this.pageAffichee() < this.nombrePages()) {
    this.pageActuelle.update(page => page + 1);
  }
}
// Identifiant de l'utilisateur dont le menu est ouvert
menuUtilisateurOuvert = signal<number | null>(null);
// Ouvrir ou fermer le menu d'un utilisateur
basculerMenuUtilisateur(idUtilisateur: number): void {

  if (this.menuUtilisateurOuvert() === idUtilisateur) {
    this.menuUtilisateurOuvert.set(null);
  } else {
    this.menuUtilisateurOuvert.set(idUtilisateur);
  }

}
consulterUtilisateur(idUtilisateur: number): void {
  this.fermerMenuUtilisateur();
  this.routeur.navigate(['/utilisateurs', idUtilisateur]);
}

modifierUtilisateur(idUtilisateur: number): void {
  this.fermerMenuUtilisateur();
  console.log('Modifier utilisateur :', idUtilisateur);
}

desactiverUtilisateur(idUtilisateur: number): void {
  this.fermerMenuUtilisateur();
  console.log('Désactiver utilisateur :', idUtilisateur);
}

// Fermer le menu
fermerMenuUtilisateur(): void {
  this.menuUtilisateurOuvert.set(null);
}
}