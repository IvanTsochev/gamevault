package bg.tusofia.gamevault.service;

import bg.tusofia.gamevault.dto.LibraryAddRequest;
import bg.tusofia.gamevault.dto.LibraryEntryResponse;
import bg.tusofia.gamevault.dto.LibraryUpdateRequest;
import bg.tusofia.gamevault.entity.Game;
import bg.tusofia.gamevault.entity.LibraryEntry;
import bg.tusofia.gamevault.entity.User;
import bg.tusofia.gamevault.exception.ConflictException;
import bg.tusofia.gamevault.exception.ResourceNotFoundException;
import bg.tusofia.gamevault.repository.LibraryEntryRepository;
import bg.tusofia.gamevault.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * The launcher library: the games a user owns, their play time and favourites.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class LibraryService {

    private final LibraryEntryRepository libraryRepository;
    private final UserService userService;
    private final GameService gameService;

    @Transactional(readOnly = true)
    public List<LibraryEntryResponse> findByUser(Long userId, AuthUser caller) {
        caller.requireSelfOrAdmin(userId);
        userService.getUser(userId);
        return libraryRepository.findByUserIdOrderByAddedAtDesc(userId).stream()
                .map(LibraryEntryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public LibraryEntryResponse findById(Long entryId, AuthUser caller) {
        return LibraryEntryResponse.from(getOwnedEntry(entryId, caller));
    }

    public LibraryEntryResponse add(LibraryAddRequest request, AuthUser caller) {
        User user = userService.getUser(caller.id());
        Game game = gameService.getGame(request.gameId());
        if (libraryRepository.existsByUserIdAndGameId(user.getId(), game.getId())) {
            throw new ConflictException("'" + game.getTitle() + "' is already in your library");
        }
        LibraryEntry entry = new LibraryEntry();
        entry.setUser(user);
        entry.setGame(game);
        return LibraryEntryResponse.from(libraryRepository.save(entry));
    }

    public LibraryEntryResponse update(Long entryId, LibraryUpdateRequest request, AuthUser caller) {
        LibraryEntry entry = getOwnedEntry(entryId, caller);
        entry.setFavorite(request.favorite());
        return LibraryEntryResponse.from(entry);
    }

    /** Simulates launching the game: adds the session to the play time and stamps "last played". */
    public LibraryEntryResponse play(Long entryId, int minutes, AuthUser caller) {
        LibraryEntry entry = getOwnedEntry(entryId, caller);
        entry.setPlaytimeMinutes(entry.getPlaytimeMinutes() + minutes);
        entry.setLastPlayedAt(Instant.now());
        return LibraryEntryResponse.from(entry);
    }

    public void remove(Long entryId, AuthUser caller) {
        LibraryEntry entry = getOwnedEntry(entryId, caller);
        entry.getUser().getLibrary().remove(entry); // orphanRemoval deletes the row
    }

    private LibraryEntry getOwnedEntry(Long entryId, AuthUser caller) {
        LibraryEntry entry = libraryRepository.findWithGameById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("Library entry", entryId));
        caller.requireSelfOrAdmin(entry.getUser().getId());
        return entry;
    }
}
