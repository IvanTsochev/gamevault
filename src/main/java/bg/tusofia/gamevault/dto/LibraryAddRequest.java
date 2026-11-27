package bg.tusofia.gamevault.dto;

import jakarta.validation.constraints.NotNull;

public record LibraryAddRequest(
        @NotNull Long gameId
) {
}
