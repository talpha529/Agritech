import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { ListeUtilisateurs } from './liste-utilisateurs';

describe('ListeUtilisateurs', () => {
  let component: ListeUtilisateurs;
  let fixture: ComponentFixture<ListeUtilisateurs>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ListeUtilisateurs],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(ListeUtilisateurs);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
