package sn.ugb.agritech_backend;

import java.util.Collection;
import java.util.List;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtDecoder jwtDecoder(
        @Value("${application.security.jwt.secret}") String cleSecrete
    ) {
        byte[] cleDecodee = Base64.getDecoder().decode(cleSecrete);

        SecretKey cle = new SecretKeySpec(
            cleDecodee,
            "HmacSHA256"
        );

        return NimbusJwtDecoder.withSecretKey(cle)
            .macAlgorithm(MacAlgorithm.HS256)
            .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter convertisseur =
            new JwtAuthenticationConverter();

        convertisseur.setJwtGrantedAuthoritiesConverter(jwt -> {

            String role = jwt.getClaimAsString("role");

            if (role == null || role.isBlank()) {
                return List.of();
            }

            Collection<GrantedAuthority> autorites = List.of(
                new SimpleGrantedAuthority("ROLE_" + role)
            );

            return autorites;
        });

        return convertisseur;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        JwtDecoder jwtDecoder,
        JwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Routes publiques
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/authentification/connexion",
                    "/api/utilisateurs/inscription",
                    "/api/invitations/definir-mot-de-passe"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/invitations/verifier"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/authentification/connexion",
                    "/api/authentification/renouveler",
                    "/api/authentification/deconnexion",
                    "/api/utilisateurs/inscription",
                    "/api/invitations/definir-mot-de-passe"
                ).permitAll()

                // Création des comptes réservée à l'administrateur
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/utilisateurs/admin"
                ).hasRole("ADMINISTRATEUR")

                // Prérequêtes CORS et erreurs
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/error").permitAll()

                // Toutes les autres routes nécessitent un JWT valide
                .anyRequest().authenticated()
            )

            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .decoder(jwtDecoder)
                    .jwtAuthenticationConverter(jwtAuthenticationConverter)
                )
            );

        return http.build();
    }
}