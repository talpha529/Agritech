import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InscriptionAgriculteur } from './inscription-agriculteur';

describe('InscriptionAgriculteur', () => {
  let component: InscriptionAgriculteur;
  let fixture: ComponentFixture<InscriptionAgriculteur>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InscriptionAgriculteur],
    }).compileComponents();

    fixture = TestBed.createComponent(InscriptionAgriculteur);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
