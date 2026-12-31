
import {
  AfterViewInit,
  ChangeDetectorRef,
  Component,
  OnDestroy,
  OnInit,
  PLATFORM_ID,
  inject
} from '@angular/core';

import { CommonModule, isPlatformBrowser } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { forkJoin } from 'rxjs';

import { SiteService } from '../../../../core/services/site.services';
import { ParcelleService } from '../../../../core/services/parcelle.services';

import { Site } from '../../../../shared/modeles/site.modele';
import { Parcelle } from '../../../../shared/modeles/parcelle.modele';

@Component({
  selector: 'app-detail-site',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './detail-site.html',
  styleUrl: './detail-site.css'
})
export class DetailSite implements OnInit, AfterViewInit, OnDestroy {

  private siteService = inject(SiteService);
  private parcelleService = inject(ParcelleService);
  private route = inject(ActivatedRoute);
  private cdr = inject(ChangeDetectorRef);
  private plateforme = inject(PLATFORM_ID);

  site: Site | null = null;
  parcelles: Parcelle[] = [];

  chargement = false;
  erreur = '';

  // Références Leaflet
  private carte?: import('leaflet').Map;
  private leaflet?: typeof import('leaflet');

  private coucheSite?: import('leaflet').GeoJSON;
  private coucheParcelles?: import('leaflet').FeatureGroup;

  private couchesIndividuelles:
    Map<number, import('leaflet').GeoJSON> = new Map();

  private vueInitialisee = false;

  // État des couches cartographiques
  afficherLimiteSite = true;
  afficherParcelles = true;

  // Parcelle actuellement sélectionnée
  parcelleSelectionnee: Parcelle | null = null;

  // État du plein écran
  modePleinEcran = false;

  ngOnInit(): void {
    this.chargerDonnees();
  }

  ngAfterViewInit(): void {
    this.vueInitialisee = true;

    if (this.site) {
      void this.initialiserCarte();
    }
  }

  // =========================================
  // CHARGEMENT DES DONNÉES
  // =========================================

  chargerDonnees(): void {

    const id = Number(this.route.snapshot.paramMap.get('id'));

    if (!id || id <= 0) {
      this.erreur = 'Identifiant du site invalide.';
      return;
    }

    this.chargement = true;
    this.erreur = '';

    forkJoin({
      site: this.siteService.obtenirParId(id),
      parcelles: this.parcelleService.obtenirParSite(id)
    }).subscribe({

      next: ({ site, parcelles }) => {

        this.site = site;
        this.parcelles = parcelles;

        this.chargement = false;

        this.cdr.detectChanges();

        if (this.vueInitialisee) {
          void this.initialiserCarte();
        }
      },

      error: (erreur: HttpErrorResponse) => {

        console.error('Erreur de chargement du site :', erreur);

        if (erreur.status === 401) {
          this.erreur = 'Votre session a expiré. Veuillez vous reconnecter.';
        } else if (erreur.status === 403) {
          this.erreur = 'Vous n’êtes pas autorisé à consulter ce site.';
        } else if (erreur.status === 404) {
          this.erreur = 'Le site demandé est introuvable.';
        } else {
          this.erreur = 'Impossible de charger les informations du site.';
        }

        this.chargement = false;
        this.cdr.markForCheck();
      }
    });
  }

  // =========================================
  // INITIALISATION DE LA CARTE
  // =========================================

