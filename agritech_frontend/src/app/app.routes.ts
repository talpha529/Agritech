import { Routes } from '@angular/router';
import { ModificationUtilisateur } from './features/utilisateurs/pages/modification-utilisateur/modification-utilisateur';
import { AdministrationLayout } from './layouts/administration-layout/administration-layout';
import { ListeUtilisateurs } from './features/utilisateurs/pages/liste-utilisateurs/liste-utilisateurs';
import { FicheUtilisateur } from './features/utilisateurs/pages/fiche-utilisateur/fiche-utilisateur';
export const routes: Routes = [

  {
    path: '',
    component: AdministrationLayout,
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

      { path: 'utilisateurs/:id', 
        component: FicheUtilisateur 
      },
      { path: 'utilisateurs/:id/modifier', 
        component: ModificationUtilisateur 
      }

    ]
  },

  {
    path: '**',
    redirectTo: 'utilisateurs'
  }

];