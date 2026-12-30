
import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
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
     this.chargement = true;
     this.erreur = '';
   
     this.parcelleService.obtenirToutes().subscribe({
       next: (reponse: Parcelle[]) => {
         console.log('Parcelles récupérées :', reponse);
   
         this.parcelles = reponse;
         this.chargement = false;
       },
       error: (erreur) => {
         console.error('Erreur de chargement des parcelles :', erreur);
   
         this.erreur =
           erreur.error?.message ||
           'Impossible de charger les parcelles agricoles.';
   
         this.chargement = false;
       }
     });
   }

  chargerSites(): void {
    this.siteService.obtenirTous().subscribe({
      next: (reponse: Site[]) => {
        this.sites = reponse;
      },
      error: () => {
        console.error('Impossible de charger les sites.');
      }
    });
  }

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
}
