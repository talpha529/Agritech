
export interface AuthentificationRequest {
  email: string;
  motDePasse: string;
}

// Réponse après vérification de l'email et du mot de passe
export interface AuthentificationChallengeReponse {
  tokenVerification: string;
  message: string;
  expirationSecondes: number;
}

// Requête de vérification OTP
export interface VerificationOtpRequest {
  tokenVerification: string;
  code: string;
}

// Réponse après validation du code OTP
export interface AuthentificationReponse {
  accessToken: string;
  refreshToken: string;
  idUtilisateur: number;
  nom: string;
  prenom: string;
  email: string;
  role: string;
}

export interface RenouvellementTokenRequest {
  idUtilisateur: number;
  refreshToken: string;
}

export interface MotDePasseOublieRequest {
  email: string;
}

export interface MessageReponse {
  message: string;
}
