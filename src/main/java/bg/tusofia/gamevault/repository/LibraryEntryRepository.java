package bg.tusofia.gamevault.repository;

import bg.tusofia.gamevault.entity.LibraryEntry;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LibraryEntryRepository extends JpaRepository<LibraryEntry, Long> {

    @EntityGraph(attributePaths = "game")
    List<LibraryEntry> findByUserIdOrderByAddedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"game", "user"})
    Optional<LibraryEntry> findWithGameById(Long id);

    boolean existsByUserIdAndGameId(Long userId, Long gameId);
}
