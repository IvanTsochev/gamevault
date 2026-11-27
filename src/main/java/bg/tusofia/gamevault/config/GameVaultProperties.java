package bg.tusofia.gamevault.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Application settings under the "gamevault" prefix in application.yaml.
 */
@ConfigurationProperties(prefix = "gamevault")
public record GameVaultProperties(
        List<String> adminEmails,
        boolean seedData,
        Jwt jwt
) {

    public record Jwt(String secret, String issuer, long expirationMinutes) {
    }

    public boolean isAdminEmail(String email) {
        if (email == null || adminEmails == null) {
            return false;
        }
        return adminEmails.stream()
                .map(String::trim)
                .anyMatch(admin -> !admin.isEmpty() && admin.equalsIgnoreCase(email.trim()));
    }
}
