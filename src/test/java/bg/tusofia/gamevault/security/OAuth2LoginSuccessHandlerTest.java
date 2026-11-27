package bg.tusofia.gamevault.security;

import bg.tusofia.gamevault.entity.Role;
import bg.tusofia.gamevault.entity.User;
import bg.tusofia.gamevault.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Simulates what happens after Google has authenticated someone:
 * the user is stored and a GameVault JWT is returned as JSON.
 */
@SpringBootTest
@ActiveProfiles("test")
class OAuth2LoginSuccessHandlerTest {

    @Autowired
    private OAuth2LoginSuccessHandler handler;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    void firstLoginRegistersUserAndReturnsWorkingToken() throws Exception {
        MockHttpServletResponse response = login("google-sub-1", "ivan@gmail.test", "Ivan Tsochev");

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getContentType()).startsWith("application/json");

        User user = userRepository.findByGoogleId("google-sub-1").orElseThrow();
        assertThat(user.getEmail()).isEqualTo("ivan@gmail.test");
        assertThat(user.getDisplayName()).isEqualTo("Ivan Tsochev");
        assertThat(user.getRole()).isEqualTo(Role.USER);

        String json = response.getContentAsString();
        assertThat(JsonPath.<String>read(json, "$.tokenType")).isEqualTo("Bearer");
        Jwt jwt = jwtDecoder.decode(JsonPath.read(json, "$.accessToken"));
        assertThat(jwt.getSubject()).isEqualTo(String.valueOf(user.getId()));
        assertThat(jwt.getClaimAsStringList(JwtService.ROLES_CLAIM)).containsExactly("USER");
    }

    @Test
    void secondLoginReusesTheSameUser() throws Exception {
        login("google-sub-2", "maria@gmail.test", "Maria");
        login("google-sub-2", "maria@gmail.test", "Maria");

        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void adminEmailGetsAdminRole() throws Exception {
        MockHttpServletResponse response = login("google-sub-3", "admin@gamevault.test", "Admin");

        assertThat(userRepository.findByGoogleId("google-sub-3").orElseThrow().getRole()).isEqualTo(Role.ADMIN);
        Jwt jwt = jwtDecoder.decode(JsonPath.read(response.getContentAsString(), "$.accessToken"));
        assertThat(jwt.getClaimAsStringList(JwtService.ROLES_CLAIM)).containsExactly("ADMIN");
    }

    @Test
    void accountCreatedByAdminIsLinkedOnFirstLogin() throws Exception {
        User invited = new User();
        invited.setEmail("petar@gmail.test");
        invited.setDisplayName("Petar (invited)");
        invited = userRepository.save(invited);

        login("google-sub-4", "petar@gmail.test", "Petar");

        User linked = userRepository.findById(invited.getId()).orElseThrow();
        assertThat(linked.getGoogleId()).isEqualTo("google-sub-4");
        assertThat(linked.getDisplayName()).isEqualTo("Petar (invited)");
        assertThat(userRepository.count()).isEqualTo(1);
    }

    private MockHttpServletResponse login(String sub, String email, String name) throws Exception {
        OidcIdToken idToken = new OidcIdToken("google-id-token", Instant.now(), Instant.now().plusSeconds(300),
                Map.of("sub", sub, "email", email, "name", name, "iss", "https://accounts.google.com"));
        DefaultOidcUser googleUser = new DefaultOidcUser(AuthorityUtils.createAuthorityList("OIDC_USER"), idToken);
        OAuth2AuthenticationToken authentication =
                new OAuth2AuthenticationToken(googleUser, List.copyOf(googleUser.getAuthorities()), "google");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.onAuthenticationSuccess(request, response, authentication);
        return response;
    }
}
