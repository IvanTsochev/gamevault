package bg.tusofia.gamevault.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** "Launch" a game: records a play session of the given length. */
public record PlaySessionRequest(
        @NotNull @Min(1) @Max(1440) Integer minutes
) {
}
