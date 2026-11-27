package bg.tusofia.gamevault.dto;

/** Returned after a successful Google login - copy accessToken into Postman. */
public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        UserResponse user
) {
}
