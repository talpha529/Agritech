import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { MotDePasseOublie } from './mot-de-passe-oublie';

describe('MotDePasseOublie', () => {
  let component: MotDePasseOublie;
  let fixture: ComponentFixture<MotDePasseOublie>;
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MotDePasseOublie],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()]
    }).compileComponents();

    fixture = TestBed.createComponent(MotDePasseOublie);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should not submit when email is invalid', () => {
    component.formulaire.controls.email.setValue('email-invalide');
    component.envoyerDemande();

    expect(component.formulaire.controls.email.touched).toBe(true);
    httpMock.expectNone('http://localhost:8080/api/authentification/mot-de-passe-oublie');
  });

  it('should submit valid email and display neutral confirmation message', () => {
    const messageNeutre =
      'Si cette adresse correspond à un compte enregistré, un lien de réinitialisation sera envoyé. Vérifiez votre boîte de réception.';

    component.formulaire.controls.email.setValue('utilisateur@organisation.sn');
    component.envoyerDemande();

    const req = httpMock.expectOne(
      'http://localhost:8080/api/authentification/mot-de-passe-oublie'
    );
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ email: 'utilisateur@organisation.sn' });

    req.flush({ message: messageNeutre });

    expect(component.chargement()).toBe(false);
    expect(component.messageConfirmation()).toBe(messageNeutre);
    expect(component.erreur()).toBe('');
  });
});
