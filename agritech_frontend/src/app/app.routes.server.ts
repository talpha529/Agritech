import { RenderMode, ServerRoute } from '@angular/ssr';

export const serverRoutes: ServerRoute[] = [

  {
    path: 'connexion',
    renderMode: RenderMode.Prerender
  },

  {
    path: 'mot-de-passe-oublie',
    renderMode: RenderMode.Prerender
  },

  {
    path: '',
    renderMode: RenderMode.Client
  },

  {
    path: 'utilisateurs',
    renderMode: RenderMode.Client
  },

  {
    path: 'utilisateurs/:id',
    renderMode: RenderMode.Client
  },

  {
    path: 'utilisateurs/:id/modifier',
    renderMode: RenderMode.Client
  },

  {
    path: '**',
    renderMode: RenderMode.Client
  }

];