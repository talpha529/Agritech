import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { FicheUtilisateur } from './fiche-utilisateur';

describe('FicheUtilisateur', () => {
  let component: FicheUtilisateur;
  let fixture: ComponentFixture<FicheUtilisateur>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FicheUtilisateur],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(FicheUtilisateur);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
