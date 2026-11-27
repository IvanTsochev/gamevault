package bg.tusofia.gamevault.controller;

import bg.tusofia.gamevault.dto.DeveloperRequest;
import bg.tusofia.gamevault.dto.DeveloperResponse;
import bg.tusofia.gamevault.dto.GameResponse;
import bg.tusofia.gamevault.service.DeveloperService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

/** Reading is public; create/update/delete is admin-only (see SecurityConfig). */
@RestController
@RequestMapping("/api/developers")
@RequiredArgsConstructor
public class DeveloperController {

    private final DeveloperService developerService;

    @GetMapping
    public List<DeveloperResponse> findAll() {
        return developerService.findAll();
    }

    @GetMapping("/{id}")
    public DeveloperResponse findById(@PathVariable Long id) {
        return developerService.findById(id);
    }

    @GetMapping("/{id}/games")
    public List<GameResponse> findGames(@PathVariable Long id) {
        return developerService.findGames(id);
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> create(@Valid @RequestBody DeveloperRequest request) {
        DeveloperResponse created = developerService.create(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri()).body(created);
    }

    @PutMapping("/{id}")
    public DeveloperResponse update(@PathVariable Long id, @Valid @RequestBody DeveloperRequest request) {
        return developerService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        developerService.delete(id);
    }
}
