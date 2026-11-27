package bg.tusofia.gamevault.security;

import bg.tusofia.gamevault.dto.TokenResponse;
import bg.tusofia.gamevault.dto.UserResponse;
import bg.tusofia.gamevault.entity.User;
import bg.tusofia.gamevault.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

/**
 * Runs once Google has authenticated the user:
 * 1. registers / updates the user in our database,
 * 2. issues our own JWT,
 * 3. returns it as JSON (open the login URL in a browser, copy accessToken into Postman).
 * The temporary login session is then thrown away - the API itself is stateless.
 */
@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserService userService;
    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OidcUser google = (OidcUser) authentication.getPrincipal();
        User user = userService.loginWithGoogle(google.getSubject(), google.getEmail(), google.getFullName());

        TokenResponse body = new TokenResponse(
                jwtService.issueToken(user),
                "Bearer",
                jwtService.getExpiration().toSeconds(),
                UserResponse.from(user));

        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(response.getWriter(), body);
    }
}
