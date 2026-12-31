
import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { SiteService } from '../../../../core/services/site.services';
import { SiteCreation } from '../../../../shared/modeles/site.modele';

@Component({
  selector: 'app-ajout-site',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './ajout-site.html',
  styleUrl: './ajout-site.css'
})
export class AjoutSite {

  private siteService = inject(SiteService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  site: SiteCreation = {
    nom: '',
    code: '',
    description: '',
    latitude: 0,
    longitude: 0
  };

  chargement = false;
  erreur = '';
  succes = '';

  enregistrerSite(): void {
    this.erreur = '';
    this.succes = '';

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

    this.chargement = true;

    const informations: SiteCreation = {
      ...this.site,
      nom: this.site.nom.trim(),
      code: this.site.code.trim().toUpperCase()
    };

    this.siteService.creerSite(informations).subscribe({
      next: () => {
        this.chargement = false;
        this.cdr.markForCheck();
        this.router.navigate(['/sites-parcelles/sites']);
      },
      error: (erreur) => {
        this.chargement = false;
        this.erreur =
          erreur.error?.message ||
          "Une erreur est survenue lors de l'enregistrement du site.";
        this.cdr.markForCheck();
      }
    });
  }
}