  private async initialiserCarte(): Promise<void> {

    if (!isPlatformBrowser(this.plateforme)) {
      return;
    }

    if (!this.site || !this.vueInitialisee) {
      return;
    }

    try {

      // Chargement dynamique de Leaflet
      const L = await import('leaflet');

      this.leaflet = L;

      if (!this.site) {
        return;
      }

      // Création de la carte
      if (!this.carte) {

        this.carte = L.map('carte-site', {
          zoomControl: false,
          scrollWheelZoom: true,
          maxZoom: 20
        });

        L.control.zoom({
          position: 'topright'
        }).addTo(this.carte);

        // Fond satellite Esri
        const fondSatellite = L.tileLayer(
          'https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}',
          {
            attribution: 'Tiles &copy; Esri',
            maxZoom: 20,
            maxNativeZoom: 19
          }
        );

        // Fond classique OpenStreetMap
        const fondClassique = L.tileLayer(
          'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',
          {
            attribution: '&copy; OpenStreetMap contributors',
            maxZoom: 19
          }
        );

        fondSatellite.addTo(this.carte);

        L.control.layers(
          {
            'Vue satellite': fondSatellite,
            'Carte classique': fondClassique
          },
          undefined,
          {
            position: 'topright',
            collapsed: true
          }
        ).addTo(this.carte);

        L.control.scale({
          position: 'bottomleft',
          metric: true,
          imperial: false
        }).addTo(this.carte);
      }

      // Nettoyage des anciennes couches
      this.coucheSite?.remove();
      this.coucheParcelles?.remove();

      this.couchesIndividuelles.clear();
      this.parcelleSelectionnee = null;

      const couchesGeographiques: import('leaflet').Layer[] = [];

      // =====================================
      // CONTOUR DU SITE
      // =====================================

      this.coucheSite = undefined;

      if (this.site.geometrieGeoJson) {

        try {

          const geometrieSite = JSON.parse(
            this.site.geometrieGeoJson
          );

          this.coucheSite = L.geoJSON(geometrieSite, {

            style: {
              color: '#2563eb',
              weight: 4,
              opacity: 1,
              fillColor: '#2563eb',
              fillOpacity: 0.06,
              dashArray: '8, 6'
            }

          });

          couchesGeographiques.push(this.coucheSite);

          if (this.afficherLimiteSite) {
            this.coucheSite.addTo(this.carte!);
          }

        } catch (erreur) {
          console.error('Géométrie du site invalide :', erreur);
        }
      }

      // =====================================
      // PARCELLES AGRICOLES
      // =====================================

      const couchesParcelles: import('leaflet').Layer[] = [];

      this.parcelles.forEach(parcelle => {

        if (!parcelle.geometrieGeoJson || !parcelle.idParcelle) {
          return;
        }

        try {

          const geometrie = JSON.parse(
            parcelle.geometrieGeoJson
          );

          const couche = L.geoJSON(geometrie, {

            style: {
              color: '#0B5735',
              weight: 2.5,
              opacity: 1,
              fillColor: '#32B875',
              fillOpacity: 0.40
            },

            onEachFeature: (_feature, calque) => {

              // Popup sécurisé
              const contenu = document.createElement('div');

              const titre = document.createElement('strong');
              titre.textContent = parcelle.nom;

              const superficie = document.createElement('p');
              superficie.textContent =
                `Superficie : ${(parcelle.superficie ?? 0).toFixed(2)} ha`;

              const statut = document.createElement('p');
              statut.textContent =
                `Statut : ${parcelle.statut ?? 'Non renseigné'}`;

              contenu.append(titre, superficie, statut);

              calque.bindPopup(contenu);

              // Sélection au clic
              calque.on('click', () => {
                this.selectionnerParcelle(parcelle);
              });
            }

          });

          this.couchesIndividuelles.set(
            parcelle.idParcelle,
            couche
          );

          couchesParcelles.push(couche);
          couchesGeographiques.push(couche);

        } catch (erreur) {

          console.error(
            `Géométrie invalide pour ${parcelle.nom}`,
            erreur
          );
        }
      });

      // Groupe global des parcelles
      this.coucheParcelles = L.featureGroup(couchesParcelles);

      if (this.afficherParcelles) {
        this.coucheParcelles.addTo(this.carte!);
      }

      // =====================================
      // AJUSTEMENT AUTOMATIQUE DE LA VUE
      // =====================================

      this.recentrerCarte();

      this.actualiserCarte();

    } catch (erreur) {

      console.error('Erreur cartographique :', erreur);

      this.erreur =
        'Impossible de construire la cartographie du site.';
    }

    this.cdr.markForCheck();
  }

