package bg.tusofia.gamevault.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/** Landing page at http://localhost:8080/ with the links you need to get started. */
@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, String> home() {
        Map<String, String> links = new LinkedHashMap<>();
        links.put("app", "GameVault API");
        links.put("login", "/oauth2/authorization/google");
        links.put("games", "/api/games");
        links.put("developers", "/api/developers");
        links.put("me", "/api/auth/me (Bearer token)");
        links.put("library", "/api/library (Bearer token)");
        return links;
    }
}
