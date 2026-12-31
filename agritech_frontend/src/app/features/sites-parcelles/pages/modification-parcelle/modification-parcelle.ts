
import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { ParcelleService } from '../../../../core/services/parcelle.services';
import { SiteService } from '../../../../core/services/site.services';

import {
  Parcelle,
  ParcelleModification
} from '../../../../shared/modeles/parcelle.modele';

import { Site } from '../../../../shared/modeles/site.modele';

@Component({
  selector: 'app-modification-parcelle',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './modification-parcelle.html',
  styleUrl: './modification-parcelle.css'
})
export class ModificationParcelle implements OnInit {

  private parcelleService = inject(ParcelleService);
  private siteService = inject(SiteService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  idParcelle!: number;

  sites: Site[] = [];
  chargementInitial = true;
  parcelleChargee = false;
  chargementSites = false;
  chargement = false;
  erreur = '';

  parcelle: ParcelleModification = {
    nom: '',
    description: '',
    geometrieGeoJson: '',
    idSite: 0,
    statut: 'ACTIVE'
  };

  coordonneesContour = '';

  ngOnInit(): void {
    this.idParcelle = Number(
      this.route.snapshot.paramMap.get('id')
    );

    if (!this.idParcelle || isNaN(this.idParcelle)) {
      this.erreur = 'Identifiant de parcelle invalide.';
      this.chargementInitial = false;
      return;
    }

    this.chargerSites();
    this.chargerParcelle();
  }

  chargerSites(): void {
    if (this.chargementSites) {
      return;
    }

    this.chargementSites = true;

    this.siteService.obtenirTous().subscribe({
      next: (reponse: Site[]) => {
        this.sites = reponse;
        this.chargementSites = false;
        this.cdr.markForCheck();
      },
      error: (erreur: HttpErrorResponse) => {
        this.erreur = this.extraireMessageErreur(
          erreur,
          'Impossible de charger les sites agricoles.'
        );
        this.chargementSites = false;
        this.cdr.markForCheck();
      }
    });
  }

  chargerParcelle(): void {

    this.parcelleService.obtenirParId(this.idParcelle).subscribe({

      next: (reponse: Parcelle) => {

        console.log('Parcelle récupérée :', reponse);

        try {
          this.parcelle = {
            nom: reponse.nom,
            description: reponse.description ?? '',
            geometrieGeoJson: reponse.geometrieGeoJson ?? '',
            idSite: Number(reponse.idSite),
            statut: reponse.statut
          };

          this.extraireCoordonnees(reponse.geometrieGeoJson);
          this.parcelleChargee = true;

        } catch (erreur) {
          console.error('Erreur de traitement de la parcelle :', erreur);
          this.erreur = 'Impossible de traiter les informations de la parcelle.';
        } finally {
          this.chargementInitial = false;
          this.cdr.markForCheck();
        }
      },

      error: (erreur: HttpErrorResponse) => {
        console.error('Erreur HTTP lors du chargement :', erreur);

        this.erreur = this.extraireMessageErreur(
          erreur,
          'Impossible de récupérer les informations de la parcelle.'
        );

        this.chargementInitial = false;
        this.cdr.markForCheck();
      }

    });
  }


extraireCoordonnees(geoJson: string | null | undefined): void {

  if (!geoJson) {
    this.erreur = 'La géométrie de cette parcelle est indisponible.';
    return;
  }

  try {
    const geometrie = JSON.parse(geoJson);

    if (geometrie.type !== 'Polygon') {
      throw new Error('La géométrie reçue n’est pas un Polygon.');
    }

    this.coordonneesContour = JSON.stringify(
      geometrie.coordinates[0],
      null,
      2
    );

    console.log('Coordonnées extraites :', this.coordonneesContour);

  } catch (erreur) {
    console.error('Erreur de lecture du GeoJSON :', erreur);
    this.erreur = 'Impossible de lire les coordonnées de la parcelle.';
  }
}


  enregistrerModifications(): void {

    this.erreur = '';

    if (!this.parcelle.nom.trim()) {
      this.erreur = 'Le nom de la parcelle est obligatoire.';
      return;
    }

    if (!this.parcelle.idSite) {
      this.erreur = 'Veuillez sélectionner un site agricole.';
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

    this.parcelle.geometrieGeoJson = JSON.stringify({
      type: 'Polygon',
      coordinates: [coordonnees]
    });

    const informations: ParcelleModification = {
      ...this.parcelle,
      nom: this.parcelle.nom.trim()
    };

    this.chargement = true;

    this.parcelleService.modifierParcelle(
      this.idParcelle,
      informations
    ).subscribe({

      next: () => {
        this.chargement = false;
        this.cdr.markForCheck();
        this.router.navigate(['/sites-parcelles/parcelles']);
      },

      error: (erreur: HttpErrorResponse) => {
        this.chargement = false;
        this.erreur = this.extraireMessageErreur(
          erreur,
          'Une erreur est survenue lors de la modification de la parcelle.'
        );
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
      return "Vous n'êtes pas autorisé à accéder à cette ressource.";
    }

    if (erreur.status === 404) {
      return 'La ressource demandée est introuvable.';
    }

    if (erreur.status >= 500) {
      return 'Une erreur serveur est survenue. Veuillez réessayer ultérieurement.';
    }

    return erreur.error?.message || messageParDefaut;
  }
}
