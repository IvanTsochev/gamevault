package bg.tusofia.gamevault.service;

import bg.tusofia.gamevault.dto.GameRequest;
import bg.tusofia.gamevault.dto.GameResponse;
import bg.tusofia.gamevault.entity.Developer;
import bg.tusofia.gamevault.entity.Game;
import bg.tusofia.gamevault.entity.Genre;
import bg.tusofia.gamevault.exception.ConflictException;
import bg.tusofia.gamevault.exception.ResourceNotFoundException;
import bg.tusofia.gamevault.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class GameService {

    private final GameRepository gameRepository;
    private final DeveloperService developerService;

    @Transactional(readOnly = true)
    public List<GameResponse> search(Genre genre, Long developerId, String title) {
        String titleFilter = (title == null || title.isBlank()) ? null : title.trim();
        return gameRepository.search(genre, developerId, titleFilter).stream().map(GameResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public GameResponse findById(Long id) {
        return GameResponse.from(getGame(id));
    }

    public GameResponse create(GameRequest request) {
        Developer developer = developerService.getDeveloper(request.developerId());
        if (gameRepository.existsByTitleIgnoreCaseAndDeveloperId(request.title().trim(), developer.getId())) {
            throw new ConflictException("'" + request.title() + "' by " + developer.getName() + " already exists");
        }
        Game game = new Game();
        apply(game, request, developer);
        return GameResponse.from(gameRepository.save(game));
    }

    public GameResponse update(Long id, GameRequest request) {
        Game game = getGame(id);
        Developer developer = developerService.getDeveloper(request.developerId());
        if (gameRepository.existsByTitleIgnoreCaseAndDeveloperIdAndIdNot(request.title().trim(), developer.getId(), id)) {
            throw new ConflictException("'" + request.title() + "' by " + developer.getName() + " already exists");
        }
        apply(game, request, developer);
        return GameResponse.from(game);
    }

    /** Also removes the game from every user's library (cascade on Game.libraryEntries). */
    public void delete(Long id) {
        gameRepository.delete(getGame(id));
    }

    Game getGame(Long id) {
        return gameRepository.findWithDeveloperById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Game", id));
    }

    private static void apply(Game game, GameRequest request, Developer developer) {
        game.setTitle(request.title().trim());
        game.setDescription(request.description());
        game.setGenre(request.genre());
        game.setReleaseDate(request.releaseDate());
        game.setPrice(request.price());
        game.setDeveloper(developer);
    }
}
