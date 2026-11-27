package bg.tusofia.gamevault.dto;

import bg.tusofia.gamevault.entity.Role;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(
        @NotNull Role role
) {
}
