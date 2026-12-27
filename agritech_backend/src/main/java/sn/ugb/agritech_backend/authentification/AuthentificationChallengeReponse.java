
package sn.ugb.agritech_backend.authentification;

public record AuthentificationChallengeReponse(
    String tokenVerification,
    String message,
    long expirationSecondes
) {
}
