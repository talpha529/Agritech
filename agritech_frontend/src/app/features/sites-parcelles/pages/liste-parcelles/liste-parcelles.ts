
import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { ParcelleService } from '../../../../core/services/parcelle.services';
import { SiteService } from '../../../../core/services/site.services';

import { Parcelle } from '../../../../shared/modeles/parcelle.modele';
import { Site } from '../../../../shared/modeles/site.modele';

@Component({
  selector: 'app-liste-parcelles',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './liste-parcelles.html',
  styleUrl: './liste-parcelles.css'
})
export class ListeParcelles implements OnInit {

  private parcelleService = inject(ParcelleService);
  private siteService = inject(SiteService);
  private cdr = inject(ChangeDetectorRef);

  parcelles: Parcelle[] = [];
  sites: Site[] = [];

  recherche = '';
  statutFiltre = '';
  siteFiltre = '';

  chargement = false;
  erreur = '';

  ngOnInit(): void {
    this.chargerParcelles();
    this.chargerSites();
  }

  chargerParcelles(): void {
    if (this.chargement) {
      return;
    }

    this.chargement = true;
    this.erreur = '';

    this.parcelleService.obtenirToutes().subscribe({
      next: (reponse: Parcelle[]) => {
        console.log('Parcelles récupérées :', reponse);

        this.parcelles = reponse;
        this.chargement = false;
        this.cdr.markForCheck();
      },
      error: (erreur: HttpErrorResponse) => {
        console.error('Erreur de chargement des parcelles :', erreur);

        this.erreur = this.extraireMessageErreur(
          erreur,
          'Impossible de charger les parcelles agricoles.'
        );

        this.chargement = false;
        this.cdr.markForCheck();
      }
    });
  }

  chargerSites(): void {
    this.siteService.obtenirTous().subscribe({
      next: (reponse: Site[]) => {
        this.sites = reponse;
        this.cdr.markForCheck();
      },
      error: () => {
        console.error('Impossible de charger les sites.');
        this.cdr.markForCheck();
      }
    });
  }

  private extraireMessageErreur(
    erreur: HttpErrorResponse,
    messageParDefaut: string
  ): string {
    if (erreur.status === 401) {
      return 'Votre session a expiré. Veuillez vous reconnecter.';
    }

    if (erreur.status === 403) {
      return "Vous n'êtes pas autorisé à consulter les parcelles.";
    }

    if (erreur.status === 404) {
      return 'La ressource demandée est introuvable.';
    }

    if (erreur.status >= 500) {
      return 'Une erreur serveur est survenue. Veuillez réessayer ultérieurement.';
    }

    return erreur.error?.message || messageParDefaut;
  }
  desactivationEnCours: number | null = null;
  messageSucces = '';

  get parcellesFiltrees(): Parcelle[] {
    return this.parcelles.filter(parcelle => {

      const recherche = this.recherche.toLowerCase().trim();

      const correspondRecherche =
        parcelle.nom.toLowerCase().includes(recherche) ||
        (parcelle.nomSite ?? '').toLowerCase().includes(recherche);

      const correspondStatut =
        !this.statutFiltre ||
        parcelle.statut === this.statutFiltre;

      const correspondSite =
        !this.siteFiltre ||
        parcelle.idSite === Number(this.siteFiltre);

      return correspondRecherche &&
             correspondStatut &&
             correspondSite;
    });
  }

  get nombreParcellesActives(): number {
    return this.parcelles.filter(p => p.statut === 'ACTIVE').length;
  }

  get nombreParcellesInactives(): number {
    return this.parcelles.filter(p => p.statut === 'INACTIVE').length;
  }

  get superficieTotale(): number {
    return this.parcelles
      .filter(p => p.statut === 'ACTIVE')
      .reduce((total, parcelle) => total + (parcelle.superficie ?? 0), 0);
  }

  reinitialiserFiltres(): void {
    this.recherche = '';
    this.statutFiltre = '';
    this.siteFiltre = '';
  }

  desactiverParcelle(parcelle: Parcelle): void {
     if (!parcelle.idParcelle || parcelle.statut !== 'ACTIVE') {
       return;
     }
   
     const confirmation = window.confirm(
       `Voulez-vous vraiment désactiver la parcelle "${parcelle.nom}" ?`
     );
   
     if (!confirmation) {
       return;
     }
   
     this.desactivationEnCours = parcelle.idParcelle;
     this.erreur = '';
     this.messageSucces = '';
   
     this.parcelleService.desactiverParcelle(parcelle.idParcelle).subscribe({
       next: () => {
         this.messageSucces = `La parcelle "${parcelle.nom}" a été désactivée avec succès.`;
   
         this.desactivationEnCours = null;
   
         // Actualiser le tableau et les statistiques
         this.chargerParcelles();
       },
       error: (erreur: HttpErrorResponse) => {
         console.error('Erreur de désactivation :', erreur);
   
         this.erreur = this.extraireMessageErreur(
           erreur,
           'Impossible de désactiver cette parcelle.'
         );
   
         this.desactivationEnCours = null;
         this.cdr.markForCheck();
       }
     });
   }
}