  // =========================================
  // RECENTRER LA CARTE
  // =========================================

  recentrerCarte(): void {

    if (!this.carte || !this.leaflet) {
      return;
    }

    const couches: import('leaflet').Layer[] = [];

    if (this.afficherLimiteSite && this.coucheSite) {
      couches.push(this.coucheSite);
    }

    if (this.afficherParcelles && this.coucheParcelles) {
      couches.push(this.coucheParcelles);
    }

    const groupe = this.leaflet.featureGroup(couches);
    const limites = groupe.getBounds();

    if (limites.isValid()) {

      this.carte.fitBounds(limites, {
        padding: [60, 60],
        maxZoom: 18
      });

    } else if (this.site) {

      this.carte.setView(
        [this.site.latitude, this.site.longitude],
        15
      );
    }
  }

  // =========================================
  // VISIBILITÉ DES COUCHES
  // =========================================

  basculerLimiteSite(): void {

    if (!this.carte || !this.coucheSite) {
      return;
    }

    this.afficherLimiteSite = !this.afficherLimiteSite;

    if (this.afficherLimiteSite) {
      this.coucheSite.addTo(this.carte);
    } else {
      this.coucheSite.remove();
    }

    this.cdr.markForCheck();
  }

  basculerParcelles(): void {

    if (!this.carte || !this.coucheParcelles) {
      return;
    }

    this.afficherParcelles = !this.afficherParcelles;

    if (this.afficherParcelles) {
      this.coucheParcelles.addTo(this.carte);
    } else {
      this.coucheParcelles.remove();
      this.parcelleSelectionnee = null;
    }

    this.cdr.markForCheck();
  }

  // =========================================
  // SÉLECTION D'UNE PARCELLE
  // =========================================

  selectionnerParcelle(parcelle: Parcelle): void {

    if (!this.afficherParcelles || !this.leaflet) {
      return;
    }

    this.parcelleSelectionnee = parcelle;

    this.couchesIndividuelles.forEach((couche, id) => {

      const selectionnee = id === parcelle.idParcelle;

      couche.setStyle({
        color: selectionnee ? '#F59E0B' : '#0B5735',
        weight: selectionnee ? 5 : 2.5,
        fillColor: selectionnee ? '#FBBF24' : '#32B875',
        fillOpacity: selectionnee ? 0.65 : 0.40
      });
    });

    this.cdr.markForCheck();
  }

  // =========================================
  // MODE PLEIN ÉCRAN
  // =========================================

  basculerPleinEcran(): void {

    if (!isPlatformBrowser(this.plateforme)) {
      return;
    }

    const conteneur = document.querySelector('.conteneur-carte');

    if (!conteneur) {
      return;
    }

    if (!document.fullscreenElement) {

      void conteneur.requestFullscreen();

    } else {

      void document.exitFullscreen();
    }
  }

  // =========================================
  // ACTUALISATION DE LA CARTE
  // =========================================

  actualiserCarte(): void {

    if (!isPlatformBrowser(this.plateforme)) {
      return;
    }

    setTimeout(() => {
      this.carte?.invalidateSize();
    }, 150);
  }

  // =========================================
  // STATISTIQUES
  // =========================================

  get superficieTotale(): number {
    return this.parcelles.reduce(
      (total, parcelle) => total + (parcelle.superficie ?? 0),
      0
    );
  }

  get nombreParcellesActives(): number {
    return this.parcelles.filter(
      parcelle => parcelle.statut === 'ACTIVE'
    ).length;
  }

  // =========================================
  // DESTRUCTION
  // =========================================

  ngOnDestroy(): void {

    this.carte?.remove();

    this.carte = undefined;
    this.leaflet = undefined;

    this.couchesIndividuelles.clear();
  }
}
