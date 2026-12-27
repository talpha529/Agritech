import { Injectable, inject } from '@angular/core';
import { Observable, finalize, shareReplay } from 'rxjs';

import { AuthentificationService } from './authentification.services';
import { AuthentificationReponse } from '../../shared/modeles/authentification/authentification.modele';

@Injectable({
  providedIn: 'root'
})
export class RenouvellementSessionService {

  private authentificationService = inject(AuthentificationService);

  private renouvellementEnCours$?: Observable<AuthentificationReponse>;

  renouveler(): Observable<AuthentificationReponse> {

    if (!this.renouvellementEnCours$) {

      this.renouvellementEnCours$ = this.authentificationService
        .renouvelerToken()
        .pipe(
          shareReplay(1),
          finalize(() => {
            this.renouvellementEnCours$ = undefined;
          })
        );
    }

    return this.renouvellementEnCours$;
  }
}