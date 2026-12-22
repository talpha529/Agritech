
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DatePipe } from '@angular/common';
import { UtilisateurService } from '../../../../core/services/utilisateur.services';
import { ProfilService } from '../../../../core/services/profil';

import { Utilisateur } from '../../../../shared/modeles/utilisateur.modele';
import { ProfilAgriculteur } from '../../../../shared/modeles/profil-agriculteur.modele';
import { ProfilTechnicien } from '../../../../shared/modeles/profil-technicien.modele';

@Component({
  selector: 'app-fiche-utilisateur',
  imports: [DatePipe],
  templateUrl: './fiche-utilisateur.html',
  styleUrl: './fiche-utilisateur.css',
})
export class FicheUtilisateur implements OnInit {

  private route = inject(ActivatedRoute);
  private routeur = inject(Router);

  private utilisateurService = inject(UtilisateurService);
  private profilService = inject(ProfilService);

  utilisateur = signal<Utilisateur | null>(null);
  desactivationEnCours = signal<boolean>(false);
  profilAgriculteur = signal<ProfilAgriculteur | null>(null);
  profilTechnicien = signal<ProfilTechnicien | null>(null);
  
  chargement = signal<boolean>(true);
  erreur = signal<string | null>(null);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    if (!id || isNaN(id)) {
      this.erreur.set('Identifiant utilisateur invalide.');
      this.chargement.set(false);
      return;
    }

    this.chargerUtilisateur(id);
  }

  chargerUtilisateur(id: number): void {
    this.chargement.set(true);
    this.erreur.set(null);

    this.utilisateurService.obtenirParId(id).subscribe({
      next: (utilisateur) => {
        this.utilisateur.set(utilisateur);

        if (utilisateur.role === 'AGRICULTEUR') {
          this.chargerProfilAgriculteur(id);
        } else if (utilisateur.role === 'TECHNICIEN') {
          this.chargerProfilTechnicien(id);
        } else {
          this.chargement.set(false);
        }
      },
      error: () => {
        this.erreur.set(
          'Impossible de récupérer les informations de cet utilisateur.'
        );
        this.chargement.set(false);
      }
    });
  }

  chargerProfilAgriculteur(id: number): void {
    this.profilService.obtenirProfilAgriculteur(id).subscribe({
      next: (profil) => {
        this.profilAgriculteur.set(profil);
        this.chargement.set(false);
      },
      error: () => {
        this.erreur.set(
          'Impossible de récupérer le profil de cet agriculteur.'
        );
        this.chargement.set(false);
      }
    });
  }

  chargerProfilTechnicien(id: number): void {
    this.profilService.obtenirProfilTechnicien(id).subscribe({
      next: (profil) => {
        this.profilTechnicien.set(profil);
        this.chargement.set(false);
      },
      error: () => {
        this.erreur.set(
          'Impossible de récupérer le profil de ce technicien.'
        );
        this.chargement.set(false);
      }
    });
  }

  retournerListe(): void {
    this.routeur.navigate(['/utilisateurs']);
  }

  
  
  desactiverUtilisateur(): void {
    const utilisateurActuel = this.utilisateur();
  
    // Vérifier que l'utilisateur existe et que son compte est actif
    if (!utilisateurActuel || utilisateurActuel.statut !== 'ACTIF') {
      return;
    }
  
    // Demander une confirmation
    const confirmation = window.confirm(
      `Voulez-vous vraiment désactiver le compte de ${utilisateurActuel.prenom} ${utilisateurActuel.nom} ?`
    );
  
    if (!confirmation) {
      return;
    }
  
    this.desactivationEnCours.set(true);
  
    this.utilisateurService
      .desactiverUtilisateur(utilisateurActuel.idUtilisateur)
      .subscribe({
        next: (utilisateurModifie) => {
          // Actualiser les données avec la réponse du backend
          this.utilisateur.set(utilisateurModifie);
  
          this.desactivationEnCours.set(false);
        },
        error: (erreur) => {
          console.error('Erreur de désactivation :', erreur);
  
          this.desactivationEnCours.set(false);
        }
      });
  }
  
modifierUtilisateur(): void {
  const id = this.utilisateur()?.idUtilisateur;

  if (id) {
    this.routeur.navigate(['/utilisateurs', id, 'modifier']);
  }
}


}
