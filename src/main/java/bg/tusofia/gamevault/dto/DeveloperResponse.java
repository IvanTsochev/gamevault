package bg.tusofia.gamevault.dto;

import bg.tusofia.gamevault.entity.Developer;

public record DeveloperResponse(
        Long id,
        String name,
        String country,
        String website,
        Integer foundedYear,
        int gameCount
) {
    public static DeveloperResponse from(Developer developer) {
        return new DeveloperResponse(
                developer.getId(),
                developer.getName(),
                developer.getCountry(),
                developer.getWebsite(),
                developer.getFoundedYear(),
                developer.getGames().size());
    }
}
