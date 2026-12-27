
import { Routes } from '@angular/router';

import { ModificationUtilisateur } from './features/utilisateurs/pages/modification-utilisateur/modification-utilisateur';
import { AdministrationLayout } from './layouts/administration-layout/administration-layout';
import { ListeUtilisateurs } from './features/utilisateurs/pages/liste-utilisateurs/liste-utilisateurs';
import { FicheUtilisateur } from './features/utilisateurs/pages/fiche-utilisateur/fiche-utilisateur';

import { Connexion } from './features/authentification/pages/connexion/connexion';
import { VerificationOtp } from './features/authentification/pages/verification-otp/verification-otp';
import { InscriptionAgriculteur } from './features/authentification/pages/inscription-agriculteur/inscription-agriculteur';
import { MotDePasseOublie } from './features/authentification/pages/mot-de-passe-oublie/mot-de-passe-oublie';
import { AjoutUtilisateur } from './features/utilisateurs/pages/ajout-utilisateur/ajout-utilisateur';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [

  // Routes publiques : toujours avant l'administration
  {
    path: 'connexion',
    component: Connexion
  },
  {
    path: 'verification-otp',
    component: VerificationOtp
  },
  {
    path: 'inscription',
    component: InscriptionAgriculteur
  },
  {
    path: 'mot-de-passe-oublie',
    component: MotDePasseOublie
  },

  // Espace administrateur
  {
    path: '',
    component: AdministrationLayout,
    canActivate: [authGuard, roleGuard],
    data: {
      roles: ['ADMINISTRATEUR']
    },
    children: [

      {
        path: '',
        redirectTo: 'utilisateurs',
        pathMatch: 'full'
      },
      {
        path: 'utilisateurs',
        component: ListeUtilisateurs
      },
      {
        path: 'utilisateurs/ajouter',
        component: AjoutUtilisateur
      },
      {
        path: 'utilisateurs/:id',
        component: FicheUtilisateur
      },
      {
        path: 'utilisateurs/:id/modifier',
        component: ModificationUtilisateur
      }

    ]
  },

  {
    path: '**',
    redirectTo: 'connexion'
  }

];
