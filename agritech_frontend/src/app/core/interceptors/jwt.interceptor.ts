import {
     HttpInterceptorFn,
     HttpContextToken
   } from '@angular/common/http';
   
   import { inject } from '@angular/core';
   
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
   
     const routesExclues = [
       '/api/authentification/connexion',
       '/api/authentification/renouveler',
       '/api/authentification/deconnexion',
       '/api/authentification/mot-de-passe-oublie'
     ];
   
     const estRouteExclue = routesExclues.some(route =>
       requete.url.includes(route)
     );
   
     const token = authentificationService.obtenirAccessToken();
   
     if (estRouteExclue || !token) {
       return suivant(requete);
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
   
         return renouvellementService.renouveler().pipe(
   
           switchMap(nouvelleSession => {
   
             const nouvelleRequete = requete.clone({
               setHeaders: {
                 Authorization: `Bearer ${nouvelleSession.accessToken}`
               },
               context: requete.context.set(REQUETE_DEJA_REJOUEE, true)
             });
   
             return suivant(nouvelleRequete);
           }),
   
           catchError(erreurRenouvellement => {
   
             authentificationService.nettoyerSession();
   
             return throwError(() => erreurRenouvellement);
           })
         );
       })
     );
   };