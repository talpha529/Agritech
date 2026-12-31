
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Site,
  SiteCreation,
  SiteModification
} from '../../shared/modeles/site.modele';

@Injectable({
  providedIn: 'root'
})
export class SiteService {

  private http = inject(HttpClient);

  private readonly apiUrl = 'http://localhost:8080/api/sites';

  // Récupérer tous les sites
  obtenirTous(): Observable<Site[]> {
    return this.http.get<Site[]>(this.apiUrl);
  }

  // Récupérer un site par son identifiant
  obtenirParId(id: number): Observable<Site> {
    return this.http.get<Site>(`${this.apiUrl}/${id}`);
  }

  // Créer un site
  creerSite(informations: SiteCreation): Observable<Site> {
    return this.http.post<Site>(
      this.apiUrl,
      informations
    );
  }

  // Modifier un site
  modifierSite(
    id: number,
    informations: SiteModification
  ): Observable<Site> {
    return this.http.put<Site>(
      `${this.apiUrl}/${id}`,
      informations
    );
  }
  // Désactiver un site
desactiverSite(id: number): Observable<void> {
  return this.http.patch<void>(
    `${this.apiUrl}/${id}/desactivation`,
    null
  );
}
}
