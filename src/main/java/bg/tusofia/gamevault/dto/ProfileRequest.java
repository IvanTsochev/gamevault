package bg.tusofia.gamevault.dto;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProfileRequest(
        @Size(max = 500) String bio,
        @Size(max = 255) @Pattern(regexp = "^https?://.+", message = "must be an http(s) URL") String avatarUrl,
        @Size(max = 60) String country,
        @Past LocalDate birthDate
) {
}
