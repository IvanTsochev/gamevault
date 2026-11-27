package bg.tusofia.gamevault.config;

import bg.tusofia.gamevault.entity.Developer;
import bg.tusofia.gamevault.entity.Game;
import bg.tusofia.gamevault.entity.Genre;
import bg.tusofia.gamevault.repository.DeveloperRepository;
import bg.tusofia.gamevault.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Fills an empty database with a few developers and games so the API has data to show.
 * Turn it off with gamevault.seed-data=false.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final GameVaultProperties properties;
    private final DeveloperRepository developerRepository;
    private final GameRepository gameRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!properties.seedData() || developerRepository.count() > 0) {
            return;
        }

        Developer cdpr = developer("CD Projekt Red", "Poland", "https://www.cdprojektred.com", 2002);
        Developer valve = developer("Valve", "USA", "https://www.valvesoftware.com", 1996);
        Developer larian = developer("Larian Studios", "Belgium", "https://larian.com", 1996);
        Developer supergiant = developer("Supergiant Games", "USA", "https://www.supergiantgames.com", 2009);

        game("The Witcher 3: Wild Hunt", "Open-world RPG following monster hunter Geralt of Rivia.",
                Genre.RPG, LocalDate.of(2015, 5, 19), "29.99", cdpr);
        game("Cyberpunk 2077", "Open-world action RPG set in Night City.",
                Genre.RPG, LocalDate.of(2020, 12, 10), "59.99", cdpr);
        game("Half-Life 2", "Story-driven first-person shooter.",
                Genre.SHOOTER, LocalDate.of(2004, 11, 16), "9.99", valve);
        game("Portal 2", "First-person puzzle game built around a portal gun.",
                Genre.PUZZLE, LocalDate.of(2011, 4, 19), "9.99", valve);
        game("Baldur's Gate 3", "Party-based RPG with turn-based combat.",
                Genre.RPG, LocalDate.of(2023, 8, 3), "59.99", larian);
        game("Hades", "Rogue-like dungeon crawler set in the Greek underworld.",
                Genre.ACTION, LocalDate.of(2020, 9, 17), "24.99", supergiant);

        log.info("Seeded {} developers and {} games", developerRepository.count(), gameRepository.count());
    }

    private Developer developer(String name, String country, String website, int foundedYear) {
        Developer developer = new Developer();
        developer.setName(name);
        developer.setCountry(country);
        developer.setWebsite(website);
        developer.setFoundedYear(foundedYear);
        return developerRepository.save(developer);
    }

    private void game(String title, String description, Genre genre, LocalDate releaseDate,
                      String price, Developer developer) {
        Game game = new Game();
        game.setTitle(title);
        game.setDescription(description);
        game.setGenre(genre);
        game.setReleaseDate(releaseDate);
        game.setPrice(new BigDecimal(price));
        game.setDeveloper(developer);
        developer.getGames().add(game);
        gameRepository.save(game);
    }
}
