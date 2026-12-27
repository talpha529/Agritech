import { Component, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { UtilisateurService } from '../../../../core/services/utilisateur.services';
import { UtilisateurCreation } from '../../../../shared/modeles/utilisateur-creation.modele';

@Component({
  selector: 'app-ajout-utilisateur',
  imports: [ReactiveFormsModule],
  templateUrl: './ajout-utilisateur.html',
  styleUrl: './ajout-utilisateur.css',
})
export class AjoutUtilisateur {

  private formBuilder = inject(FormBuilder).nonNullable;
  private utilisateurService = inject(UtilisateurService);
  private routeur = inject(Router);

  chargement = false;
  messageErreur = '';
  messageSucces = '';

  formulaire = this.formBuilder.group({
    nom: ['', Validators.required],
    prenom: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    telephone: ['', Validators.required],

    nomRole: this.formBuilder.control<'TECHNICIEN' | 'AGRICULTEUR'>(
      'TECHNICIEN'
    ),

    // Informations agriculteur
    nomExploitation: [''],
    adresse: [''],
    localisation: [''],

    // Informations technicien
    specialite: [''],
    fonction: [''],
    organisme: ['']
  });

  constructor() {
    this.changerRole();
  }

  changerRole(): void {

    const role = this.formulaire.controls.nomRole.value;

    const champsAgriculteur = [
      this.formulaire.controls.nomExploitation,
      this.formulaire.controls.adresse,
      this.formulaire.controls.localisation
    ];

    const champsTechnicien = [
      this.formulaire.controls.specialite,
      this.formulaire.controls.fonction,
      this.formulaire.controls.organisme
    ];

    if (role === 'AGRICULTEUR') {

      champsAgriculteur.forEach(champ => {
        champ.setValidators(Validators.required);
        champ.updateValueAndValidity();
      });

      champsTechnicien.forEach(champ => {
        champ.clearValidators();
        champ.updateValueAndValidity();
      });

    } else {

      champsTechnicien.forEach(champ => {
        champ.setValidators(Validators.required);
        champ.updateValueAndValidity();
      });

      champsAgriculteur.forEach(champ => {
        champ.clearValidators();
        champ.updateValueAndValidity();
      });
    }
  }

  creerUtilisateur(): void {

    this.messageErreur = '';
    this.messageSucces = '';

    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }

    const valeurs = this.formulaire.getRawValue();

    const informations: UtilisateurCreation = {
      nom: valeurs.nom.trim(),
      prenom: valeurs.prenom.trim(),
      email: valeurs.email.trim(),
      telephone: valeurs.telephone.trim(),
      nomRole: valeurs.nomRole
    };

    if (valeurs.nomRole === 'AGRICULTEUR') {

      informations.nomExploitation = valeurs.nomExploitation.trim();
      informations.adresse = valeurs.adresse.trim();
      informations.localisation = valeurs.localisation.trim();

    } else {

      informations.specialite = valeurs.specialite.trim();
      informations.fonction = valeurs.fonction.trim();
      informations.organisme = valeurs.organisme.trim();
    }

    this.chargement = true;

    this.utilisateurService.creerParAdministrateur(informations).subscribe({

      next: () => {

        this.chargement = false;

        this.messageSucces =
          'Utilisateur créé avec succès. Une invitation a été envoyée par e-mail.';

        this.formulaire.reset({
          nom: '',
          prenom: '',
          email: '',
          telephone: '',
          nomRole: 'TECHNICIEN',
          nomExploitation: '',
          adresse: '',
          localisation: '',
          specialite: '',
          fonction: '',
          organisme: ''
        });

        this.changerRole();
      },

      error: (erreur) => {

        this.chargement = false;

        this.messageErreur =
          typeof erreur.error === 'string'
            ? erreur.error
            : erreur.error?.message || 'Une erreur est survenue lors de la création du compte.';
      }
    });
  }

  retourListe(): void {
    this.routeur.navigate(['/utilisateurs']);
  }
}