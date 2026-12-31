
import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { ParcelleService } from '../../../../core/services/parcelle.services';
import { SiteService } from '../../../../core/services/site.services';

import { ParcelleCreation } from '../../../../shared/modeles/parcelle.modele';
import { Site } from '../../../../shared/modeles/site.modele';

@Component({
  selector: 'app-ajout-parcelle',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './ajout-parcelle.html',
  styleUrl: './ajout-parcelle.css'
})
export class AjoutParcelle implements OnInit {

  private parcelleService = inject(ParcelleService);
  private siteService = inject(SiteService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  sites: Site[] = [];

  parcelle: ParcelleCreation = {
     nom: '',
     description: '',
     geometrieGeoJson: '',
     idSite: 0
   };
   
   // L'administrateur saisit uniquement les coordonnées du contour.
   coordonneesContour = `[
     [ , ],
     [ , ],
     [ , ],
     [ , ],
   ]`;

  chargementSites = false;
  chargement = false;
  erreur = '';

  ngOnInit(): void {
    this.chargerSites();
  }

  chargerSites(): void {
    this.chargementSites = true;

    this.siteService.obtenirTous().subscribe({
      next: (reponse: Site[]) => {
        this.sites = reponse.filter(site => site.statut === 'ACTIF');
        this.chargementSites = false;
        this.cdr.markForCheck();
      },
      error: (erreur) => {
        console.error('Erreur lors du chargement des sites :', erreur);
        this.erreur = 'Impossible de charger les sites agricoles.';
        this.chargementSites = false;
        this.cdr.markForCheck();
      }
    });
  }

  enregistrerParcelle(): void {
    this.erreur = '';

    if (!this.parcelle.nom.trim()) {
      this.erreur = 'Le nom de la parcelle est obligatoire.';
      return;
    }

    if (!this.parcelle.idSite) {
      this.erreur = 'Veuillez sélectionner un site agricole.';
      return;
    }

    if (!this.parcelle.geometrieGeoJson.trim()) {
      this.erreur = 'La géométrie de la parcelle est obligatoire.';
      return;
    }

    let coordonnees: number[][];

try {
  const resultat: unknown = JSON.parse(this.coordonneesContour);

  if (
    !Array.isArray(resultat) ||
    resultat.length < 4 ||
    !resultat.every(
      (point: unknown) =>
        Array.isArray(point) &&
        point.length === 2 &&
        point.every(
          (valeur: unknown) =>
            typeof valeur === 'number' &&
            Number.isFinite(valeur)
        )
    )
  ) {
    this.erreur =
      'Saisissez au moins quatre coordonnées valides [longitude, latitude].';
    return;
  }

  coordonnees = resultat as number[][];

  const premierPoint = coordonnees[0];
  const dernierPoint = coordonnees[coordonnees.length - 1];

  if (
    premierPoint[0] !== dernierPoint[0] ||
    premierPoint[1] !== dernierPoint[1]
  ) {
    this.erreur =
      'Le dernier point doit être identique au premier pour fermer le contour.';
    return;
  }

  if (
    coordonnees.some(
      ([longitude, latitude]) =>
        longitude < -180 ||
        longitude > 180 ||
        latitude < -90 ||
        latitude > 90
    )
  ) {
    this.erreur = 'Certaines coordonnées géographiques sont invalides.';
    return;
  }

} catch {
  this.erreur = 'Le format des coordonnées est invalide.';
  return;
}

// Construction automatique du GeoJSON
this.parcelle.geometrieGeoJson = JSON.stringify({
  type: 'Polygon',
  coordinates: [coordonnees]
});
}
}
