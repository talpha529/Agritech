
package sn.ugb.agritech_backend.refreshToken;

import jakarta.validation.constraints.NotBlank;

public class RefreshTokenRevoquerRequest {

    @NotBlank(message = "Le token est obligatoire")
    private String token;

    public RefreshTokenRevoquerRequest() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}

