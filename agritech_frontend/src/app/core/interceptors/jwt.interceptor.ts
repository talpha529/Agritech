import {
  HttpInterceptorFn,
  HttpContextToken
} from '@angular/common/http';

import { inject, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { Router } from '@angular/router';

import {
  catchError,
  switchMap,
  throwError
} from 'rxjs';

import { AuthentificationService } from '../services/authentification.services';
import { RenouvellementSessionService } from '../services/renouvellement-session.service';

// Empêche de renouveler plusieurs fois après une nouvelle réponse 401.
const REQUETE_DEJA_REJOUEE = new HttpContextToken<boolean>(() => false);

export const jwtInterceptor: HttpInterceptorFn = (requete, suivant) => {

  const authentificationService = inject(AuthentificationService);
  const renouvellementService = inject(RenouvellementSessionService);
  const router = inject(Router);
  const plateforme = inject(PLATFORM_ID);

  const routesExclues = [
    '/api/authentification/connexion',
    '/api/authentification/verifier-otp',
    '/api/authentification/renouveler',
    '/api/authentification/deconnexion',
    '/api/authentification/mot-de-passe-oublie',
    '/api/utilisateurs/inscription',
    '/api/invitations/'
  ];

  const estRouteExclue = routesExclues.some(route =>
    requete.url.includes(route)
  );

  if (estRouteExclue) {
    return suivant(requete);
  }

  const redirigerVersConnexion = (): void => {
    authentificationService.nettoyerSession();

    if (isPlatformBrowser(plateforme) && router.url !== '/connexion') {
      router.navigate(['/connexion']);
    }
  };

  const token = authentificationService.obtenirAccessToken();

  if (!token) {
    return suivant(requete).pipe(
      catchError(erreur => {
        if (erreur.status === 401) {
          redirigerVersConnexion();
        }
        return throwError(() => erreur);
      })
    );
  }

  const requeteAvecToken = requete.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`
    }
  });

  return suivant(requeteAvecToken).pipe(

    catchError(erreur => {

      if (
        erreur.status !== 401 ||
        requete.context.get(REQUETE_DEJA_REJOUEE)
      ) {
        return throwError(() => erreur);
      }

      // Si une requête concurrente a déjà renouvelé le token, réutiliser
      // directement le nouveau token sans lancer un second renouvellement.
      const tokenActuel = authentificationService.obtenirAccessToken();

      if (tokenActuel && tokenActuel !== token) {
        const nouvelleRequete = requete.clone({
          setHeaders: {
            Authorization: `Bearer ${tokenActuel}`
          },
          context: requete.context.set(REQUETE_DEJA_REJOUEE, true)
        });

        return suivant(nouvelleRequete).pipe(
          catchError(erreurReessai => {
            if (erreurReessai.status === 401) {
              redirigerVersConnexion();
            }
            return throwError(() => erreurReessai);
          })
        );
      }

      return renouvellementService.renouveler().pipe(

        catchError(erreurRenouvellement => {
          redirigerVersConnexion();
          return throwError(() => erreurRenouvellement);
        }),

        switchMap(nouvelleSession => {

          const nouvelleRequete = requete.clone({
            setHeaders: {
              Authorization: `Bearer ${nouvelleSession.accessToken}`
            },
            context: requete.context.set(REQUETE_DEJA_REJOUEE, true)
          });

          return suivant(nouvelleRequete).pipe(
            catchError(erreurReessai => {
              if (erreurReessai.status === 401) {
                redirigerVersConnexion();
              }
              return throwError(() => erreurReessai);
            })
          );
        })
      );
    })
  );
};
