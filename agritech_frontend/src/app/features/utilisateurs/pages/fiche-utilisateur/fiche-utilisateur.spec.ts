import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FicheUtilisateur } from './fiche-utilisateur';

describe('FicheUtilisateur', () => {
  let component: FicheUtilisateur;
  let fixture: ComponentFixture<FicheUtilisateur>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FicheUtilisateur],
    }).compileComponents();

    fixture = TestBed.createComponent(FicheUtilisateur);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
