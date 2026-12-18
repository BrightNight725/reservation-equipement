package fr.reunisport.reservation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation à mettre au-dessus d'une route protégée :   @RoleRequis({"ADMIN"})
 * Elle est lue par ControleRoles AVANT que Spring lise le JSON envoyé.
 * Ainsi un appel sans jeton reçoit 401 (et pas 400 "données invalides").
 */
// @Target : se place sur une méthode ; @Retention(RUNTIME) : reste lisible pendant l'exécution
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RoleRequis {
    // La liste des rôles acceptés
    String[] value();
}
