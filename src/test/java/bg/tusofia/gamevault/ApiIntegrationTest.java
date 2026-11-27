package bg.tusofia.gamevault;

import bg.tusofia.gamevault.entity.Developer;
import bg.tusofia.gamevault.entity.Game;
import bg.tusofia.gamevault.entity.Genre;
import bg.tusofia.gamevault.entity.Role;
import bg.tusofia.gamevault.entity.User;
import bg.tusofia.gamevault.repository.DeveloperRepository;
import bg.tusofia.gamevault.repository.GameRepository;
import bg.tusofia.gamevault.repository.LibraryEntryRepository;
import bg.tusofia.gamevault.repository.UserProfileRepository;
import bg.tusofia.gamevault.repository.UserRepository;
import bg.tusofia.gamevault.security.JwtService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests of the REST API with real GameVault JWTs (signed by JwtService),
 * against an in-memory H2 database.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserProfileRepository profileRepository;
    @Autowired
    private DeveloperRepository developerRepository;
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private LibraryEntryRepository libraryRepository;

    private String adminToken;
    private String userToken;
    private String otherToken;
    private User user;
    private Developer developer;
    private Game game;

    @BeforeEach
    void setUp() {
        libraryRepository.deleteAllInBatch();
        profileRepository.deleteAllInBatch();
        gameRepository.deleteAllInBatch();
        developerRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();

        adminToken = jwtService.issueToken(saveUser("admin@gamevault.test", Role.ADMIN));
        user = saveUser("ivan@gamevault.test", Role.USER);
        userToken = jwtService.issueToken(user);
        otherToken = jwtService.issueToken(saveUser("other@gamevault.test", Role.USER));

        developer = new Developer();
        developer.setName("Valve");
        developer.setCountry("USA");
        developer = developerRepository.save(developer);

        game = new Game();
        game.setTitle("Portal 2");
        game.setGenre(Genre.PUZZLE);
        game.setReleaseDate(LocalDate.of(2011, 4, 19));
        game.setPrice(new BigDecimal("9.99"));
        game.setDeveloper(developer);
        game = gameRepository.save(game);
    }

    @Test
    void catalogueIsPublic() throws Exception {
        mvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Portal 2"))
                .andExpect(jsonPath("$[0].developerName").value("Valve"));

        mvc.perform(get("/api/games").param("genre", "RPG"))
                .andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(get("/api/developers/{id}", developer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameCount").value(1));
    }

    @Test
    void protectedEndpointsRequireAValidToken() throws Exception {
        mvc.perform(get("/api/library")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());

        String tampered = userToken.substring(0, userToken.length() - 2) + "xx";
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ivan@gamevault.test"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void onlyAdminsCanManageTheCatalogue() throws Exception {
        String body = """
                {"title":"Half-Life 2","genre":"SHOOTER","price":9.99,"developerId":%d}
                """.formatted(developer.getId());

        mvc.perform(as(post("/api/games"), userToken).content(body)).andExpect(status().isForbidden());

        mvc.perform(as(post("/api/games"), adminToken).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Half-Life 2"));

        mvc.perform(as(post("/api/games"), adminToken).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidInputReturnsFieldErrors() throws Exception {
        mvc.perform(as(post("/api/games"), adminToken).content("""
                        {"title":"","genre":"RPG","price":-5}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.price").exists())
                .andExpect(jsonPath("$.errors.developerId").exists());
    }

    @Test
    void developerWithGamesCannotBeDeleted() throws Exception {
        mvc.perform(as(delete("/api/developers/{id}", developer.getId()), adminToken))
                .andExpect(status().isConflict());

        mvc.perform(as(delete("/api/games/{id}", game.getId()), adminToken))
                .andExpect(status().isNoContent());
        mvc.perform(as(delete("/api/developers/{id}", developer.getId()), adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void libraryFlow() throws Exception {
        String added = mvc.perform(as(post("/api/library"), userToken)
                        .content("{\"gameId\":%d}".formatted(game.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.playtimeMinutes").value(0))
                .andReturn().getResponse().getContentAsString();
        Integer entryId = JsonPath.read(added, "$.id");

        mvc.perform(as(post("/api/library"), userToken)
                        .content("{\"gameId\":%d}".formatted(game.getId())))
                .andExpect(status().isConflict());

        mvc.perform(as(post("/api/library/{id}/play", entryId), userToken).content("{\"minutes\":90}"))
                .andExpect(status().isOk());
        mvc.perform(as(post("/api/library/{id}/play", entryId), userToken).content("{\"minutes\":30}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.playtimeMinutes").value(120))
                .andExpect(jsonPath("$.lastPlayedAt").isNotEmpty());

        mvc.perform(as(put("/api/library/{id}", entryId), userToken).content("{\"favorite\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorite").value(true));

        // someone else's library entry
        mvc.perform(as(get("/api/library/{id}", entryId), otherToken)).andExpect(status().isForbidden());
        mvc.perform(as(get("/api/users/{id}/library", user.getId()), otherToken)).andExpect(status().isForbidden());
        mvc.perform(as(get("/api/users/{id}/library", user.getId()), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(as(delete("/api/library/{id}", entryId), userToken)).andExpect(status().isNoContent());
        mvc.perform(as(get("/api/library"), userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void profileIsOneToOne() throws Exception {
        String body = """
                {"bio":"RPG fan","country":"Bulgaria","birthDate":"2002-03-01"}
                """;
        mvc.perform(as(get("/api/users/{id}/profile", user.getId()), userToken)).andExpect(status().isNotFound());
        mvc.perform(as(post("/api/users/{id}/profile", user.getId()), userToken).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(user.getId()));
        mvc.perform(as(post("/api/users/{id}/profile", user.getId()), userToken).content(body))
                .andExpect(status().isConflict());
        mvc.perform(as(post("/api/users/{id}/profile", user.getId()), otherToken).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(as(put("/api/users/{id}/profile", user.getId()), userToken).content("{\"bio\":\"Puzzle fan\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Puzzle fan"));
        mvc.perform(as(delete("/api/users/{id}/profile", user.getId()), userToken)).andExpect(status().isNoContent());
        assertThat(profileRepository.existsByUserId(user.getId())).isFalse();
    }

    @Test
    void userAdministrationIsAdminOnly() throws Exception {
        mvc.perform(as(get("/api/users"), userToken)).andExpect(status().isForbidden());
        mvc.perform(as(get("/api/users"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
        mvc.perform(as(put("/api/users/{id}/role", user.getId()), userToken).content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(as(put("/api/users/{id}/role", user.getId()), adminToken).content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void deletingAUserRemovesProfileAndLibrary() throws Exception {
        mvc.perform(as(post("/api/users/{id}/profile", user.getId()), userToken).content("{\"bio\":\"x\"}"))
                .andExpect(status().isCreated());
        mvc.perform(as(post("/api/library"), userToken).content("{\"gameId\":%d}".formatted(game.getId())))
                .andExpect(status().isCreated());

        mvc.perform(as(delete("/api/users/{id}", user.getId()), otherToken)).andExpect(status().isForbidden());
        mvc.perform(as(delete("/api/users/{id}", user.getId()), adminToken)).andExpect(status().isNoContent());

        assertThat(userRepository.existsById(user.getId())).isFalse();
        assertThat(profileRepository.existsByUserId(user.getId())).isFalse();
        assertThat(libraryRepository.findByUserIdOrderByAddedAtDesc(user.getId())).isEmpty();
        assertThat(gameRepository.existsById(game.getId())).isTrue();
    }

    private User saveUser(String email, Role role) {
        User u = new User();
        u.setEmail(email);
        u.setDisplayName(email.substring(0, email.indexOf('@')));
        u.setRole(role);
        return userRepository.save(u);
    }

    private static MockHttpServletRequestBuilder as(MockHttpServletRequestBuilder request, String token) {
        return request.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }
}
