package com.reservation.auth.user;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests de la creation de compte club (F7), sans base de donnees : le repository est simule. */
class UserServiceTest {

    private static final String BON_MOT_DE_PASSE = "Exemple-Test-2026";

    private final UserRepository repository = mock(UserRepository.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final UserService service = new UserService(repository, encoder);
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @BeforeEach
    void leRepositoryRenvoieCeQuOnEnregistre() {
        when(repository.save(any())).thenAnswer(appel -> appel.getArgument(0));
    }

    private static CreateUserRequest demande(String motDePasse) {
        return new CreateUserRequest("Club.Volley@Exemple.fr", motDePasse, "Club de volley");
    }

    @Test
    void leMotDePasseEstHache_etLeRoleEstClub() {
        service.createClub(demande(BON_MOT_DE_PASSE));

        ArgumentCaptor<User> enregistre = ArgumentCaptor.forClass(User.class);
        verify(repository).save(enregistre.capture());
        User user = enregistre.getValue();
        assertNotEquals(BON_MOT_DE_PASSE, user.getPasswordHash());
        assertTrue(encoder.matches(BON_MOT_DE_PASSE, user.getPasswordHash()));
        assertEquals(Role.CLUB, user.getRole());
        assertEquals("club.volley@exemple.fr", user.getEmail());
    }

    @Test
    void emailDejaPris_renvoie409() {
        when(repository.existsByEmail("club.volley@exemple.fr")).thenReturn(true);
        var erreur = assertThrows(ResponseStatusException.class, () -> service.createClub(demande(BON_MOT_DE_PASSE)));
        assertEquals(409, erreur.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @Test
    void motDePasseTropLongPourBcrypt_renvoie400() {
        var erreur = assertThrows(ResponseStatusException.class, () -> service.createClub(demande("é".repeat(40))));
        assertEquals(400, erreur.getStatusCode().value());
    }

    @Test
    void onzeCaracteres_estRefuse_douzeEstAccepte() {
        assertFalse(validator.validate(demande("a".repeat(11))).isEmpty());
        assertTrue(validator.validate(demande("a".repeat(12))).isEmpty());
    }
}
