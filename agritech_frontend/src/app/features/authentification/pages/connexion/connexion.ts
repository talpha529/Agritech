
import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { AuthentificationService } from '../../../../core/services/authentification.services';
import { Router, RouterLink } from '@angular/router';
@Component({
  selector: 'app-connexion',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './connexion.html',
  styleUrl: './connexion.css'
})
export class Connexion {

  private formBuilder = inject(FormBuilder);
  private authentificationService = inject(AuthentificationService);
  private router = inject(Router);

  chargement = false;
  erreur = '';

  // Gestion des deux étapes de connexion
  etapeOtp = false;
  tokenVerification = '';
  expirationSecondes = 0;

  formulaire = this.formBuilder.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', Validators.required],
    code: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]]
  });

  
seConnecter(): void {
  if (
    this.formulaire.controls.email.invalid ||
    this.formulaire.controls.motDePasse.invalid
  ) {
    this.formulaire.controls.email.markAsTouched();
    this.formulaire.controls.motDePasse.markAsTouched();
    return;
  }

  this.chargement = true;
  this.erreur = '';

  const informations = {
    email: this.formulaire.controls.email.value,
    motDePasse: this.formulaire.controls.motDePasse.value
  };

  this.authentificationService.connexion(informations).subscribe(
      {
        next: (reponse) => {
          this.chargement = false;
        
          this.authentificationService.enregistrerChallenge(
            reponse.tokenVerification,
            informations.email,
            reponse.expirationSecondes
          );
        
          this.router.navigate(['/verification-otp']);
        },
      });
}



verifierCode(): void {
  const controleCode = this.formulaire.controls.code;

  if (controleCode.invalid) {
    controleCode.markAsTouched();
    return;
  }

  this.chargement = true;
  this.erreur = '';

  this.authentificationService.verifierOtp({
    tokenVerification: this.tokenVerification,
    code: controleCode.value
  }).subscribe({
    next: (reponse) => {
      console.log('Authentification OTP réussie :', reponse);

      this.chargement = false;

      if (reponse.role === 'ADMINISTRATEUR') {
        this.router.navigate(['/utilisateurs']);
      } else {
        this.erreur =
          'Authentification réussie. Votre espace de travail sera disponible prochainement.';
      }
    },

    error: (erreur) => {
      console.error('Erreur de vérification OTP :', erreur);

      this.chargement = false;

      if (erreur.status === 400 || erreur.status === 401) {
        this.erreur = 'Code de vérification incorrect ou expiré.';
      } else {
        this.erreur = 'Une erreur est survenue lors de la vérification.';
      }
    }
  });
}


  revenirConnexion(): void {
    this.etapeOtp = false;
    this.tokenVerification = '';
    this.formulaire.controls.code.reset('');
    this.erreur = '';
  }
}
