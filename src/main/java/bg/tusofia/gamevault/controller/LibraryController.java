package bg.tusofia.gamevault.controller;

import bg.tusofia.gamevault.dto.LibraryAddRequest;
import bg.tusofia.gamevault.dto.LibraryEntryResponse;
import bg.tusofia.gamevault.dto.LibraryUpdateRequest;
import bg.tusofia.gamevault.dto.PlaySessionRequest;
import bg.tusofia.gamevault.security.AuthUser;
import bg.tusofia.gamevault.service.LibraryService;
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

/** The logged-in user's own launcher library. */
@RestController
@RequestMapping("/api/library")
@RequiredArgsConstructor
public class LibraryController {

    private final LibraryService libraryService;

    @GetMapping
    public List<LibraryEntryResponse> myLibrary(@AuthenticationPrincipal Jwt jwt) {
        AuthUser caller = AuthUser.from(jwt);
        return libraryService.findByUser(caller.id(), caller);
    }

    @GetMapping("/{entryId}")
    public LibraryEntryResponse findById(@PathVariable Long entryId, @AuthenticationPrincipal Jwt jwt) {
        return libraryService.findById(entryId, AuthUser.from(jwt));
    }

    @PostMapping
    public ResponseEntity<LibraryEntryResponse> add(@Valid @RequestBody LibraryAddRequest request,
                                                    @AuthenticationPrincipal Jwt jwt) {
        LibraryEntryResponse created = libraryService.add(request, AuthUser.from(jwt));
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri()).body(created);
    }

    @PutMapping("/{entryId}")
    public LibraryEntryResponse update(@PathVariable Long entryId,
                                       @Valid @RequestBody LibraryUpdateRequest request,
                                       @AuthenticationPrincipal Jwt jwt) {
        return libraryService.update(entryId, request, AuthUser.from(jwt));
    }

    @PostMapping("/{entryId}/play")
    public LibraryEntryResponse play(@PathVariable Long entryId,
                                     @Valid @RequestBody PlaySessionRequest request,
                                     @AuthenticationPrincipal Jwt jwt) {
        return libraryService.play(entryId, request.minutes(), AuthUser.from(jwt));
    }

    @DeleteMapping("/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long entryId, @AuthenticationPrincipal Jwt jwt) {
        libraryService.remove(entryId, AuthUser.from(jwt));
    }
}
