package bg.tusofia.gamevault.dto;

import bg.tusofia.gamevault.entity.Game;
import bg.tusofia.gamevault.entity.Genre;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GameResponse(
        Long id,
        String title,
        String description,
        Genre genre,
        LocalDate releaseDate,
        BigDecimal price,
        Long developerId,
        String developerName
) {
    public static GameResponse from(Game game) {
        return new GameResponse(
                game.getId(),
                game.getTitle(),
                game.getDescription(),
                game.getGenre(),
                game.getReleaseDate(),
                game.getPrice(),
                game.getDeveloper().getId(),
                game.getDeveloper().getName());
    }
}
