
import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { SiteService } from '../../../../core/services/site.services';
import {
  Site,
  SiteModification
} from '../../../../shared/modeles/site.modele';

@Component({
  selector: 'app-modification-site',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './modification-site.html',
  styleUrl: './modification-site.css'
})
export class ModificationSite implements OnInit {

  private siteService = inject(SiteService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  idSite!: number;
  chargement = false;
  chargementInitial = true;
  erreur = '';

  site: SiteModification = {
    nom: '',
    code: '',
    description: '',
    latitude: 0,
    longitude: 0
  };

  ngOnInit(): void {
    this.idSite = Number(this.route.snapshot.paramMap.get('id'));

    if (!this.idSite || isNaN(this.idSite)) {
      this.erreur = 'Identifiant du site invalide.';
      this.chargementInitial = false;
      return;
    }

    this.chargerSite();
  }

  chargerSite(): void {
    this.siteService.obtenirParId(this.idSite).subscribe({
      next: (reponse: Site) => {
        this.site = {
          nom: reponse.nom,
          code: reponse.code,
          description: reponse.description ?? '',
          latitude: reponse.latitude,
          longitude: reponse.longitude,
          geometrieGeoJson: reponse.geometrieGeoJson ?? null,
          statut: reponse.statut
        };

        this.chargementInitial = false;
        this.cdr.markForCheck();
      },
      error: (erreur: HttpErrorResponse) => {
        if (erreur.status === 401) {
          this.erreur = 'Votre session a expiré. Veuillez vous reconnecter.';
        } else if (erreur.status === 403) {
          this.erreur = "Vous n'êtes pas autorisé à accéder à ce site.";
        } else if (erreur.status === 404) {
          this.erreur = 'Site introuvable.';
        } else if (erreur.status >= 500) {
          this.erreur = 'Une erreur serveur est survenue. Veuillez réessayer ultérieurement.';
        } else {
          this.erreur = 'Impossible de récupérer les informations du site.';
        }
        this.chargementInitial = false;
        this.cdr.markForCheck();
      }
    });
  }

  enregistrerModifications(): void {
    this.erreur = '';

    if (!this.site.nom.trim() || !this.site.code.trim()) {
      this.erreur = 'Le nom et le code du site sont obligatoires.';
      return;
    }

    if (
      this.site.latitude < -90 ||
      this.site.latitude > 90 ||
      this.site.longitude < -180 ||
      this.site.longitude > 180
    ) {
      this.erreur = 'Les coordonnées géographiques sont invalides.';
      return;
    }

    const informations: SiteModification = {
      ...this.site,
      nom: this.site.nom.trim(),
      code: this.site.code.trim().toUpperCase()
    };

    this.chargement = true;

    this.siteService.modifierSite(this.idSite, informations).subscribe({
      next: () => {
        this.chargement = false;
        this.cdr.markForCheck();
        this.router.navigate(['/sites-parcelles/sites']);
      },
      error: (erreur: HttpErrorResponse) => {
        this.chargement = false;
        this.erreur =
          erreur.error?.message ||
          'Une erreur est survenue lors de la modification du site.';
        this.cdr.markForCheck();
      }
    });
  }
}
