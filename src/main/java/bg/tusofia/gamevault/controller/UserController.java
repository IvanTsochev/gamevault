package bg.tusofia.gamevault.controller;

import bg.tusofia.gamevault.dto.LibraryEntryResponse;
import bg.tusofia.gamevault.dto.ProfileRequest;
import bg.tusofia.gamevault.dto.ProfileResponse;
import bg.tusofia.gamevault.dto.RoleUpdateRequest;
import bg.tusofia.gamevault.dto.UserCreateRequest;
import bg.tusofia.gamevault.dto.UserResponse;
import bg.tusofia.gamevault.dto.UserUpdateRequest;
import bg.tusofia.gamevault.security.AuthUser;
import bg.tusofia.gamevault.service.LibraryService;
import bg.tusofia.gamevault.service.ProfileService;
import bg.tusofia.gamevault.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

/**
 * Users, plus their 1:1 profile and their library as sub-resources.
 * Listing, creating and changing roles is admin-only (see SecurityConfig);
 * the rest is allowed for the user themselves or an admin.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ProfileService profileService;
    private final LibraryService libraryService;

    @GetMapping
    public List<UserResponse> findAll() {
        return userService.findAll();
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return userService.findById(id, AuthUser.from(jwt));
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserCreateRequest request) {
        UserResponse created = userService.create(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri()).body(created);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id,
                               @Valid @RequestBody UserUpdateRequest request,
                               @AuthenticationPrincipal Jwt jwt) {
        return userService.update(id, request, AuthUser.from(jwt));
    }

    @PutMapping("/{id}/role")
    public UserResponse changeRole(@PathVariable Long id, @Valid @RequestBody RoleUpdateRequest request) {
        return userService.changeRole(id, request.role());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        userService.delete(id, AuthUser.from(jwt));
    }

    // ---------- 1:1 profile ----------

    @GetMapping("/{id}/profile")
    public ProfileResponse getProfile(@PathVariable Long id) {
        return profileService.get(id);
    }

    @PostMapping("/{id}/profile")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse createProfile(@PathVariable Long id,
                                         @Valid @RequestBody ProfileRequest request,
                                         @AuthenticationPrincipal Jwt jwt) {
        return profileService.create(id, request, AuthUser.from(jwt));
    }

    @PutMapping("/{id}/profile")
    public ProfileResponse updateProfile(@PathVariable Long id,
                                         @Valid @RequestBody ProfileRequest request,
                                         @AuthenticationPrincipal Jwt jwt) {
        return profileService.update(id, request, AuthUser.from(jwt));
    }

    @DeleteMapping("/{id}/profile")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfile(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        profileService.delete(id, AuthUser.from(jwt));
    }

    // ---------- 1:N library (read-only view; manage it via /api/library) ----------

    @GetMapping("/{id}/library")
    public List<LibraryEntryResponse> getLibrary(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return libraryService.findByUser(id, AuthUser.from(jwt));
    }
}
