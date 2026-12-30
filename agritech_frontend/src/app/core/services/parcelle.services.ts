
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Parcelle,
  ParcelleCreation,
  ParcelleModification
} from '../../shared/modeles/parcelle.modele';

@Injectable({
  providedIn: 'root'
})
export class ParcelleService {

  private http = inject(HttpClient);

  private readonly apiUrl = 'http://localhost:8080/api/parcelles';

  // Récupérer toutes les parcelles
  obtenirToutes(): Observable<Parcelle[]> {
     return this.http.get<Parcelle[]>(this.apiUrl);
   }

  // Récupérer une parcelle par son identifiant
  obtenirParId(id: number): Observable<Parcelle> {
    return this.http.get<Parcelle>(`${this.apiUrl}/${id}`);
  }

  // Récupérer les parcelles d'un site
  obtenirParSite(idSite: number): Observable<Parcelle[]> {
    return this.http.get<Parcelle[]>(
      `${this.apiUrl}/site/${idSite}`
    );
  }

  // Créer une parcelle
  creerParcelle(informations: ParcelleCreation): Observable<Parcelle> {
    return this.http.post<Parcelle>(
      this.apiUrl,
      informations
    );
  }

  // Modifier une parcelle
  modifierParcelle(
    id: number,
    informations: ParcelleModification
  ): Observable<Parcelle> {
    return this.http.put<Parcelle>(
      `${this.apiUrl}/${id}`,
      informations
    );
  }

  // Désactiver une parcelle
  desactiverParcelle(id: number): Observable<Parcelle> {
    return this.http.patch<Parcelle>(
      `${this.apiUrl}/${id}/desactivation`,
      {}
    );
  }
}
