import { Injectable, inject } from '@angular/core';
import { Observable, finalize, shareReplay, throwError } from 'rxjs';

import { AuthentificationService } from './authentification.services';
import { AuthentificationReponse } from '../../shared/modeles/authentification/authentification.modele';

@Injectable({
  providedIn: 'root'
})
export class RenouvellementSessionService {

  private authentificationService = inject(AuthentificationService);

  private renouvellementEnCours$?: Observable<AuthentificationReponse>;

  renouveler(): Observable<AuthentificationReponse> {

    const idUtilisateur = this.authentificationService.obtenirIdUtilisateur();
    const refreshToken = this.authentificationService.obtenirRefreshToken();

    if (!idUtilisateur || !refreshToken) {
      return throwError(() => new Error('Session de renouvellement indisponible.'));
    }

    if (!this.renouvellementEnCours$) {

      // finalize avant shareReplay : la référence est libérée une seule fois
      // à la fin de l'appel HTTP source, jamais par désabonnement individuel.
      this.renouvellementEnCours$ = this.authentificationService
        .renouvelerToken()
        .pipe(
          finalize(() => {
            this.renouvellementEnCours$ = undefined;
          }),
          shareReplay({ bufferSize: 1, refCount: true })
        );
    }

    return this.renouvellementEnCours$;
  }
}
