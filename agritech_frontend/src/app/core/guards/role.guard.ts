import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthentificationService } from '../services/authentification.services';

export const roleGuard: CanActivateFn = (route) => {

  const authentificationService = inject(AuthentificationService);
  const router = inject(Router);

  const roleUtilisateur = authentificationService.obtenirRole();
  const rolesAutorises = route.data['roles'] as string[];

  if (roleUtilisateur && rolesAutorises.includes(roleUtilisateur)) {
    return true;
  }

  return router.createUrlTree(['/connexion']);
};