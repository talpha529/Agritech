import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthentificationService } from '../services/authentification.services';

export const authGuard: CanActivateFn = () => {

  const authentificationService = inject(AuthentificationService);
  const router = inject(Router);

  if (authentificationService.estConnecte()) {
    return true;
  }

  return router.createUrlTree(['/connexion']);
};