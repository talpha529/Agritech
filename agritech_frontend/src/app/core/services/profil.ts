import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { ProfilAgriculteur } from '../../shared/modeles/profil-agriculteur.modele';
import { ProfilTechnicien } from '../../shared/modeles/profil-technicien.modele';

@Injectable({
  providedIn: 'root'
})
export class ProfilService {

  private http = inject(HttpClient);

  private apiUrlAgriculteurs =
    'http://localhost:8080/api/profils-agriculteurs';

  private apiUrlTechniciens =
    'http://localhost:8080/api/profils-techniciens';

  obtenirProfilAgriculteur(idUtilisateur: number): Observable<ProfilAgriculteur> {
    return this.http.get<ProfilAgriculteur>(
      `${this.apiUrlAgriculteurs}/utilisateur/${idUtilisateur}`
    );
  }

  obtenirProfilTechnicien(idUtilisateur: number): Observable<ProfilTechnicien> {
    return this.http.get<ProfilTechnicien>(
      `${this.apiUrlTechniciens}/utilisateur/${idUtilisateur}`
    );
  }
}