package bg.tusofia.gamevault.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DeveloperRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 60) String country,
        @Size(max = 255) @Pattern(regexp = "^https?://.+", message = "must be an http(s) URL") String website,
        @Min(1850) @Max(2100) Integer foundedYear
) {
}
