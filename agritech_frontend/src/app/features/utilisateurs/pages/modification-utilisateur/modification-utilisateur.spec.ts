import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { ModificationUtilisateur } from './modification-utilisateur';

describe('ModificationUtilisateur', () => {
  let component: ModificationUtilisateur;
  let fixture: ComponentFixture<ModificationUtilisateur>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModificationUtilisateur],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(ModificationUtilisateur);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
