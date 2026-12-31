import {
  AfterViewInit,
  ChangeDetectorRef,
  Component,
  OnDestroy,
  OnInit,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import * as L from 'leaflet';

import { ParcelleService } from '../../../../core/services/parcelle.services';
import { Parcelle } from '../../../../shared/modeles/parcelle.modele';

@Component({
  selector: 'app-detail-parcelle',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './detail-parcelle.html',
  styleUrl: './detail-parcelle.css'
})
export class DetailParcelle implements OnInit, AfterViewInit, OnDestroy {

  private parcelleService = inject(ParcelleService);
  private route = inject(ActivatedRoute);
  private cdr = inject(ChangeDetectorRef);

  parcelle: Parcelle | null = null;

  chargement = false;
  erreur = '';

  private carte?: L.Map;
  private coucheGeoJson?: L.GeoJSON;
  private vueInitialisee = false;

  ngOnInit(): void {
    this.chargerParcelle();
  }

  ngAfterViewInit(): void {
    this.vueInitialisee = true;

    if (this.parcelle) {
      this.initialiserCarte();
    }
  }

  chargerParcelle(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    if (!id || id <= 0) {
      this.erreur = 'Identifiant de parcelle invalide.';
      return;
    }

    this.chargement = true;
    this.erreur = '';

    this.parcelleService.obtenirParId(id).subscribe({
      next: (reponse: Parcelle) => {
        this.parcelle = reponse;
        this.chargement = false;

        this.cdr.detectChanges();

        if (this.vueInitialisee) {
          this.initialiserCarte();
        }
      },

      error: (erreur: HttpErrorResponse) => {
        console.error(
          'Erreur lors du chargement de la parcelle :',
          erreur
        );

        if (erreur.status === 404) {
          this.erreur = 'Cette parcelle est introuvable.';
        } else if (erreur.status === 401) {
          this.erreur = 'Votre session a expiré. Veuillez vous reconnecter.';
        } else if (erreur.status === 403) {
          this.erreur = 'Vous n’êtes pas autorisé à consulter cette parcelle.';
        } else {
          this.erreur = 'Impossible de charger les informations de la parcelle.';
        }

        this.chargement = false;
        this.cdr.markForCheck();
      }
    });
  }

  private initialiserCarte(): void {
    if (!this.parcelle || !this.vueInitialisee) {
      return;
    }
  
    const geoJson = this.parcelle.geometrieGeoJson;
  
    if (!geoJson) {
      this.erreur = 'Aucune géométrie géographique disponible pour cette parcelle.';
      this.cdr.markForCheck();
      return;
    }
  
    try {
      const geometrie = JSON.parse(geoJson);
  
      // Initialisation de la carte
      if (!this.carte) {
        this.carte = L.map('carte-parcelle', {
          zoomControl: false,
          scrollWheelZoom: true
        });
  
        // Contrôle de zoom
        L.control.zoom({
          position: 'topright'
        }).addTo(this.carte);
  
        // Fond satellite Esri
        const fondSatellite = L.tileLayer(
          'https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}',
          {
            attribution: 'Tiles &copy; Esri',
            maxZoom: 20,
            maxNativeZoom: 19,
            tileSize: 256
          }
        );
  
        // Fond cartographique classique CARTO
        // Fond cartographique classique OpenStreetMap
        const fondClair = L.tileLayer(
          'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',
          {
            attribution: '&copy; OpenStreetMap contributors',
            maxZoom: 19
          }
        );
  
        // Vue satellite affichée par défaut
        fondSatellite.addTo(this.carte);
  
        // Sélecteur de fonds cartographiques
        L.control.layers(
          {
            'Vue satellite': fondSatellite,
            'Carte classique': fondClair
          },
          undefined,
          {
            position: 'topright',
            collapsed: true
          }
        ).addTo(this.carte);
  
        // Échelle de distance
        L.control.scale({
          position: 'bottomleft',
          metric: true,
          imperial: false
        }).addTo(this.carte);
      }
  
      // Suppression de l'ancienne géométrie
      this.coucheGeoJson?.remove();
  
      // Affichage de la parcelle avec un contour renforcé
      this.coucheGeoJson = L.geoJSON(geometrie, {
        style: {
          color: '#00E676',
          weight: 4,
          opacity: 1,
          fillColor: '#20C878',
          fillOpacity: 0.40,
          lineJoin: 'round'
        }
      }).addTo(this.carte);
      
  
      // Centrage automatique sur la parcelle
      const limites = this.coucheGeoJson.getBounds();
  
      if (limites.isValid()) {
        this.carte.fitBounds(limites, {
          padding: [40, 40],
          maxZoom: 20
        });
      } else {
        this.erreur = 'La géométrie de cette parcelle est invalide.';
      }
  
      // Actualisation de l'affichage
      this.carte.invalidateSize();
  
    } catch (erreur) {
      console.error('Erreur de lecture GeoJSON :', erreur);
      this.erreur = 'Impossible d’afficher la géométrie de cette parcelle.';
    }
  
    this.cdr.markForCheck();
  }

  ngOnDestroy(): void {
    this.carte?.remove();
  }
}