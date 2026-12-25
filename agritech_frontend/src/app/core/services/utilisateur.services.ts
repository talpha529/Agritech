
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Utilisateur } from '../../shared/modeles/utilisateur.modele';
import { UtilisateurModification } from '../../shared/modeles/utilisateur-modification.modele';
@Injectable({
  providedIn: 'root'
})
export class UtilisateurService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/utilisateurs';

  obtenirTous(): Observable<Utilisateur[]> {
    return this.http.get<Utilisateur[]>(this.apiUrl);
  }

  obtenirParId(id: number): Observable<Utilisateur> {
    return this.http.get<Utilisateur>(`${this.apiUrl}/${id}`);
  }

  obtenirParEmail(email: string): Observable<Utilisateur> {
    return this.http.get<Utilisateur>(
      `${this.apiUrl}/email/${encodeURIComponent(email)}`
    );
  }
  desactiverUtilisateur(id: number): Observable<Utilisateur> {
    return this.http.patch<Utilisateur>(
      `${this.apiUrl}/${id}/desactiver`,
      {}
    );
  }
  modifierUtilisateur(
    id: number,
    informations: UtilisateurModification
  ): Observable<Utilisateur> {
    return this.http.put<Utilisateur>(
      `${this.apiUrl}/${id}`,
      informations
    );
  }
}