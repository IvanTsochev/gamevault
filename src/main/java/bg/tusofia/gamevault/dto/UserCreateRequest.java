package bg.tusofia.gamevault.dto;

import bg.tusofia.gamevault.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Admin creates an account up front; it is linked to Google on the person's first login with that e-mail. */
public record UserCreateRequest(
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(max = 80) String displayName,
        @NotNull Role role
) {
}
