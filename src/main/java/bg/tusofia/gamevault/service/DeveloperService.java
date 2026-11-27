package bg.tusofia.gamevault.service;

import bg.tusofia.gamevault.dto.DeveloperRequest;
import bg.tusofia.gamevault.dto.DeveloperResponse;
import bg.tusofia.gamevault.dto.GameResponse;
import bg.tusofia.gamevault.entity.Developer;
import bg.tusofia.gamevault.exception.ConflictException;
import bg.tusofia.gamevault.exception.ResourceNotFoundException;
import bg.tusofia.gamevault.repository.DeveloperRepository;
import bg.tusofia.gamevault.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DeveloperService {

    private final DeveloperRepository developerRepository;
    private final GameRepository gameRepository;

    @Transactional(readOnly = true)
    public List<DeveloperResponse> findAll() {
        return developerRepository.findAllByOrderByNameAsc().stream().map(DeveloperResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DeveloperResponse findById(Long id) {
        return DeveloperResponse.from(getDeveloper(id));
    }

    @Transactional(readOnly = true)
    public List<GameResponse> findGames(Long id) {
        getDeveloper(id);
        return gameRepository.search(null, id, null).stream().map(GameResponse::from).toList();
    }

    public DeveloperResponse create(DeveloperRequest request) {
        if (developerRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new ConflictException("Developer '" + request.name() + "' already exists");
        }
        Developer developer = new Developer();
        apply(developer, request);
        return DeveloperResponse.from(developerRepository.save(developer));
    }

    public DeveloperResponse update(Long id, DeveloperRequest request) {
        Developer developer = getDeveloper(id);
        if (developerRepository.existsByNameIgnoreCaseAndIdNot(request.name().trim(), id)) {
            throw new ConflictException("Developer '" + request.name() + "' already exists");
        }
        apply(developer, request);
        return DeveloperResponse.from(developer);
    }

    /** A developer that still has games can't be deleted - delete or move its games first. */
    public void delete(Long id) {
        Developer developer = getDeveloper(id);
        if (!developer.getGames().isEmpty()) {
            throw new ConflictException("Developer " + id + " still has " + developer.getGames().size()
                    + " game(s); delete them first");
        }
        developerRepository.delete(developer);
    }

    Developer getDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", id));
    }

    private static void apply(Developer developer, DeveloperRequest request) {
        developer.setName(request.name().trim());
        developer.setCountry(request.country());
        developer.setWebsite(request.website());
        developer.setFoundedYear(request.foundedYear());
    }
}
