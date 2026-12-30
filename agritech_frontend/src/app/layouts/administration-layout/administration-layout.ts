
import { Component } from '@angular/core';
import {
  Router,
  RouterOutlet,
  RouterLink,
  RouterLinkActive
} from '@angular/router';

@Component({
  selector: 'app-administration-layout',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive
  ],
  templateUrl: './administration-layout.html',
  styleUrl: './administration-layout.css'
})
export class AdministrationLayout {

  moduleOuvert: string | null = null;

  constructor(public router: Router) {}

  ouvrirModule(nomModule: string): void {
    this.moduleOuvert = nomModule;
  }
  
  fermerModule(): void {
    this.moduleOuvert = null;
  }

  basculerModule(nomModule: string): void {
    this.moduleOuvert =
      this.moduleOuvert === nomModule ? null : nomModule;
  }

  moduleEstActif(prefixe: string): boolean {
    return this.router.url.startsWith(prefixe);
  }
}
