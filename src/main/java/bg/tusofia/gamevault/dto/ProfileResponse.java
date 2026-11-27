package bg.tusofia.gamevault.dto;

import bg.tusofia.gamevault.entity.UserProfile;

import java.time.LocalDate;

public record ProfileResponse(
        Long id,
        Long userId,
        String bio,
        String avatarUrl,
        String country,
        LocalDate birthDate
) {
    public static ProfileResponse from(UserProfile profile) {
        return new ProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getBio(),
                profile.getAvatarUrl(),
                profile.getCountry(),
                profile.getBirthDate());
    }
}
