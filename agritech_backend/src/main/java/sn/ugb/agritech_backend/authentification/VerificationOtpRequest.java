
package sn.ugb.agritech_backend.authentification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class VerificationOtpRequest {

    @NotBlank(message = "Le jeton de vérification est obligatoire")
    private String tokenVerification;

    @NotBlank(message = "Le code OTP est obligatoire")
    @Pattern(
        regexp = "\\d{6}",
        message = "Le code OTP doit contenir exactement 6 chiffres"
    )
    private String code;

    public VerificationOtpRequest() {
    }

    public String getTokenVerification() {
        return tokenVerification;
    }

    public void setTokenVerification(String tokenVerification) {
        this.tokenVerification = tokenVerification;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
