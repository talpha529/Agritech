import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { SiteService } from '../../../../core/services/site.services';
import { Site } from '../../../../shared/modeles/site.modele';

@Component({
  selector: 'app-liste-sites',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './liste-sites.html',
  styleUrl: './liste-sites.css'
})
export class ListeSites implements OnInit {

  private siteService = inject(SiteService);
  private cdr = inject(ChangeDetectorRef);

  sites: Site[] = [];

  recherche = '';
  statutFiltre = 'TOUS';

  chargement = false;
  erreur = '';
  messageSucces = '';

  desactivationEnCours: number | null = null;

  ngOnInit(): void {
    this.chargerSites();
  }

  // Charger les sites depuis le backend
  chargerSites(): void {
    if (this.chargement) {
      return;
    }

    this.chargement = true;
    this.erreur = '';

    this.siteService.obtenirTous().subscribe({

      next: (reponse) => {
        this.sites = reponse;
        this.chargement = false;
        this.cdr.markForCheck();
      },

      error: (erreur: HttpErrorResponse) => {
        console.error('Erreur lors du chargement des sites :', erreur);

        if (erreur.status === 401) {
          this.erreur = 'Votre session a expiré. Veuillez vous reconnecter.';
        } else if (erreur.status === 403) {
          this.erreur = "Vous n'êtes pas autorisé à consulter les sites.";
        } else if (erreur.status === 404) {
          this.erreur = 'La ressource demandée est introuvable.';
        } else if (erreur.status >= 500) {
          this.erreur = 'Une erreur serveur est survenue. Veuillez réessayer ultérieurement.';
        } else {
          this.erreur =
            'Impossible de récupérer les sites. Vérifiez votre connexion au serveur.';
        }

        this.chargement = false;
        this.cdr.markForCheck();
      }

    });
  }

  // Désactiver un site
  desactiverSite(site: Site): void {

    if (!site.idSite || site.statut !== 'ACTIF') {
      return;
    }

    const confirmation = window.confirm(
      `Voulez-vous vraiment désactiver le site "${site.nom}" ?\n\n` +
      'Le site et ses parcelles seront conservés dans la base de données.'
    );

    if (!confirmation) {
      return;
    }

    this.desactivationEnCours = site.idSite;
    this.erreur = '';
    this.messageSucces = '';

    this.siteService.desactiverSite(site.idSite).subscribe({

      next: () => {
        this.messageSucces =
          `Le site "${site.nom}" a été désactivé avec succès.`;

        this.desactivationEnCours = null;

        // Recharger les sites et actualiser les statistiques
        this.chargerSites();
      },

      error: (erreur: HttpErrorResponse) => {
        console.error('Erreur lors de la désactivation du site :', erreur);

        if (erreur.status === 401) {
          this.erreur = 'Votre session a expiré. Veuillez vous reconnecter.';
        } else if (erreur.status === 403) {
          this.erreur = "Vous n'êtes pas autorisé à désactiver ce site.";
        } else if (erreur.status === 404) {
          this.erreur = 'Le site demandé est introuvable.';
        } else if (erreur.status >= 500) {
          this.erreur = 'Une erreur serveur est survenue pendant la désactivation.';
        } else {
          this.erreur = erreur.error?.message ||
            'Impossible de désactiver ce site.';
        }

        this.desactivationEnCours = null;
        this.cdr.markForCheck();
      }

    });
  }

  // Filtrer les sites selon la recherche et le statut
  get sitesFiltres(): Site[] {

    return this.sites.filter(site => {

      const recherche = this.recherche
        .trim()
        .toLowerCase();

      const correspondRecherche =
        site.nom.toLowerCase().includes(recherche) ||
        site.code.toLowerCase().includes(recherche);

      const correspondStatut =
        this.statutFiltre === 'TOUS' ||
        site.statut === this.statutFiltre;

      return correspondRecherche && correspondStatut;
    });
  }

  // Nombre de sites actifs
  get nombreSitesActifs(): number {
    return this.sites.filter(
      site => site.statut === 'ACTIF'
    ).length;
  }

  // Nombre de sites inactifs
  get nombreSitesInactifs(): number {
    return this.sites.filter(
      site => site.statut === 'INACTIF'
    ).length;
  }
}