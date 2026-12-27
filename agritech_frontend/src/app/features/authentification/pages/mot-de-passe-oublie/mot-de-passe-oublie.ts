import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { AuthentificationService } from '../../../../core/services/authentification.services';

const MESSAGE_CONFIRMATION_NEUTRE =
  'Si cette adresse correspond à un compte enregistré, un lien de réinitialisation sera envoyé. Vérifiez votre boîte de réception.';

@Component({
  selector: 'app-mot-de-passe-oublie',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './mot-de-passe-oublie.html',
  styleUrl: './mot-de-passe-oublie.css'
})
export class MotDePasseOublie {

  private formBuilder = inject(FormBuilder);
  private authentificationService = inject(AuthentificationService);

  chargement = signal<boolean>(false);
  messageConfirmation = signal<string>('');
  erreur = signal<string>('');

  formulaire = this.formBuilder.nonNullable.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]]
  });

  envoyerDemande(): void {
    if (this.chargement()) {
      return;
    }

    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }

    this.chargement.set(true);
    this.erreur.set('');
    this.messageConfirmation.set('');

    const email = this.formulaire.controls.email.value.trim();

    this.authentificationService
      .demanderReinitialisationMotDePasse({ email })
      .subscribe({
        next: (reponse) => {
          this.chargement.set(false);
          this.messageConfirmation.set(
            reponse?.message?.trim() || MESSAGE_CONFIRMATION_NEUTRE
          );
          this.formulaire.reset({ email: '' });
        },
        error: (erreur: HttpErrorResponse) => {
          this.chargement.set(false);

          if (erreur.status === 400) {
            this.erreur.set('Veuillez saisir une adresse e-mail valide.');
          } else if (erreur.status === 429) {
            this.erreur.set(
              'Trop de demandes effectuées. Veuillez réessayer dans quelques minutes.'
            );
          } else {
            this.erreur.set(
              'Une erreur est survenue lors de l’envoi de la demande. Veuillez réessayer.'
            );
          }
        }
      });
  }
}
