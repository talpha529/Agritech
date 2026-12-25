import { RenderMode, ServerRoute } from '@angular/ssr';

export const serverRoutes: ServerRoute[] = [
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
    renderMode: RenderMode.Prerender
  }
];
