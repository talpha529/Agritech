import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AjoutUtilisateur } from './ajout-utilisateur';

describe('AjoutUtilisateur', () => {
  let component: AjoutUtilisateur;
  let fixture: ComponentFixture<AjoutUtilisateur>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AjoutUtilisateur],
    }).compileComponents();

    fixture = TestBed.createComponent(AjoutUtilisateur);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
