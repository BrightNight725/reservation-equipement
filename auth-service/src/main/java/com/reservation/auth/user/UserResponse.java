package com.reservation.auth.user;

/** Ce qu'on renvoie sur un compte : jamais le mot de passe, ni son hash. */
public record UserResponse(Long id, String email, String clubName) {

    static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getClubName());
    }
}
