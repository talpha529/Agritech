
import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthentificationService } from '../../../../core/services/authentification.services';

@Component({
  selector: 'app-verification-otp',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './verification-otp.html',
  styleUrl: './verification-otp.css'
})
export class VerificationOtp implements OnInit, OnDestroy {

  private formBuilder = inject(FormBuilder);
  private authentificationService = inject(AuthentificationService);
  private router = inject(Router);

  chargement = false;
  erreur = '';
  emailMasque = '';

  tokenVerification = '';
  tempsRestant = 0;
  private intervalle: ReturnType<typeof setInterval> | null = null;

  formulaire = this.formBuilder.nonNullable.group({
    code: ['', [
      Validators.required,
      Validators.pattern(/^\d{6}$/)
    ]]
  });

  ngOnInit(): void {
    const challenge = this.authentificationService.obtenirChallenge();

    if (!challenge) {
      this.router.navigate(['/connexion']);
      return;
    }

    this.tokenVerification = challenge.tokenVerification;
    this.emailMasque = this.masquerEmail(challenge.email);

    const dureeEcoulee = Math.floor(
      (Date.now() - challenge.dateEnregistrement) / 1000
    );

    this.tempsRestant = Math.max(
      0,
      challenge.expirationSecondes - dureeEcoulee
    );

    if (this.tempsRestant <= 0) {
      this.erreur = 'Votre code a expiré. Veuillez vous reconnecter.';
      return;
    }

    this.demarrerCompteARebours();
  }

  ngOnDestroy(): void {
    this.arreterCompteARebours();
  }

  masquerEmail(email: string): string {
    const [identifiant, domaine] = email.split('@');

    if (!domaine) {
      return email;
    }

    const debut = identifiant.substring(0, 1);
    return `${debut}${'•'.repeat(Math.min(identifiant.length - 1, 6))}@${domaine}`;
  }

  demarrerCompteARebours(): void {
    this.intervalle = setInterval(() => {
      if (this.tempsRestant > 0) {
        this.tempsRestant--;
      } else {
        this.arreterCompteARebours();
        this.erreur = 'Votre code a expiré. Veuillez vous reconnecter.';
      }
    }, 1000);
  }

  arreterCompteARebours(): void {
    if (this.intervalle !== null) {
      clearInterval(this.intervalle);
      this.intervalle = null;
    }
  }

  obtenirTempsFormate(): string {
    const minutes = Math.floor(this.tempsRestant / 60);
    const secondes = this.tempsRestant % 60;

    return `${String(minutes).padStart(2, '0')}:${String(secondes).padStart(2, '0')}`;
  }

  verifierCode(): void {
    if (this.tempsRestant <= 0) {
      this.erreur = 'Votre code a expiré. Veuillez vous reconnecter.';
      return;
    }

    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }

    this.chargement = true;
    this.erreur = '';

    this.authentificationService.verifierOtp({
      tokenVerification: this.tokenVerification,
      code: this.formulaire.controls.code.value
    }).subscribe({
      next: (reponse) => {
        this.chargement = false;
        this.arreterCompteARebours();

        if (reponse.role === 'ADMINISTRATEUR') {
          this.router.navigate(['/utilisateurs']);
        } else {
          this.router.navigate(['/connexion']);
        }
      },
      error: (erreur) => {
        this.chargement = false;

        if (erreur.status === 400 || erreur.status === 401) {
          this.erreur = 'Code incorrect ou expiré. Vérifiez votre saisie.';
        } else {
          this.erreur = 'Une erreur est survenue lors de la vérification.';
        }
      }
    });
  }

  changerCompte(): void {
    this.arreterCompteARebours();
    this.authentificationService.nettoyerChallenge();
    this.router.navigate(['/connexion']);
  }
}
