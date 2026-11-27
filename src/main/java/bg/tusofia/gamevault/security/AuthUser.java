package bg.tusofia.gamevault.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

/**
 * The caller, as described by our own JWT: subject = user id, "roles" claim = [USER] or [ADMIN].
 */
public record AuthUser(Long id, boolean admin) {

    public static AuthUser from(Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList(JwtService.ROLES_CLAIM);
        boolean admin = roles != null && roles.contains("ADMIN");
        return new AuthUser(Long.valueOf(jwt.getSubject()), admin);
    }

    /** Lets the call through only for the owner of the data or an admin. */
    public void requireSelfOrAdmin(Long userId) {
        if (!admin && !id.equals(userId)) {
            throw new AccessDeniedException("You can only access your own data");
        }
    }
}
