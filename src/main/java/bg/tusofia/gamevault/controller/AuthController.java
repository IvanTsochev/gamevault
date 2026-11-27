package bg.tusofia.gamevault.controller;

import bg.tusofia.gamevault.dto.UserResponse;
import bg.tusofia.gamevault.security.AuthUser;
import bg.tusofia.gamevault.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The token itself is issued by OAuth2LoginSuccessHandler after the Google login
 * (start it at /oauth2/authorization/google). This endpoint shows who the token belongs to.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        AuthUser caller = AuthUser.from(jwt);
        return userService.findById(caller.id(), caller);
    }
}
