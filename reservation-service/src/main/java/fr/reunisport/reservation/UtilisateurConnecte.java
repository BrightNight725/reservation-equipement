package fr.reunisport.reservation;

/**
 * Ce qu'on lit dans un jeton JWT valide.
 * "record" = petite classe Java dont les champs ne changent pas (getters créés automatiquement :
 * u.id(), u.login(), u.role(), u.club()).
 */
public record UtilisateurConnecte(Long id, String login, String role, String club) {}
