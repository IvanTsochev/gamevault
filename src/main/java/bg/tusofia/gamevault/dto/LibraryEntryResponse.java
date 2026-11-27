package bg.tusofia.gamevault.dto;

import bg.tusofia.gamevault.entity.Genre;
import bg.tusofia.gamevault.entity.LibraryEntry;

import java.time.Instant;

public record LibraryEntryResponse(
        Long id,
        Long gameId,
        String gameTitle,
        Genre genre,
        Instant addedAt,
        int playtimeMinutes,
        Instant lastPlayedAt,
        boolean favorite
) {
    public static LibraryEntryResponse from(LibraryEntry entry) {
        return new LibraryEntryResponse(
                entry.getId(),
                entry.getGame().getId(),
                entry.getGame().getTitle(),
                entry.getGame().getGenre(),
                entry.getAddedAt(),
                entry.getPlaytimeMinutes(),
                entry.getLastPlayedAt(),
                entry.isFavorite());
    }
}
