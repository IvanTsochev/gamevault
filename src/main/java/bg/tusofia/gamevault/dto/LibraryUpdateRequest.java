package bg.tusofia.gamevault.dto;

import jakarta.validation.constraints.NotNull;

public record LibraryUpdateRequest(
        @NotNull Boolean favorite
) {
}
