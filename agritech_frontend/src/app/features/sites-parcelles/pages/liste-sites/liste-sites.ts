
import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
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

  sites: Site[] = [];

  recherche = '';
  statutFiltre = 'TOUS';

  chargement = false;
  erreur = '';

  ngOnInit(): void {
    this.chargerSites();
  }

  // Charger les sites depuis le backend
  chargerSites(): void {

    this.chargement = true;
    this.erreur = '';

    this.siteService.obtenirTous().subscribe({

      next: (reponse) => {
        this.sites = reponse;
        this.chargement = false;
      },

      error: (erreur) => {
        console.error('Erreur lors du chargement des sites :', erreur);

        this.erreur =
          'Impossible de récupérer les sites. Vérifiez votre connexion au serveur.';

        this.chargement = false;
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
