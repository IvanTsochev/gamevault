package bg.tusofia.gamevault.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * A game owned by a user - one row of the user's launcher library.
 * Resolves the M:N between users and games with its own data
 * (play time, last played, favourite). A user can own a game only once.
 */
@Entity
@Table(name = "library_entries",
        uniqueConstraints = @UniqueConstraint(name = "uk_library_user_game", columnNames = {"user_id", "game_id"}))
@Getter
@Setter
@NoArgsConstructor
public class LibraryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt;

    @Column(name = "playtime_minutes", nullable = false)
    private int playtimeMinutes;

    @Column(name = "last_played_at")
    private Instant lastPlayedAt;

    @Column(nullable = false)
    private boolean favorite;

    @PrePersist
    void onCreate() {
        if (addedAt == null) {
            addedAt = Instant.now();
        }
    }
}
