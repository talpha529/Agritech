
import { Component, inject } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { UtilisateurService } from '../../../../core/services/utilisateur.services';
import { InscriptionAgriculteur as InscriptionAgriculteurRequest } from '../../../../shared/modeles/inscription-agriculteur.modele';
// Vérification de la confirmation du mot de passe
const verifierMotsDePasse: ValidatorFn = (
  groupe: AbstractControl
): ValidationErrors | null => {
  const motDePasse = groupe.get('motDePasse')?.value;
  const confirmation = groupe.get('confirmationMotDePasse')?.value;

  if (!motDePasse || !confirmation) {
    return null;
  }

  return motDePasse === confirmation
    ? null
    : { motsDePasseDifferents: true };
};

@Component({
  selector: 'app-inscription-agriculteur',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './inscription-agriculteur.html',
  styleUrl: './inscription-agriculteur.css'
})
export class InscriptionAgriculteur {

  private formBuilder = inject(FormBuilder).nonNullable;
  private utilisateurService = inject(UtilisateurService);
  private routeur = inject(Router);

  chargement = false;
  messageErreur = '';
  inscriptionReussie = false;

  afficherMotDePasse = false;
  afficherConfirmation = false;

  formulaire = this.formBuilder.group({

    prenom: ['', Validators.required],
    nom: ['', Validators.required],

    email: ['', [Validators.required, Validators.email]],
    telephone: ['', Validators.required],

    localisation: ['', Validators.required],
    nomExploitation: ['', Validators.required],
    adresse: ['', Validators.required],

    motDePasse: ['', [
      Validators.required,
      Validators.minLength(8)
    ]],

    confirmationMotDePasse: ['', Validators.required],

    accepterConditions: [false, Validators.requiredTrue]

  }, {
    validators: verifierMotsDePasse
  });

  creerCompte(): void {

    this.messageErreur = '';

    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }

    const valeurs = this.formulaire.getRawValue();

    const informations: InscriptionAgriculteurRequest = {
      prenom: valeurs.prenom.trim(),
      nom: valeurs.nom.trim(),
      email: valeurs.email.trim(),
      telephone: valeurs.telephone.trim(),
      localisation: valeurs.localisation.trim(),
      nomExploitation: valeurs.nomExploitation.trim(),
      adresse: valeurs.adresse.trim(),
      motDePasse: valeurs.motDePasse,
      nomRole: 'AGRICULTEUR'
    };

    this.chargement = true;

    this.utilisateurService.inscrireAgriculteur(informations).subscribe({

      next: () => {
        this.chargement = false;
        this.inscriptionReussie = true;
        this.formulaire.reset();
      },

      error: (erreur: HttpErrorResponse) => {
        this.chargement = false;

        this.messageErreur =
          typeof erreur.error === 'string'
            ? erreur.error
            : erreur.error?.message ||
              "Une erreur est survenue pendant l'inscription.";
      }
    });
  }

  retournerConnexion(): void {
    this.routeur.navigate(['/connexion']);
  }
}
