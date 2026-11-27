package bg.tusofia.gamevault.repository;

import bg.tusofia.gamevault.entity.Game;
import bg.tusofia.gamevault.entity.Genre;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Long> {

    /**
     * Catalogue search. Every filter is optional - pass null to skip it.
     */
    @Query("""
            select g from Game g join fetch g.developer d
            where (:genre is null or g.genre = :genre)
              and (:developerId is null or d.id = :developerId)
              and (:title is null or lower(g.title) like lower(concat('%', :title, '%')))
            order by g.title
            """)
    List<Game> search(@Param("genre") Genre genre,
                      @Param("developerId") Long developerId,
                      @Param("title") String title);

    @EntityGraph(attributePaths = "developer")
    Optional<Game> findWithDeveloperById(Long id);

    boolean existsByTitleIgnoreCaseAndDeveloperId(String title, Long developerId);

    boolean existsByTitleIgnoreCaseAndDeveloperIdAndIdNot(String title, Long developerId, Long id);
}
