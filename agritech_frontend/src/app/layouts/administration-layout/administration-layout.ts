import { Component } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-administration-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './administration-layout.html',
  styleUrl: './administration-layout.css'
})
export class AdministrationLayout {}