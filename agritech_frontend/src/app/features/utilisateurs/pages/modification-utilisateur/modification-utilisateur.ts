
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { UtilisateurService } from '../../../../core/services/utilisateur.services';
import { Utilisateur } from '../../../../shared/modeles/utilisateur.modele';
import { UtilisateurModification } from '../../../../shared/modeles/utilisateur-modification.modele';

@Component({
  selector: 'app-modification-utilisateur',
  imports: [ReactiveFormsModule],
  templateUrl: './modification-utilisateur.html',
  styleUrl: './modification-utilisateur.css',
})
export class ModificationUtilisateur implements OnInit {

  private constructeurFormulaire = inject(FormBuilder);
  private route = inject(ActivatedRoute);
  private routeur = inject(Router);
  private utilisateurService = inject(UtilisateurService);

  utilisateur = signal<Utilisateur | null>(null);
  chargement = signal<boolean>(true);
  enregistrement = signal<boolean>(false);
  erreur = signal<string | null>(null);
  succes = signal<string | null>(null);

  formulaire = this.constructeurFormulaire.nonNullable.group({
    nom: ['', [Validators.required, Validators.maxLength(50)]],
    prenom: ['', [Validators.required, Validators.maxLength(50)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    telephone: ['', [Validators.required, Validators.maxLength(25)]]
  });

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
    this.utilisateurService.obtenirParId(id).subscribe({
      next: (utilisateur) => {
        this.utilisateur.set(utilisateur);

        this.formulaire.patchValue({
          nom: utilisateur.nom,
          prenom: utilisateur.prenom,
          email: utilisateur.email,
          telephone: utilisateur.telephone
        });

        this.chargement.set(false);
      },
      error: () => {
        this.erreur.set(
          'Impossible de récupérer les informations de cet utilisateur.'
        );
        this.chargement.set(false);
      }
    });
  }

  enregistrerModifications(): void {
    if (this.formulaire.invalid || this.enregistrement()) {
      this.formulaire.markAllAsTouched();
      return;
    }

    const utilisateurActuel = this.utilisateur();

    if (!utilisateurActuel) {
      return;
    }

    const informations: UtilisateurModification =
      this.formulaire.getRawValue();

    this.enregistrement.set(true);
    this.erreur.set(null);
    this.succes.set(null);

    this.utilisateurService.modifierUtilisateur(
      utilisateurActuel.idUtilisateur,
      informations
    ).subscribe({
      next: (utilisateurModifie) => {
        this.utilisateur.set(utilisateurModifie);
      
        this.succes.set(
          'Les informations ont été modifiées avec succès.'
        );
      
        this.enregistrement.set(false);
      
        this.routeur.navigate([
          '/utilisateurs',
          utilisateurModifie.idUtilisateur
        ]);
      },
      error: (erreur: HttpErrorResponse) => {
        console.error('Erreur lors de la modification :', erreur);
      
        this.erreur.set(this.extraireErreur(erreur));
        this.enregistrement.set(false);
      }
    });
  }

  private extraireErreur(erreur: HttpErrorResponse): string {
    const message = erreur.error?.message;

    if (typeof message === 'string' && message.trim()) {
      return message;
    }

    if (erreur.status === 400) {
      return 'Les informations saisies sont invalides. Vérifiez les champs.';
    }

    if (erreur.status === 409) {
      return 'Cette adresse e-mail ou ce numéro de téléphone est déjà utilisé.';
    }

    return 'Une erreur est survenue lors de la modification du compte.';
  }

  retournerFiche(): void {
    const id = this.utilisateur()?.idUtilisateur;

    if (id) {
      this.routeur.navigate(['/utilisateurs', id]);
    } else {
      this.routeur.navigate(['/utilisateurs']);
    }
  }
}
