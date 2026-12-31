
import { Injectable, inject, PLATFORM_ID } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { isPlatformBrowser } from '@angular/common';

import {
  AuthentificationRequest,
  AuthentificationChallengeReponse,
  AuthentificationReponse,
  VerificationOtpRequest,
  RenouvellementTokenRequest,
  MotDePasseOublieRequest,
  MessageReponse
} from '../../shared/modeles/authentification/authentification.modele';

@Injectable({
  providedIn: 'root'
})
export class AuthentificationService {

  private http = inject(HttpClient);
  private plateforme = inject(PLATFORM_ID);

  private readonly apiUrl = 'http://localhost:8080/api';

  private estNavigateur(): boolean {
    return isPlatformBrowser(this.plateforme);
  }

  // Première étape : email et mot de passe
  connexion(
    informations: AuthentificationRequest
  ): Observable<AuthentificationChallengeReponse> {

    return this.http.post<AuthentificationChallengeReponse>(
      `${this.apiUrl}/authentification/connexion`,
      informations
    );
  }

  // Deuxième étape : vérification du code OTP
  verifierOtp(
    requete: VerificationOtpRequest
  ): Observable<AuthentificationReponse> {

    return this.http.post<AuthentificationReponse>(
      `${this.apiUrl}/authentification/verifier-otp`,
      requete
    ).pipe(
      tap(reponse => this.enregistrerSession(reponse))
    );
  }

  renouvelerToken(): Observable<AuthentificationReponse> {

    const requete: RenouvellementTokenRequest = {
      idUtilisateur: this.obtenirIdUtilisateur(),
      refreshToken: this.obtenirRefreshToken()
    };

    return this.http.post<AuthentificationReponse>(
      `${this.apiUrl}/authentification/renouveler`,
      requete
    ).pipe(
      tap(reponse => this.enregistrerSession(reponse))
    );
  }

  
  // Demande de lien de réinitialisation du mot de passe
  demanderReinitialisationMotDePasse(
    requete: MotDePasseOublieRequest
  ): Observable<MessageReponse> {

    return this.http.post<MessageReponse>(
      `${this.apiUrl}/authentification/mot-de-passe-oublie`,
      requete
    );
  }

  deconnexion(): Observable<MessageReponse> {

  const requete: RenouvellementTokenRequest = {
    idUtilisateur: this.obtenirIdUtilisateur(),
    refreshToken: this.obtenirRefreshToken()
  };

  return this.http.post<MessageReponse>(
    `${this.apiUrl}/authentification/deconnexion`,
    requete
  ).pipe(
    tap(() => {
      this.nettoyerSession();
      this.nettoyerChallenge();
    })
  );
}


  private enregistrerSession(
    reponse: AuthentificationReponse
  ): void {

    if (!this.estNavigateur()) {
      return;
    }

    sessionStorage.setItem('accessToken', reponse.accessToken);
    sessionStorage.setItem('refreshToken', reponse.refreshToken);

    sessionStorage.setItem(
      'utilisateur',
      JSON.stringify({
        idUtilisateur: reponse.idUtilisateur,
        nom: reponse.nom,
        prenom: reponse.prenom,
        email: reponse.email,
        role: reponse.role
      })
    );
  }

  obtenirAccessToken(): string | null {
    if (!this.estNavigateur()) {
      return null;
    }

    return sessionStorage.getItem('accessToken');
  }

  obtenirRefreshToken(): string {
    if (!this.estNavigateur()) {
      return '';
    }

    return sessionStorage.getItem('refreshToken') ?? '';
  }

  obtenirIdUtilisateur(): number {
    if (!this.estNavigateur()) {
      return 0;
    }

    const utilisateur = sessionStorage.getItem('utilisateur');

    if (!utilisateur) {
      return 0;
    }

    try {
      return JSON.parse(utilisateur)?.idUtilisateur ?? 0;
    } catch {
      return 0;
    }
  }

  estConnecte(): boolean {
    return !!this.obtenirAccessToken();
  }

  obtenirRole(): string | null {
    if (!this.estNavigateur()) {
      return null;
    }

    const utilisateur = sessionStorage.getItem('utilisateur');

    if (!utilisateur) {
      return null;
    }

    try {
      return JSON.parse(utilisateur)?.role ?? null;
    } catch {
      return null;
    }
  }

  nettoyerSession(): void {
    if (!this.estNavigateur()) {
      return;
    }

    sessionStorage.removeItem('accessToken');
    sessionStorage.removeItem('refreshToken');
    sessionStorage.removeItem('utilisateur');
  }
  
  enregistrerChallenge(
    tokenVerification: string,
    email: string,
    expirationSecondes: number
  ): void {
    if (!this.estNavigateur()) {
      return;
    }
  
    sessionStorage.setItem('challengeOtp', JSON.stringify({
      tokenVerification,
      email,
      expirationSecondes,
      dateEnregistrement: Date.now()
    }));
  }
  
  obtenirChallenge(): {
    tokenVerification: string;
    email: string;
    expirationSecondes: number;
    dateEnregistrement: number;
  } | null {
    if (!this.estNavigateur()) {
      return null;
    }
  
    const challenge = sessionStorage.getItem('challengeOtp');
  
    return challenge ? JSON.parse(challenge) : null;
  }
  
  nettoyerChallenge(): void {
    if (this.estNavigateur()) {
      sessionStorage.removeItem('challengeOtp');
    }
  }
  
}
