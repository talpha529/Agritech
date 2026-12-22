import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ModificationUtilisateur } from './modification-utilisateur';

describe('ModificationUtilisateur', () => {
  let component: ModificationUtilisateur;
  let fixture: ComponentFixture<ModificationUtilisateur>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModificationUtilisateur],
    }).compileComponents();

    fixture = TestBed.createComponent(ModificationUtilisateur);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
