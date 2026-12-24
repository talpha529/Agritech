
package sn.ugb.agritech_backend.invitation;

public class VerificationInvitationResponse {

    private boolean valide;
    private String message;

    public VerificationInvitationResponse() {
    }

    public VerificationInvitationResponse(
            boolean valide,
            String message) {

        this.valide = valide;
        this.message = message;
    }

    public boolean isValide() {
        return valide;
    }

    public void setValide(boolean valide) {
        this.valide = valide;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
